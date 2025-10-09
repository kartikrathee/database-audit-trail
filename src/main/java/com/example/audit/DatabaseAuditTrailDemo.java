package com.example.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostRemove;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreRemove;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Single-file Database Audit Trail Logger Demo
 * 
 * This file demonstrates:
 * 1. JPA Entity Listeners (@PrePersist, @PostPersist, @PreUpdate, @PostUpdate, etc.)
 * 2. Spring Data Auditing (@CreatedBy, @LastModifiedDate, @CreatedDate, @LastModifiedBy)
 * 3. Automatic population of audit fields (createdAt, updatedAt, createdBy, updatedBy)
 * 4. Custom audit logging with detailed operation tracking
 */
@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class DatabaseAuditTrailDemo implements CommandLineRunner {

    @Autowired
    private ProductService productService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    public static void main(String[] args) {
        SpringApplication.run(DatabaseAuditTrailDemo.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n=== Database Audit Trail Logger Demo ===\n");

        // Simulate different users for audit testing
        simulateUserContext("admin");
        
        // Create products
        System.out.println("1. Creating products...");
        Product laptop = productService.createProduct("Gaming Laptop", "High-performance gaming laptop", 
                                                     new BigDecimal("1299.99"), "Electronics");
        Product mouse = productService.createProduct("Wireless Mouse", "Ergonomic wireless mouse", 
                                                    new BigDecimal("29.99"), "Electronics");
        
        // Update product
        System.out.println("\n2. Updating product...");
        simulateUserContext("manager");
        productService.updateProduct(laptop.getId(), "Gaming Laptop Pro", "Updated high-performance gaming laptop", 
                                   new BigDecimal("1399.99"), "Electronics");
        
        // Deactivate product
        System.out.println("\n3. Deactivating product...");
        simulateUserContext("supervisor");
        productService.deactivateProduct(mouse.getId());
        
        // Display audit trail
        System.out.println("\n4. Audit Trail Results:");
        displayAuditTrail();
        
        System.out.println("\n=== Demo completed successfully! ===");
        System.out.println("Check the audit logs above to see how all operations were tracked.");
    }

    private void simulateUserContext(String username) {
        // In a real application, this would be handled by Spring Security
        System.setProperty("current.user", username);
    }

    private void displayAuditTrail() {
        List<AuditLog> allLogs = auditLogRepository.findAll();
        
        System.out.println("\n--- Complete Audit Trail ---");
        for (AuditLog log : allLogs) {
            System.out.printf("[%s] %s performed %s on %s (ID: %s) - %s%n",
                    log.getPerformedAt().toString().substring(0, 19),
                    log.getPerformedBy(),
                    log.getOperation(),
                    log.getEntityType(),
                    log.getEntityId(),
                    log.getDetails());
        }
        
        System.out.println("\n--- Product Audit Fields ---");
        List<Product> products = productService.findAll();
        for (Product product : products) {
            System.out.printf("Product: %s | Created: %s by %s | Updated: %s by %s%n",
                    product.getName(),
                    product.getCreatedAt().toString().substring(0, 19),
                    product.getCreatedBy(),
                    product.getUpdatedAt().toString().substring(0, 19),
                    product.getUpdatedBy());
        }
    }

}

// ===== CONFIGURATION =====

@Configuration
class AuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

}

class AuditorAwareImpl implements AuditorAware<String> {
    @Override
    public Optional<String> getCurrentAuditor() {
        // In a real application, get from Spring Security context
        String currentUser = System.getProperty("current.user");
        if (currentUser != null) {
            return Optional.of(currentUser);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            return Optional.of("system");
        }
        return Optional.of(authentication.getName());
    }
}

// ===== BASE AUDITABLE ENTITY =====

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
abstract class BaseAuditableEntity {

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

    // Getters and Setters
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}

// ===== ENTITIES =====

@Entity
@Table(name = "products")
@EntityListeners({ProductEntityListener.class})
class Product extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "category")
    private String category;

    @Column(name = "active")
    private Boolean active = true;

    // Constructors
    public Product() {}

    public Product(String name, String description, BigDecimal price, String category) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}

@Entity
@Table(name = "audit_logs")
class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "entity_type", nullable = false)
    private String entityType;

    @Column(name = "entity_id")
    private Long entityId;

    @Column(name = "operation", nullable = false)
    private String operation;

    @Column(name = "details", columnDefinition = "TEXT")
    private String details;

    @Column(name = "performed_by", nullable = false)
    private String performedBy;

    @Column(name = "performed_at", nullable = false)
    private LocalDateTime performedAt;

    // Constructors
    public AuditLog() {}

    public AuditLog(String entityType, Long entityId, String operation, String details, String performedBy) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.operation = operation;
        this.details = details;
        this.performedBy = performedBy;
        this.performedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }
    public String getOperation() { return operation; }
    public void setOperation(String operation) { this.operation = operation; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public LocalDateTime getPerformedAt() { return performedAt; }
    public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }
}

