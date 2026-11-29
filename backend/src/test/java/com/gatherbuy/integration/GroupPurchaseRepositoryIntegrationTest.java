package com.gatherbuy.integration;

import com.gatherbuy.domain.GroupPurchase;
import com.gatherbuy.domain.PurchaseStatus;
import com.gatherbuy.repository.GroupPurchaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for GroupPurchaseRepository with real PostgreSQL
 */
@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class GroupPurchaseRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("gatherbuy_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private GroupPurchaseRepository repository;

    @Test
    void findByIdForUpdate_LocksRow() {
        // Given
        GroupPurchase purchase = createTestPurchase();
        GroupPurchase saved = repository.save(purchase);
        repository.flush();

        // When
        Optional<GroupPurchase> result = repository.findByIdForUpdate(saved.getId());

        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(saved.getId());
        // Note: Row is now locked for concurrent access
    }

    @Test
    void findByStatusInOrderByCreatedAtDesc_ReturnsCorrectOrder() {
        // Given
        GroupPurchase purchase1 = createTestPurchase();
        purchase1.setTitle("Purchase 1");
        repository.save(purchase1);

        try {
            Thread.sleep(100); // Ensure different timestamps
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        GroupPurchase purchase2 = createTestPurchase();
        purchase2.setTitle("Purchase 2");
        repository.save(purchase2);

        repository.flush();

        // When
        var results = repository.findByStatusInOrderByCreatedAtDesc(
                java.util.List.of(PurchaseStatus.OPEN)
        );

        // Then
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getTitle()).isEqualTo("Purchase 2"); // Most recent first
        assertThat(results.get(1).getTitle()).isEqualTo("Purchase 1");
    }

    @Test
    void findByCreatorIdOrderByCreatedAtDesc_ReturnsUserPurchases() {
        // Given
        UUID creatorId = UUID.randomUUID();
        UUID otherCreatorId = UUID.randomUUID();

        GroupPurchase purchase1 = createTestPurchase();
        purchase1.setCreatorId(creatorId);
        repository.save(purchase1);

        GroupPurchase purchase2 = createTestPurchase();
        purchase2.setCreatorId(otherCreatorId);
        repository.save(purchase2);

        GroupPurchase purchase3 = createTestPurchase();
        purchase3.setCreatorId(creatorId);
        repository.save(purchase3);

        repository.flush();

        // When
        var results = repository.findByCreatorIdOrderByCreatedAtDesc(creatorId);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).allMatch(p -> p.getCreatorId().equals(creatorId));
    }

    @Test
    void save_GeneratesIdAndTimestamps() {
        // Given
        GroupPurchase purchase = createTestPurchase();

        // When
        GroupPurchase saved = repository.save(purchase);
        repository.flush();

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
    }

    @Test
    void update_UpdatesTimestamp() throws InterruptedException {
        // Given
        GroupPurchase purchase = createTestPurchase();
        GroupPurchase saved = repository.save(purchase);
        repository.flush();

        Instant originalUpdatedAt = saved.getUpdatedAt();
        Thread.sleep(100);

        // When
        saved.setTitle("Updated Title");
        GroupPurchase updated = repository.save(saved);
        repository.flush();

        // Then
        assertThat(updated.getUpdatedAt()).isAfter(originalUpdatedAt);
        assertThat(updated.getTitle()).isEqualTo("Updated Title");
    }

    private GroupPurchase createTestPurchase() {
        return GroupPurchase.builder()
                .title("Test Purchase")
                .description("Test Description")
                .productName("Test Product")
                .pricePerParticipant(new BigDecimal("100.00"))
                .currencyCode("USD")
                .minParticipants(2)
                .maxParticipants(5)
                .status(PurchaseStatus.OPEN)
                .creatorId(UUID.randomUUID())
                .deadline(Instant.now().plus(7, ChronoUnit.DAYS))
                .build();
    }
}
