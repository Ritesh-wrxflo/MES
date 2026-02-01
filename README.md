# MES Control Tower - Multi-tenant Microservices Architecture

[![Java](https://img.shields.io/badge/Java-21_LTS-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2.2-green.svg)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-8.5+-blue.svg)](https://gradle.org/)

Production-ready Manufacturing Execution System (MES) built with **Spring Boot 3.x microservices architecture**, featuring comprehensive **multi-tenancy**, **OAuth2/JWT security**, and **distributed observability**.

---

## 📋 Table of Contents

- [Architecture Overview](#architecture-overview)
- [Services](#services)
- [Key Features](#key-features)
- [Technology Stack](#technology-stack)
- [Quick Start](#quick-start)
- [Multi-Tenancy Implementation](#multi-tenancy-implementation)
- [Security Architecture](#security-architecture)
- [Observability](#observability)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Development Workflow](#development-workflow)
- [Code Patterns & Best Practices](#code-patterns--best-practices)

---

## 🏗 Architecture Overview

This MES Control Tower follows a **microservices architecture** with centralized service discovery, API gateway routing, and distributed tenant-aware tracing.

```mermaid
graph TB
    Client[Client Applications]
    Gateway[API Gateway :8080]
    Eureka[Eureka Server :8761]
    Auth[Auth Service :8081]
    DF[Digital Factory :8082]
    LS[Logistics Service :8083]
    WS[Warehouse Service :8084]
    DB[(SQL Server Database)]
    
    Client --> Gateway
    Gateway --> Auth
    Gateway --> DF
    Gateway --> LS
    Gateway --> WS
    
    Auth -.->|Register| Eureka
    DF -.->|Register| Eureka
    LS -.->|Register| Eureka
    WS -.->|Register| Eureka
    Gateway -.->|Discover| Eureka
    
    Auth --> DB
    DF --> DB
    LS --> DB
    WS --> DB
    
    style Gateway fill:#4CAF50
    style Eureka fill:#2196F3
    style Auth fill:#FF9800
    style DB fill:#9C27B0
```

### Request Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant G as API Gateway
    participant A as Auth Service
    participant M as Microservice
    participant DB as Database
    
    C->>A: POST /api/auth/login
    A->>DB: Validate credentials
    DB-->>A: User + Organization
    A-->>C: JWT Token (tenant_id, roles, access_flags)
    
    C->>G: GET /api/digital-factory/shop-orders
    Note over G: Add Bearer Token
    G->>M: Forward with JWT
    M->>M: Extract tenant_id via JwtAuthFilter
    M->>M: Set TenantContext (ThreadLocal)
    M->>DB: SELECT * WHERE tenant_id = ?
    DB-->>M: Filtered results
    M-->>G: Response
    G-->>C: Response
    M->>M: Clear TenantContext
```

---

## 🎯 Services

| Service | Port | Purpose | Key Responsibilities |
|---------|------|---------|---------------------|
| **Eureka Server** | 8761 | Service Discovery | Service registration, health checks, load balancing |
| **API Gateway** | 8080 | Entry Point | Routing, token relay, rate limiting |
| **Auth Service** | 8081 | Authentication | JWT generation, user/org management |
| **Digital Factory Service** | 8082 | Manufacturing | Shop order tracking, batch processing |
| **Logistics Service** | 8083 | Delivery Tracking | Shipment management, tracking numbers |
| **Warehouse Service** | 8084 | Inventory | Stock levels, product management, reorder alerts |
| **Common Library** | - | Shared Components | Multi-tenancy filters, base entities, context holders |

---

## ✨ Key Features

### 🏢 Multi-Tenancy
- **Strategy**: Discriminator column (`tenant_id`) with Hibernate 6 native `@TenantId` annotation
- **Isolation**: Automatic query filtering at ORM level
- **Context Management**: ThreadLocal-based `TenantContext` for request-scoped tenant tracking
- **Data Safety**: Automatic tenant injection via `@PrePersist` lifecycle hooks

### 🔐 Security
- **JWT Tokens**: Custom claims including `tenant_id`, `access_inventory`, `access_logistics`, `access_digital_factory`, `role_type`
- **HMAC Signing**: HS256 algorithm with configurable secret key
- **Token Relay**: Automatic propagation through API Gateway
- **Super Admin Mode**: Tenant selection via `X-Org-Name` header for cross-tenant operations

### 📊 Data Access
- **JPA**: For standard CRUD operations with Hibernate 6 tenant filtering
- **JDBC**: For high-performance batch operations (bulk inserts, reporting)
- **Database**: Microsoft SQL Server with shared schema, tenant-discriminated tables

### 📈 Observability
- **Distributed Tracing**: Micrometer Tracing + Zipkin/Tempo with `tenant_id` baggage propagation
- **Centralized Logging**: SLF4J + MDC (Mapped Diagnostic Context) for tenant-aware logs
- **Metrics**: Prometheus metrics with tenant tags
- **Log Aggregation**: Grafana Loki for querying tenant journey across services

### 🔄 Service Discovery
- **Netflix Eureka**: Service registration and discovery
- **Load Balancing**: Client-side load balancing via Spring Cloud LoadBalancer

---

## 🛠 Technology Stack

### Core Framework
- **Java 21 LTS**: Latest long-term support version with virtual threads support
- **Spring Boot 3.2.2**: Latest Spring Boot with Spring Framework 6
- **Spring Cloud 2023.0.0**: Spring Cloud Gateway, Eureka, Config
- **Gradle 8.5+**: Build automation with Kotlin DSL

### Data & Persistence
- **Hibernate 6**: JPA implementation with native multi-tenancy support
- **Spring Data JPA**: Repository abstraction
- **Microsoft SQL Server**: Production database
- **HikariCP**: High-performance connection pooling

### Security
- **Spring Security 6**: Authentication and authorization
- **JSON Web Tokens (JWT)**: Stateless authentication with custom claims
- **io.jsonwebtoken (JJWT)**: JWT parsing and generation library

### Observability Stack
- **Micrometer Tracing**: Distributed tracing abstraction
- **Brave**: Zipkin-compatible tracing implementation
- **Zipkin/Tempo**: Trace collection and visualization
- **Prometheus**: Metrics collection and alerting
- **Grafana**: Unified observability dashboard
- **Loki**: Log aggregation and querying

### Development Tools
- **Lombok**: Boilerplate code reduction
- **Spring Boot DevTools**: Hot reloading for faster development

---

## 🚀 Quick Start

### Prerequisites

Ensure you have the following installed:

- **Java 21 LTS** - [Download](https://openjdk.java.net/)
- **Gradle 8.5+** - Included via wrapper (`./gradlew`)
- **Microsoft SQL Server** - Database instance with appropriate credentials
- **Optional**: Docker for running observability stack (Grafana, Loki, Prometheus, Zipkin)

### Environment Setup

Set database credentials as environment variables:

```bash
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password
```

### Build All Services

```bash
# Clean and build all modules
./gradlew clean build

# Skip tests for faster build
./gradlew clean build -x test
```

### Run Services (Recommended Order)

#### 1. Start Eureka Server (Service Discovery)
```bash
./gradlew :eureka-server:bootRun
```
**Verify**: Navigate to [http://localhost:8761](http://localhost:8761)

#### 2. Start API Gateway
```bash
./gradlew :api-gateway:bootRun
```
**Verify**: Gateway should register with Eureka

#### 3. Start Auth Service
```bash
./gradlew :auth-service:bootRun --args='--spring.profiles.active=dev'
```

#### 4. Start Microservices (Parallel)

Open separate terminals for each:

```bash
# Terminal 1: Digital Factory
./gradlew :digital-factory-service:bootRun --args='--spring.profiles.active=dev'

# Terminal 2: Logistics
./gradlew :logistics-service:bootRun --args='--spring.profiles.active=dev'

# Terminal 3: Warehouse
./gradlew :warehouse-service:bootRun --args='--spring.profiles.active=dev'
```

### Verify Deployment

Check Eureka dashboard: All services should be registered:
```
✅ AUTH-SERVICE (1 instance)
✅ DIGITAL-FACTORY-SERVICE (1 instance)
✅ LOGISTICS-SERVICE (1 instance)
✅ WAREHOUSE-SERVICE (1 instance)
```

---

## 🏢 Multi-Tenancy Implementation

### Architecture Pattern

This system uses **discriminator column multi-tenancy** where all tenants share the same database and schema, but data is isolated using a `tenant_id` column.

### Core Components

#### 1. TenantContext (ThreadLocal Storage)

```java
package com.mes.common.context;

/**
 * Thread-safe tenant context holder using ThreadLocal.
 * Stores the current tenant_id extracted from JWT token.
 */
public class TenantContext {
    private static final ThreadLocal<String> TENANT_ID = new ThreadLocal<>();
    
    public static void setTenantId(String tenantId) {
        TENANT_ID.set(tenantId);
    }
    
    public static String getTenantId() {
        return TENANT_ID.get();
    }
    
    public static void clear() {
        TENANT_ID.remove();
    }
}
```

#### 2. BaseEntity (Hibernate 6 @TenantId)

All domain entities extend `BaseEntity` which provides automatic tenant isolation:

```java
package com.mes.common.entity;

import com.mes.common.context.TenantContext;
import org.hibernate.annotations.TenantId;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @TenantId  // Hibernate 6 native annotation
    @Column(name = "tenant_id", nullable = false, updatable = false)
    private String tenantId;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.tenantId == null) {
            this.tenantId = TenantContext.getTenantId();
            if (this.tenantId == null) {
                throw new IllegalStateException("Tenant context not set");
            }
        }
    }
}
```

**What this provides:**
- ✅ Automatic `WHERE tenant_id = ?` clause on all SELECT queries
- ✅ Auto-injection of `tenant_id` on INSERT operations
- ✅ Prevention of cross-tenant data leakage
- ✅ Audit trail with `created_at` and `updated_at` timestamps

#### 3. Example Domain Entity

```java
@Entity
@Table(name = "shop_orders")
public class ShopOrder extends BaseEntity {
    // tenant_id is automatically inherited and filtered by Hibernate
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String orderNumber;
    private String status;
    
    // All queries will automatically include:
    // WHERE tenant_id = :currentTenantId
}
```

### How Tenant Context is Populated

The `JwtAuthFilter` extracts `tenant_id` from JWT and populates `TenantContext`:

```java
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, ...) {
        String token = extractToken(request);
        
        if (token != null) {
            Claims claims = parseJwt(token);
            String tenantId = claims.get("tenant_id", String.class);
            
            // Set for Hibernate @TenantId
            TenantContext.setTenantId(tenantId);
            
            // Set for logging (MDC)
            MDC.put("tenant_id", tenantId);
        }
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();  // Prevent thread pollution
            MDC.clear();
        }
    }
}
```

---

## 🔐 Security Architecture

### JWT Token Structure

```json
{
  "sub": "admin@acmecorp.com",
  "tenant_id": "acme-corp-uuid",
  "role_type": "ADMIN",
  "access_inventory": true,
  "access_logistics": true,
  "access_digital_factory": false,
  "iat": 1706745600,
  "exp": 1706774400
}
```

### Authentication Flow

1. **Login Request** (Post to Auth Service)
   ```http
   POST /api/auth/login
   Content-Type: application/json
   
   {
     "username": "admin@acmecorp.com",
     "password": "securePassword123",
     "organizationId": "acme-corp-uuid"  // Optional for super admins
   }
   ```

2. **Auth Service Processing**
   - Validates credentials against database
   - Fetches organization and access permissions
   - Generates JWT with custom claims
   - Returns token + metadata

3. **Response**
   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
     "tenantId": "acme-corp-uuid",
     "username": "admin@acmecorp.com"
   }
   ```

4. **Subsequent Requests**
   ```http
   GET /api/digital-factory/shop-orders
   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ```

### Super Admin Mode

Super admins (users with `tenant_id = null`) can select which organization to operate on:

```http
POST /api/auth/login
Content-Type: application/json
X-Org-Name: target-org-uuid

{
  "username": "superadmin",
  "password": "superSecurePass"
}
```

### Security Configuration

Each microservice includes `JwtAuthFilter` from `common-lib`:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) {
        return http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .build();
    }
}
```

---

## 📈 Observability

### Tenant Journey Tracking

Track a tenant's requests across all microservices using distributed tracing and structured logging.

#### Grafana Loki Queries

**View all logs for specific tenant:**
```logql
{app=~".+"} | json | tenant_id="acme-corp-uuid"
```

**Filter errors for tenant in specific service:**
```logql
{app="digital-factory-service", level="ERROR"} | json | tenant_id="acme-corp-uuid"
```

**Search for database errors across all services:**
```logql
{app=~".+"} | json | tenant_id="tech-corp-uuid" |~ "(?i)database|sql|jdbc"
```

#### Prometheus Metrics

**Request rate by tenant:**
```promql
sum(rate(http_server_requests_seconds_count{tenant_id="acme-corp-uuid"}[5m])) by (service)
```

**Error rate by tenant:**
```promql
sum(rate(http_server_requests_seconds_count{
  tenant_id="acme-corp-uuid",
  status=~"5.."
}[5m])) by (service)
```

**Average response time:**
```promql
avg(rate(http_server_requests_seconds_sum{tenant_id="acme-corp-uuid"}[5m]))
/ 
avg(rate(http_server_requests_seconds_count{tenant_id="acme-corp-uuid"}[5m]))
by (service)
```

#### Zipkin/Tempo Distributed Tracing

- Filter traces by `tenant_id` baggage field
- View full request journey across microservices
- Identify bottlenecks and latency issues per tenant

See [docs/grafana-queries.md](file:///Users/rohit/Projects/Java/MES%20Control%20tower/docs/grafana-queries.md) for complete Grafana dashboard configuration.

---

## 📁 Project Structure

```
mes-control-tower/
├── build.gradle                    # Root build configuration
├── settings.gradle                 # Module definitions
├── README.md                       # This file
│
├── common-lib/                     # Shared utilities for all services
│   └── src/main/java/com/mes/common/
│       ├── context/
│       │   ├── TenantContext.java        # ThreadLocal tenant storage
│       │   └── UserContext.java          # Current user permissions
│       ├── entity/
│       │   └── BaseEntity.java           # @TenantId base class
│       ├── security/
│       │   └── JwtAuthFilter.java        # JWT parsing filter
│       └── tracing/
│           └── TenantPropagationFilter.java  # MDC + Baggage setup
│
├── eureka-server/                  # Service discovery
│   ├── build.gradle
│   └── src/main/resources/
│       └── application.properties
│
├── api-gateway/                    # API Gateway with token relay
│   ├── build.gradle
│   └── src/main/resources/
│       └── application.properties
│
├── auth-service/                   # Authentication & JWT generation
│   ├── build.gradle
│   └── src/main/java/com/mes/auth/
│       ├── config/
│       │   └── SecurityConfig.java       # JWT encoder configuration
│       ├── controller/
│       │   └── AuthController.java       # /api/auth/login endpoint
│       ├── dto/
│       │   ├── LoginRequest.java
│       │   └── LoginResponse.java
│       ├── entity/
│       │   ├── Organization.java
│       │   └── User.java
│       ├── repository/
│       │   ├── OrganizationRepository.java
│       │   └── UserRepository.java
│       └── service/
│           └── AuthService.java          # Business logic
│
├── digital-factory-service/        # Shop order management
│   └── src/main/java/com/mes/digitalfactory/
│       ├── controller/
│       ├── entity/
│       │   └── ShopOrder.java            # Extends BaseEntity
│       ├── repository/
│       └── service/
│
├── logistics-service/              # Delivery tracking
│   └── src/main/java/com/mes/logistics/
│       ├── controller/
│       ├── entity/
│       │   └── Delivery.java             # Extends BaseEntity
│       ├── repository/
│       └── service/
│
├── warehouse-service/              # Inventory management
│   └── src/main/java/com/mes/warehouse/
│       ├── controller/
│       ├── entity/
│       │   └── WarehouseProduct.java     # Extends BaseEntity
│       ├── repository/
│       └── service/
│
└── docs/
    └── grafana-queries.md          # Observability dashboard queries
```

---

## 📚 API Documentation

### Auth Service (`/api/auth/*`)

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tenantId": "org-uuid",
  "username": "admin@example.com"
}
```

---

### Digital Factory Service (`/api/digital-factory/*`)

#### List Shop Orders (Paginated)
```http
GET /api/digital-factory/shop-orders?page=0&size=20
Authorization: Bearer <token>
```

#### Get Order by ID
```http
GET /api/digital-factory/shop-orders/123
Authorization: Bearer <token>
```

#### Create Shop Order
```http
POST /api/digital-factory/shop-orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "orderNumber": "SO-2024-001",
  "status": "PENDING",
  "quantity": 100
}
```

#### Bulk Import (JDBC Batch)
```http
POST /api/digital-factory/shop-orders/batch
Authorization: Bearer <token>
Content-Type: application/json

[
  {"orderNumber": "SO-2024-001", "status": "PENDING"},
  {"orderNumber": "SO-2024-002", "status": "IN_PROGRESS"}
]
```

#### Update Order Status
```http
PUT /api/digital-factory/shop-orders/123/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "COMPLETED"
}
```

---

### Logistics Service (`/api/logistics/*`)

#### List Deliveries
```http
GET /api/logistics/deliveries
Authorization: Bearer <token>
```

#### Track Delivery
```http
GET /api/logistics/deliveries/track/TRK123456
Authorization: Bearer <token>
```

#### Create Delivery
```http
POST /api/logistics/deliveries
Authorization: Bearer <token>
Content-Type: application/json

{
  "trackingNumber": "TRK123456",
  "destination": "New York, NY",
  "status": "IN_TRANSIT"
}
```

#### Update Delivery Status
```http
PUT /api/logistics/deliveries/123/status
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "DELIVERED"
}
```

---

### Warehouse Service (`/api/warehouse/*`)

#### List Products
```http
GET /api/warehouse/products
Authorization: Bearer <token>
```

#### Find by Product Code
```http
GET /api/warehouse/products/code/PROD-001
Authorization: Bearer <token>
```

#### Products Needing Reorder
```http
GET /api/warehouse/products/reorder
Authorization: Bearer <token>
```

#### Adjust Stock Levels
```http
PUT /api/warehouse/products/123/adjust-stock
Authorization: Bearer <token>
Content-Type: application/json

{
  "quantity": -50,
  "reason": "SALE"
}
```

---

## 👨‍💻 Development Workflow

### Adding a New Microservice

1. **Add module to `settings.gradle`**
   ```groovy
   include 'new-service'
   ```

2. **Create `build.gradle`**
   ```groovy
   dependencies {
       implementation project(':common-lib')
       implementation 'org.springframework.boot:spring-boot-starter-web'
       implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
       implementation 'org.springframework.cloud:spring-cloud-starter-netflix-eureka-client'
   }
   ```

3. **Create main application class**
   ```java
   @SpringBootApplication
   @EnableDiscoveryClient
   @EnableJpaAuditing
   public class NewServiceApplication {
       public static void main(String[] args) {
           SpringApplication.run(NewServiceApplication.class, args);
       }
   }
   ```

4. **Configure `application.properties`**
   ```properties
   spring.application.name=new-service
   server.port=8085
   eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
   ```

5. **Add Security Configuration (wire JwtAuthFilter)**
   ```java
   @Configuration
   @EnableWebSecurity
   public class SecurityConfig {
       @Bean
       public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) {
           return http
               .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
               // ... other config
               .build();
       }
   }
   ```

### Creating Multi-Tenant Entities

Always extend `BaseEntity` for automatic tenant isolation:

```java
@Entity
@Table(name = "your_table")
@Getter
@Setter
public class YourEntity extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Your fields here
    
    // tenant_id, createdAt, updatedAt inherited from BaseEntity
}
```

### Testing Multi-Tenancy

```java
@SpringBootTest
class YourEntityRepositoryTest {
    
    @Autowired
    private YourEntityRepository repository;
    
    @Test
    void shouldFilterByTenant() {
        // Simulate JWT filter setting tenant context
        TenantContext.setTenantId("tenant-1");
        
        YourEntity entity = new YourEntity();
        repository.save(entity);  // tenant_id auto-injected
        
        List<YourEntity> results = repository.findAll();
        
        // Only tenant-1's data returned
        assertThat(results).allMatch(e -> e.getTenantId().equals("tenant-1"));
        
        TenantContext.clear();
    }
}
```

---

## 📖 Code Patterns & Best Practices

### 1. Repository Pattern

Use Spring Data JPA for standard queries:

```java
@Repository
public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {
    
    // Hibernate automatically adds: WHERE tenant_id = :currentTenantId
    List<ShopOrder> findByStatus(String status);
    
    Optional<ShopOrder> findByOrderNumber(String orderNumber);
    
    @Query("SELECT o FROM ShopOrder o WHERE o.createdAt > :since")
    List<ShopOrder> findRecentOrders(@Param("since") LocalDateTime since);
}
```

### 2. Service Layer Pattern

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class ShopOrderService {
    
    private final ShopOrderRepository repository;
    
    @Transactional(readOnly = true)
    public List<ShopOrder> listOrders() {
        String tenantId = TenantContext.getTenantId();
        log.info("Listing orders for tenant: {}", tenantId);
        return repository.findAll();  // Auto-filtered by tenant_id
    }
    
    @Transactional
    public ShopOrder createOrder(ShopOrder order) {
        // tenant_id will be auto-injected via @PrePersist
        return repository.save(order);
    }
}
```

### 3. Exception Handling

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
        String tenantId = TenantContext.getTenantId();
        ErrorResponse error = new ErrorResponse(
            ex.getMessage(),
            tenantId,
            LocalDateTime.now()
        );
        return ResponseEntity.badRequest().body(error);
    }
}
```

### 4. DTOs and Validation

```java
@Data
public class CreateOrderRequest {
    
    @NotBlank(message = "Order number is required")
    private String orderNumber;
    
    @NotNull
    @Min(1)
    private Integer quantity;
    
    @Pattern(regexp = "PENDING|IN_PROGRESS|COMPLETED")
    private String status;
}
```

### 5. Logging with Tenant Context

```java
@Slf4j
@Service
public class LogisticsService {
    
    public void processDelivery(Long deliveryId) {
        // tenant_id automatically in MDC (set by JwtAuthFilter)
        log.info("Processing delivery: {}", deliveryId);
        // Output: [tenant_id=acme-corp] Processing delivery: 123
    }
}
```

### 6. Batch Operations with JDBC (Performance)

For bulk inserts, bypass JPA and use JDBC:

```java
@Service
@RequiredArgsConstructor
public class BatchImportService {
    
    private final JdbcTemplate jdbcTemplate;
    
    @Transactional
    public void batchInsert(List<ShopOrder> orders) {
        String tenantId = TenantContext.getTenantId();
        
        String sql = "INSERT INTO shop_orders (tenant_id, order_number, status, quantity) VALUES (?, ?, ?, ?)";
        
        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ShopOrder order = orders.get(i);
                ps.setString(1, tenantId);  // Manual tenant_id injection
                ps.setString(2, order.getOrderNumber());
                ps.setString(3, order.getStatus());
                ps.setInt(4, order.getQuantity());
            }
            
            @Override
            public int getBatchSize() {
                return orders.size();
            }
        });
    }
}
```

---

## 🗄 Database Schema

All services share a single SQL Server database with the following key tables:

### organizations
```sql
CREATE TABLE organizations (
    id UNIQUEIDENTIFIER PRIMARY KEY DEFAULT NEWID(),
    org_name NVARCHAR(100) NOT NULL UNIQUE,
    org_prefix NVARCHAR(50) NOT NULL,
    created_at DATETIME2 DEFAULT GETDATE()
);
```

### users
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    tenant_id UNIQUEIDENTIFIER NOT NULL,
    username NVARCHAR(100) NOT NULL UNIQUE,
    password NVARCHAR(255) NOT NULL,
    role_type NVARCHAR(20) NOT NULL,  -- SUPER_ADMIN, ADMIN, USER
    access_inventory BIT DEFAULT 0,
    access_logistics BIT DEFAULT 0,
    access_digital_factory BIT DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE(),
    FOREIGN KEY (tenant_id) REFERENCES organizations(id)
);
```

### shop_orders (Digital Factory)
```sql
CREATE TABLE shop_orders (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    tenant_id UNIQUEIDENTIFIER NOT NULL,
    order_number NVARCHAR(50) NOT NULL,
    status NVARCHAR(20) NOT NULL,
    quantity INT,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2,
    FOREIGN KEY (tenant_id) REFERENCES organizations(id)
);
CREATE INDEX idx_shop_orders_tenant ON shop_orders(tenant_id);
```

### deliveries (Logistics)
```sql
CREATE TABLE deliveries (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    tenant_id UNIQUEIDENTIFIER NOT NULL,
    tracking_number NVARCHAR(50) NOT NULL,
    destination NVARCHAR(255),
    status NVARCHAR(20),
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2,
    FOREIGN KEY (tenant_id) REFERENCES organizations(id)
);
CREATE INDEX idx_deliveries_tenant ON deliveries(tenant_id);
```

### warehouse_products (Warehouse)
```sql
CREATE TABLE warehouse_products (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    tenant_id UNIQUEIDENTIFIER NOT NULL,
    product_code NVARCHAR(50) NOT NULL,
    product_name NVARCHAR(200),
    stock_quantity INT DEFAULT 0,
    reorder_level INT DEFAULT 0,
    created_at DATETIME2 DEFAULT GETDATE(),
    updated_at DATETIME2,
    FOREIGN KEY (tenant_id) REFERENCES organizations(id)
);
CREATE INDEX idx_warehouse_products_tenant ON warehouse_products(tenant_id);
```

---

## 🌍 Environment Configuration

### Development Profile (`application-dev.properties`)

```properties
# Non-production database
spring.datasource.url=jdbc:sqlserver://dev-server:1433;databaseName=mes_dev

# Debug logging
logging.level.com.mes=DEBUG
logging.level.org.hibernate.SQL=DEBUG

# Local observability
management.zipkin.tracing.endpoint=http://localhost:9411
```

### Production Profile (`application-prod.properties`)

```properties
# Production database
spring.datasource.url=jdbc:sqlserver://prod-server:1433;databaseName=mes_prod

# Info-level logging
logging.level.com.mes=INFO
logging.level.org.hibernate.SQL=WARN

# Production observability
management.zipkin.tracing.endpoint=https://zipkin.production.example.com
```

**Critical**: HikariCP connection pool settings are **identical** across profiles for environment parity:

```properties
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.idle-timeout=300000
spring.datasource.hikari.max-lifetime=1200000
spring.datasource.hikari.connection-timeout=20000
```

---

## 🐛 Troubleshooting

### Common Issues

#### 1. "Tenant context not set" exception
**Cause**: `JwtAuthFilter` not properly configured or JWT missing `tenant_id` claim  
**Solution**: Ensure JWT contains `tenant_id` and filter is registered before security chain

#### 2. Cross-tenant data leak
**Cause**: Entity doesn't extend `BaseEntity` or manual queries missing tenant filter  
**Solution**: Always extend `BaseEntity` and use Spring Data JPA repositories

#### 3. Service not registering with Eureka
**Cause**: Eureka server not running or incorrect configuration  
**Solution**: Start Eureka first, verify `eureka.client.service-url.defaultZone`

#### 4. JWT parsing errors
**Cause**: Secret key mismatch between Auth Service and microservices  
**Solution**: Ensure `jwt.secret-key` is identical across all services

---

## 📄 License

**Proprietary** - All rights reserved

---

## 🤝 Contributing

This is a private enterprise project. For contribution guidelines, contact the architecture team.

---

## 📞 Support

For technical support or architecture questions:
- **Team Lead**: [Your Name]
- **Slack Channel**: `#mes-control-tower-dev`
- **Documentation**: [Internal Wiki](https://wiki.example.com/mes-control-tower)

---

**Last Updated**: February 2026 | **Version**: 1.0.0
