# GatherBuy Backend

Backend service for GatherBuy collaborative purchasing platform.

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.1**
- **gRPC** (net.devh:grpc-spring-boot-starter)
- **PostgreSQL 16**
- **Flyway** (database migrations)
- **JWT** (authentication)
- **Maven** (build tool)

## Architecture

Backend is the main source of truth for all business logic:

- **gRPC Server** - provides API for Gateway
- **Spring Security** - handles authentication and authorization
- **Spring Data JPA** - database access
- **JWT Authentication** - via gRPC interceptor
- **Flyway** - database schema versioning

## Project Structure

```
backend/
├── src/main/java/com/gatherbuy/
│   ├── config/              # Configuration classes
│   ├── domain/              # JPA entities
│   ├── exception/           # Custom exceptions
│   ├── grpc/
│   │   ├── interceptor/     # gRPC interceptors (auth)
│   │   └── service/         # gRPC service implementations
│   ├── mapper/              # Domain to Proto mappers
│   ├── repository/          # Spring Data JPA repositories
│   ├── security/            # JWT provider and security utils
│   └── service/             # Business logic services
├── src/main/resources/
│   ├── application.yml      # Application configuration
│   └── db/migration/        # Flyway migration scripts
└── src/test/               # Tests
```

## Prerequisites

- Java 21
- Maven 3.9+
- PostgreSQL 16
- Protocol Buffers compiler (protoc)

## Environment Variables

Required environment variables (see `.env.example` in project root):

```bash
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=gatherbuy
DB_USERNAME=gatherbuy
DB_PASSWORD=changeme

# gRPC
GRPC_PORT=9090

# JWT
JWT_SECRET=your-256-bit-secret-key-change-this-in-production
JWT_EXPIRATION=86400000
JWT_ISSUER=gatherbuy-backend
```

## Local Development Setup

### 1. Start PostgreSQL

Using Docker:
```bash
docker run -d \
  --name gatherbuy-postgres \
  -e POSTGRES_DB=gatherbuy \
  -e POSTGRES_USER=gatherbuy \
  -e POSTGRES_PASSWORD=changeme \
  -p 5432:5432 \
  postgres:16-alpine
```

### 2. Generate Protobuf Code

From project root:
```bash
cd backend
../scripts/generate-proto.sh
mvn clean compile
```

The shared Buf pipeline generates Java under `src/generated/java`; Maven adds this directory to its sources and compiles the application.

### 3. Run Application

```bash
mvn spring-boot:run
```

Or build and run JAR:
```bash
mvn clean package -DskipTests
java -jar target/gatherbuy-backend-1.0.0.jar
```

The application will:
- Start on gRPC port `9090` (default)
- Run Flyway migrations automatically
- Expose health endpoint on `http://localhost:8080/actuator/health`

## Docker Build

Build Docker image:
```bash
# From project root
docker-compose build backend
```

Run with docker-compose:
```bash
docker-compose up backend
```

## API (gRPC Services)

### AuthService
- `Register` - register new user
- `Login` - authenticate and get JWT token

### UserService
- `GetCurrentUser` - get authenticated user profile
- `UpdateProfile` - update user profile
- `GetCreatedPurchases` - get purchases created by user
- `GetJoinedPurchases` - get purchases user joined

### PurchaseService
- `CreatePurchase` - create new group purchase
- `GetPurchase` - get purchase details
- `ListPurchases` - list active purchases
- `UpdatePurchase` - update purchase (creator only)
- `JoinPurchase` - join as participant
- `LeavePurchase` - leave purchase
- `CancelPurchase` - cancel purchase (creator/admin)
- `CompletePurchase` - complete purchase (creator)
- `GetParticipants` - get purchase participants

### NotificationService
- `ListNotifications` - get user notifications
- `MarkNotificationRead` - mark notification as read
- `MarkAllNotificationsRead` - mark all as read

## Authentication

Backend uses JWT for authentication:

1. User registers via `AuthService.Register`
2. User logs in via `AuthService.Login` and receives JWT token
3. Client includes token in gRPC metadata: `authorization: Bearer <token>`
4. `AuthenticationInterceptor` validates token for all protected endpoints
5. Public endpoints: `Register`, `Login`

## Business Rules

Implemented business logic:

- Creator automatically joins as participant
- Cannot join same purchase twice
- Cannot exceed max participants (protected by DB unique constraint + SELECT FOR UPDATE)
- Cannot join after deadline
- Cannot join cancelled/completed/expired purchases
- Creator cannot leave own purchase
- Status automatically calculated based on participant count
- Notifications sent on key events

## Database Migrations

Flyway migrations in `src/main/resources/db/migration/`:

- `V1__Initial_schema.sql` - creates all tables

Add new migrations as:
- `V2__Description.sql`
- `V3__Description.sql`

Migrations run automatically on startup.

## Testing

Run tests:
```bash
mvn test
```

Integration tests use Testcontainers with real PostgreSQL.

## Health Check

```bash
curl http://localhost:8080/actuator/health
```

## Common Issues

### Port Already in Use
```bash
# Check what's using port 9090
lsof -i :9090
# Or on Windows
netstat -ano | findstr :9090
```

### Database Connection Failed
- Verify PostgreSQL is running
- Check credentials in environment variables
- Ensure database `gatherbuy` exists

### Protobuf Generation Failed
```bash
# Clean and regenerate
../scripts/generate-proto.sh
mvn clean compile
```

## Production Deployment

1. **Never commit secrets** - use environment variables
2. **Change JWT_SECRET** - use strong 256-bit key
3. **Enable SSL/TLS** for gRPC in production
4. **Use connection pooling** - configured in application.yml
5. **Monitor health endpoint** - `/actuator/health`
6. **Set proper JVM options** - `-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0`

## Contributing

1. Business logic goes in `service/` packages
2. gRPC implementations in `grpc/service/`
3. Keep mappers pure (no business logic)
4. Write tests for critical paths
5. Never bypass JWT authentication
6. Use transactions for state changes
7. Log important events (DEBUG/INFO)

## License

Proprietary - Educational Project
