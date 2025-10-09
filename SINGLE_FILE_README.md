# Single-File Database Audit Trail Logger

This is a complete single-file implementation of a database audit trail logger using JPA entity listeners and Spring Data's auditing features.

## File: DatabaseAuditTrailDemo.java

This single Java file contains everything needed to demonstrate:

### 1. JPA Entity Listeners

- `@PrePersist`, `@PostPersist` - Before and after entity creation
- `@PreUpdate`, `@PostUpdate` - Before and after entity updates
- `@PreRemove`, `@PostRemove` - Before and after entity deletion
- `@PostLoad` - After entity loading from database

### 2. Spring Data Auditing

- `@CreatedBy`, `@LastModifiedBy` - Automatically populated with current user
- `@CreatedDate`, `@LastModifiedDate` - Automatically populated with timestamps
- `@EnableJpaAuditing` - Enables automatic audit field population
- `AuditorAware` implementation for user context

### 3. Automatic Audit Fields

- `createdAt` - When the entity was created
- `updatedAt` - When the entity was last modified
- `createdBy` - Who created the entity
- `updatedBy` - Who last modified the entity

### 4. Custom Audit Logging

- Detailed audit log entries for all operations
- Separate audit log table with operation tracking
- Custom business logic audit events

## Components in the Single File

### Entities

- `BaseAuditableEntity` - Abstract base class with audit fields
- `Product` - Sample entity extending the base auditable entity
- `AuditLog` - Entity for storing detailed audit trail

### Configuration

- `AuditingConfig` - Spring configuration for auditing
- `AuditorAwareImpl` - Provides current user for audit fields

### JPA Entity Listener

- `ProductEntityListener` - Custom listener with all lifecycle events

### Repositories

- `ProductRepository` - JPA repository for products
- `AuditLogRepository` - JPA repository for audit logs

### Services

- `ProductService` - Business service with audit integration
- `AuditLogService` - Service for creating custom audit entries

### Demo Application

- `DatabaseAuditTrailDemo` - Main class that demonstrates all features
- Implements `CommandLineRunner` to run demo on startup

## How to Run

1. **Compile and run with Maven:**

   ```bash
   mvn clean compile
   mvn exec:java -Dexec.mainClass="com.example.audit.DatabaseAuditTrailDemo"
   ```

2. **Or run as Spring Boot application:**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.main-class="com.example.audit.DatabaseAuditTrailDemo"
   ```

## Expected Output

The demo will show:

1. **Entity Lifecycle Events:**

   ```
   🔄 Pre-persist: About to create product: Gaming Laptop
   ✅ Post-persist: Product created with ID: 1
   ```

2. **Complete Audit Trail:**

   ```
   [2024-01-15T10:30:45] admin performed CREATE on Product (ID: 1) - Product created: Gaming Laptop
   [2024-01-15T10:30:46] manager performed UPDATE on Product (ID: 1) - Product updated: Gaming Laptop Pro
   ```

3. **Automatic Audit Fields:**
   ```
   Product: Gaming Laptop Pro | Created: 2024-01-15T10:30:45 by admin | Updated: 2024-01-15T10:30:46 by manager
   ```

## Key Features Demonstrated

✅ **JPA Lifecycle Events** - All entity listener annotations working
✅ **Spring Data Auditing** - Automatic field population
✅ **User Context Tracking** - Different users for different operations
✅ **Custom Audit Logging** - Detailed operation tracking
✅ **Transaction Management** - Separate transactions for audit logs
✅ **Auditing Patterns** - Best practices implementation

This single file provides a complete, working example of database audit trail logging that can be easily understood and extended.
