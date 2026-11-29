package com.gatherbuy.integration;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseStatus;
import com.gatherbuy.domain.User;
import com.gatherbuy.domain.UserRole;
import com.gatherbuy.exception.BusinessException;
import com.gatherbuy.repository.GroupPurchaseRepository;
import com.gatherbuy.repository.PurchaseParticipantRepository;
import com.gatherbuy.repository.UserRepository;
import com.gatherbuy.service.NotificationService;
import com.gatherbuy.service.PurchaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration test for concurrent purchase operations with real PostgreSQL
 */
@SpringBootTest
@Testcontainers
class PurchaseConcurrencyIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("gatherbuy_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("grpc.server.port", () -> 0);
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupPurchaseRepository purchaseRepository;

    @Autowired
    private PurchaseParticipantRepository participantRepository;

    @MockBean
    private NotificationService notificationService;

    private User creator;
    private GroupPurchase purchase;

    @BeforeEach
    void setUp() {
        // Clean up
        participantRepository.deleteAll();
        purchaseRepository.deleteAll();
        userRepository.deleteAll();

        // Create test creator
        creator = User.builder()
                .username("creator")
                .email("creator@test.com")
                .passwordHash("hash")
                .role(UserRole.USER)
                .enabled(true)
                .build();
        creator = userRepository.save(creator);

        // Create test purchase with max 3 participants
        Instant deadline = Instant.now().plus(7, ChronoUnit.DAYS);
        purchase = purchaseService.createPurchase(
                creator.getId(),
                "Test Purchase",
                "Description",
                "Product",
                null,
                null,
                new BigDecimal("100.00"),
                "USD",
                2, // min
                3, // max (creator + 2 more)
                deadline
        );
    }

    @Test
    void concurrentJoin_OnlyTwoShouldSucceed_WhenOnlyTwoSlotsAvailable() throws InterruptedException {
        // Given: Purchase has max 3 participants, creator already joined (1 slot taken)
        // Create 5 users trying to join simultaneously (only 2 should succeed)
        int numberOfUsers = 5;
        List<User> users = new ArrayList<>();
        for (int i = 0; i < numberOfUsers; i++) {
            User user = User.builder()
                    .username("user" + i)
                    .email("user" + i + "@test.com")
                    .passwordHash("hash")
                    .role(UserRole.USER)
                    .enabled(true)
                    .build();
            users.add(userRepository.save(user));
        }

        // When: All users try to join concurrently
        ExecutorService executor = Executors.newFixedThreadPool(numberOfUsers);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch completeLatch = new CountDownLatch(numberOfUsers);

        List<Future<JoinResult>> futures = new ArrayList<>();

        for (User user : users) {
            Future<JoinResult> future = executor.submit(() -> {
                try {
                    startLatch.await(); // Wait for all threads to be ready
                    purchaseService.joinPurchase(purchase.getId(), user.getId());
                    return new JoinResult(user.getId(), true, null);
                } catch (BusinessException e) {
                    return new JoinResult(user.getId(), false, e.getMessage());
                } catch (Exception e) {
                    return new JoinResult(user.getId(), false, "Unexpected: " + e.getMessage());
                } finally {
                    completeLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Start all threads at once
        startLatch.countDown();

        // Wait for all to complete
        boolean completed = completeLatch.await(10, TimeUnit.SECONDS);
        assertThat(completed).isTrue();

        executor.shutdown();

        // Then: Collect results
        List<JoinResult> results = new ArrayList<>();
        for (Future<JoinResult> future : futures) {
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                fail("Thread execution failed: " + e.getMessage());
            }
        }

        // Verify: Exactly 2 succeeded (slots for 3 total, creator is 1)
        long successCount = results.stream().filter(r -> r.success).count();
        long failureCount = results.stream().filter(r -> !r.success).count();

        assertThat(successCount).isEqualTo(2);
        assertThat(failureCount).isEqualTo(3);

        // Verify: Database has exactly 3 participants
        long participantCount = participantRepository.countByPurchaseId(purchase.getId());
        assertThat(participantCount).isEqualTo(3);

        // Verify: Purchase status is FULL
        GroupPurchase updatedPurchase = purchaseRepository.findById(purchase.getId()).orElseThrow();
        assertThat(updatedPurchase.getStatus()).isEqualTo(PurchaseStatus.FULL);

        // Verify: Failed attempts have correct error messages
        results.stream()
                .filter(r -> !r.success)
                .forEach(r -> {
                    assertThat(r.errorMessage)
                            .isIn(
                                    "You have already joined this purchase",
                                    "Purchase has reached maximum participants",
                                    "Purchase is full"
                            );
                });
    }

    @Test
    void concurrentJoin_NoDuplicateParticipants() throws InterruptedException {
        // Given: One user trying to join multiple times simultaneously
        User user = User.builder()
                .username("testuser")
                .email("test@test.com")
                .passwordHash("hash")
                .role(UserRole.USER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        // When: Same user tries to join 10 times concurrently
        int attempts = 10;
        ExecutorService executor = Executors.newFixedThreadPool(attempts);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch completeLatch = new CountDownLatch(attempts);

        List<Future<JoinResult>> futures = new ArrayList<>();
        UUID userId = user.getId();

        for (int i = 0; i < attempts; i++) {
            Future<JoinResult> future = executor.submit(() -> {
                try {
                    startLatch.await();
                    purchaseService.joinPurchase(purchase.getId(), userId);
                    return new JoinResult(userId, true, null);
                } catch (BusinessException e) {
                    return new JoinResult(userId, false, e.getMessage());
                } catch (Exception e) {
                    return new JoinResult(userId, false, "Unexpected: " + e.getMessage());
                } finally {
                    completeLatch.countDown();
                }
            });
            futures.add(future);
        }

        startLatch.countDown();
        boolean completed = completeLatch.await(10, TimeUnit.SECONDS);
        assertThat(completed).isTrue();

        executor.shutdown();

        // Then: Only one join should succeed
        List<JoinResult> results = new ArrayList<>();
        for (Future<JoinResult> future : futures) {
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                fail("Thread execution failed: " + e.getMessage());
            }
        }

        long successCount = results.stream().filter(r -> r.success).count();
        assertThat(successCount).isEqualTo(1);

        // Verify: User appears only once in participants
        long userParticipations = participantRepository.countByPurchaseIdAndUserId(
                purchase.getId(),
                userId
        );
        assertThat(userParticipations).isEqualTo(1);

        // Verify: Total participants is 2 (creator + this user)
        long totalParticipants = participantRepository.countByPurchaseId(purchase.getId());
        assertThat(totalParticipants).isEqualTo(2);
    }

    @Test
    void joinPurchase_TransactionRollbackOnFailure() {
        // Given: User exists
        User user = User.builder()
                .username("testuser")
                .email("test@test.com")
                .passwordHash("hash")
                .role(UserRole.USER)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        long initialCount = participantRepository.countByPurchaseId(purchase.getId());

        // When: Try to join a non-existent purchase (should fail)
        UUID nonExistentPurchaseId = UUID.randomUUID();

        // Then: Should throw exception
        UUID joiningUserId = user.getId();
        assertThatThrownBy(() ->
                purchaseService.joinPurchase(nonExistentPurchaseId, joiningUserId)
        ).isInstanceOf(Exception.class);

        // Verify: No participant was added (transaction rolled back)
        long finalCount = participantRepository.countByPurchaseId(purchase.getId());
        assertThat(finalCount).isEqualTo(initialCount);
    }

    @Test
    void statusCalculation_UpdatesCorrectly_WithConcurrentJoins() throws InterruptedException {
        // Given: Purchase needs 2-3 participants, creator already joined (1)
        // When: 2 users join simultaneously
        List<User> users = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            User user = User.builder()
                    .username("user" + i)
                    .email("user" + i + "@test.com")
                    .passwordHash("hash")
                    .role(UserRole.USER)
                    .enabled(true)
                    .build();
            users.add(userRepository.save(user));
        }

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);

        for (User user : users) {
            executor.submit(() -> {
                try {
                    purchaseService.joinPurchase(purchase.getId(), user.getId());
                } catch (Exception e) {
                    // Ignore - testing status calculation
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        // Then: Status should be FULL (3 participants reached)
        GroupPurchase updatedPurchase = purchaseRepository.findById(purchase.getId()).orElseThrow();
        assertThat(updatedPurchase.getStatus()).isEqualTo(PurchaseStatus.FULL);

        long participantCount = participantRepository.countByPurchaseId(purchase.getId());
        assertThat(participantCount).isEqualTo(3);
    }

    // Helper class for concurrent test results
    private static class JoinResult {
        UUID userId;
        boolean success;
        String errorMessage;

        JoinResult(UUID userId, boolean success, String errorMessage) {
            this.userId = userId;
            this.success = success;
            this.errorMessage = errorMessage;
        }
    }
}
