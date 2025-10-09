# Database Audit Trail Logger

A comprehensive Spring Boot application demonstrating database audit trail logging using JPA entity listeners and Spring Data's auditing features.

## Features

### Core Audit Features

- **Automatic Audit Fields**: `createdAt`, `updatedAt`, `createdBy`, `updatedBy`
- **JPA Entity Listeners**: Custom listeners for lifecycle events
- **Spring Data Auditing**: `@CreatedBy`, `@LastModifiedDate`, `@CreatedDate`, `@LastModifiedBy`
- **Custom Audit Logging**: Additional audit trail with detailed operation logs

### Key Components

#### 1. Base Auditable Entity

- `BaseAuditableEntity`: Abstract base class with common audit fields
- Automatically populated using Spring Data auditing annotations
- Uses `AuditingEntityListener` for automatic field population

#### 2. JPA Entity Listeners

- `ProductEntityListener`: Custom entity listener demonstrating:
  - `@PrePersist`, `@PostPersist`
  - `@PreUpdate`, `@PostUpdate`
  - `@PreRemove`, `@PostRemove`
  - `@PostLoad`
- Logs detailed information about entity lifecycle events

#### 3. Audit Log System

- `AuditLog` entity: Stores detailed audit trail information
- `AuditLogService`: Service for creating custom audit entries
- Separate transaction handling to ensure audit logs are persisted

#### 4. Auditing Configuration

- `AuditingConfig`: Provides current user information
- `AuditorAware` implementation for user context
- Integration with Spring Security

## Project Structure

```
src/main/java/com/example/audit/
├── DatabaseAuditTrailApplication.java    # Main application class
├── config/
│   └── AuditingConfig.java              # Auditing configuration
├── entity/
│   ├── BaseAuditableEntity.java         # Base audit entity
│   ├── Product.java                     # Sample entity with audit
│   └── AuditLog.java                    # Audit log entity
├── listener/
│   └── ProductEntityListener.java       # JPA entity listener
├── repository/
│   ├── ProductRepository.java           # Product repository
│   └── AuditLogRepository.java          # Audit log repository
├── service/
│   ├── ProductService.java              # Business service
│   └── AuditLogService.java             # Audit logging service
└── controller/
    ├── ProductController.java           # REST API for products
    └── AuditLogController.java          # REST API for audit logs
```

## Technologies Used

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security**
- **H2 Database** (for demonstration)
- **JUnit 5** (for testing)
- **Maven** (build tool)

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Running the Application

1. **Clone and build the project:**

   ```bash
   mvn clean compile
   ```

2. **Run tests to validate audit functionality:**

   ```bash
   mvn test
   ```

3. **Start the application:**

   ```bash
   mvn spring-boot:run
   ```

4. **Access the application:**
   - Application: http://localhost:8080/api
   - H2 Console: http://localhost:8080/api/h2-console
   - Default credentials: admin/admin123

### API Endpoints

#### Product Management

- `POST /api/products` - Create product
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `PUT /api/products/{id}` - Update product
- `PATCH /api/products/{id}/deactivate` - Deactivate product
- `DELETE /api/products/{id}` - Delete product

#### Audit Trail

- `GET /api/audit-logs` - Get all audit logs
- `GET /api/audit-logs/entity/{entityType}/{entityId}` - Get logs for specific entity
- `GET /api/audit-logs/user/{performedBy}` - Get logs by user
- `GET /api/audit-logs/operation/{operation}` - Get logs by operation
- `GET /api/audit-logs/date-range` - Get logs by date range

## Audit Features Demonstrated

### 1. Spring Data Auditing

```java
@CreatedDate
@Column(name = "created_at", nullable = false, updatable = false)
private LocalDateTime createdAt;

@LastModifiedDate
@Column(name = "updated_at")
private LocalDateTime updatedAt;

@CreatedBy
@Column(name = "created_by", nullable = false, updatable = false)
private String createdBy;

@LastModifiedBy
@Column(name = "updated_by")
private String updatedBy;
```

### 2. JPA Entity Listeners

```java
@EntityListeners({ProductEntityListener.class})
public class Product extends BaseAuditableEntity {
    // Entity implementation
}
```

### 3. Custom Audit Logging

```java
@PostPersist
public void postPersist(Product product) {
    auditLogService.logEntityEvent("Product", product.getId(), "CREATE",
                                  "Product created: " + product.getName());
}
```

### 4. Auditor Provider

```java
@Bean
public AuditorAware<String> auditorProvider() {
    return () -> {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return Optional.of(auth != null ? auth.getName() : "system");
    };
}
```

## Testing

The project includes comprehensive integration tests that validate:

- Automatic population of audit fields
- JPA entity listener functionality
- Custom audit log creation
- User context tracking
- Date/time tracking
- Operation logging

Run tests with:

```bash
mvn test
```

## Database Schema

### Products Table

- Standard product fields (id, name, description, price, category, active)
- Audit fields (created_at, updated_at, created_by, updated_by)

### Audit Logs Table

- id, entity_type, entity_id
- operation, details, additional_data
- performed_by, performed_at

## Configuration

### Application Properties

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true

  security:
    user:
      name: admin
      password: admin123
```

### Enabling JPA Auditing

```java
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class DatabaseAuditTrailApplication {
    // Application class
}
```

## Key Learning Points

1. **JPA Lifecycle Events**: Understanding when and how to use entity listeners
2. **Spring Data Auditing**: Automatic population of audit fields
3. **Auditing Patterns**: Best practices for audit trail implementation
4. **Transaction Management**: Ensuring audit logs are persisted separately
5. **Security Integration**: Capturing user context for audit purposes

This implementation provides a solid foundation for audit trail logging in Spring Boot applications, demonstrating both automatic Spring Data auditing and custom JPA entity listeners.