// ===== JPA ENTITY LISTENER =====

@Component
class ProductEntityListener {

    @Autowired
    private AuditLogService auditLogService;

    @PrePersist
    public void prePersist(Product product) {
        System.out.println("🔄 Pre-persist: About to create product: " + product.getName());
    }

    @PostPersist
    public void postPersist(Product product) {
        System.out.println("✅ Post-persist: Product created with ID: " + product.getId());
        if (auditLogService != null) {
            auditLogService.logEntityEvent("Product", product.getId(), "CREATE",
                "Product created: " + product.getName());
        }
    }

    @PreUpdate
    public void preUpdate(Product product) {
        System.out.println("🔄 Pre-update: About to update product ID: " + product.getId());
    }

    @PostUpdate
    public void postUpdate(Product product) {
        System.out.println("✅ Post-update: Product updated ID: " + product.getId());
        if (auditLogService != null) {
            auditLogService.logEntityEvent("Product", product.getId(), "UPDATE",
                "Product updated: " + product.getName());
        }
    }

    @PreRemove
    public void preRemove(Product product) {
        System.out.println("🔄 Pre-remove: About to delete product ID: " + product.getId());
    }

    @PostRemove
    public void postRemove(Product product) {
        System.out.println("✅ Post-remove: Product deleted ID: " + product.getId());
        if (auditLogService != null) {
            auditLogService.logEntityEvent("Product", product.getId(), "DELETE",
                "Product deleted: " + product.getName());
        }
    }

    @PostLoad
    public void postLoad(Product product) {
        // Uncomment to see load events (can be verbose)
        // System.out.println("📖 Post-load: Product loaded ID: " + product.getId());
    }
}

// ===== REPOSITORIES =====

@Repository
interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
}

@Repository
interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByEntityTypeAndEntityIdOrderByPerformedAtDesc(String entityType, Long entityId);
}

// ===== SERVICES =====

@Service
@Transactional
class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AuditLogService auditLogService;

    public Product createProduct(String name, String description, BigDecimal price, String category) {
        Product product = new Product(name, description, price, category);
        Product savedProduct = productRepository.save(product);

        // Custom audit logging
        auditLogService.logCustomEvent("PRODUCT_CREATION",
            "New product created via service",
            "Product: " + name + ", Price: " + price);
        return savedProduct;
    }

    public Product updateProduct(Long id, String name, String description, BigDecimal price, String category) {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            BigDecimal oldPrice = product.getPrice();

            product.setName(name);
            product.setDescription(description);
            product.setPrice(price);
            product.setCategory(category);

            Product updatedProduct = productRepository.save(product);

            // Custom audit logging for price changes
            if (!oldPrice.equals(price)) {
                auditLogService.logCustomEvent("PRICE_CHANGE",
                    "Product price updated",
                    String.format("Product: %s, Old: %s, New: %s",
                        name, oldPrice, price));
            }
            return updatedProduct;
        }
        throw new RuntimeException("Product not found with ID: " + id);
    }

    public void deactivateProduct(Long id) {
        Optional<Product> existingProduct = productRepository.findById(id);
        if (existingProduct.isPresent()) {
            Product product = existingProduct.get();
            product.setActive(false);
            productRepository.save(product);

            auditLogService.logCustomEvent("PRODUCT_DEACTIVATION",
                "Product deactivated",
                "Product: " + product.getName());
        }
    }

    @Transactional(readOnly = true)
    public List<Product> findAll() {
        return productRepository.findAll();
    }
}

@Service
class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logEntityEvent(String entityType, Long entityId, String operation, String details) {
        try {
            String currentUser = getCurrentUser();
            AuditLog auditLog = new AuditLog(entityType, entityId, operation, details, currentUser);
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to create audit log: " + e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logCustomEvent(String eventType, String description, String additionalData) {
        try {
            String currentUser = getCurrentUser();
            AuditLog auditLog = new AuditLog();
            auditLog.setEntityType("SYSTEM");
            auditLog.setOperation(eventType);
            auditLog.setDetails(description + " - " + additionalData);
            auditLog.setPerformedBy(currentUser);
            auditLog.setPerformedAt(LocalDateTime.now());
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            System.err.println("Failed to create custom audit log: " + e.getMessage());
        }
    }

    private String getCurrentUser() {
        String currentUser = System.getProperty("current.user");
        if (currentUser != null) {
            return currentUser;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            return "system";
        }
        return authentication.getName();
    }
}
