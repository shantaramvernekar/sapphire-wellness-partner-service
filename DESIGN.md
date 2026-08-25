# B2B Onboarding API - Complete Design Document

## 1. Project Overview

A Spring Boot-based B2B Onboarding API for a Health and Wellness platform that enables partner and service management with a canonical resource structure supporting metadata (labels, annotations, tags, links).

### Technology Stack
- **Java**: 17 (LTS)
- **Spring Boot**: 3.2.x
- **Database**: PostgreSQL 14+
- **Build Tool**: Maven
- **ORM**: Spring Data JPA / Hibernate
- **Database Migration**: Flyway

---

## 2. Database Schema Design

### 2.1 Partner Tables

#### partner
```sql
CREATE TABLE partner (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    partner_type VARCHAR(50) NOT NULL,  -- GYM, LAB, INSURER, CORPORATE
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- DRAFT, SUBMITTED, VERIFIED, ACTIVE, SUSPENDED, TERMINATED
    onboarding_date TIMESTAMP,
    country VARCHAR(50) NOT NULL,
    timezone VARCHAR(50) NOT NULL,
    contact_email VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(50),
    
    -- Metadata as JSONB
    labels JSONB DEFAULT '{}',
    annotations JSONB DEFAULT '{}',
    tags JSONB DEFAULT '[]',
    links JSONB DEFAULT '[]',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

CREATE INDEX idx_partner_code ON partner(partner_code);
CREATE INDEX idx_partner_status ON partner(status);
CREATE INDEX idx_partner_type ON partner(partner_type);
CREATE INDEX idx_partner_labels ON partner USING GIN(labels);
CREATE INDEX idx_partner_tags ON partner USING GIN(tags);
```

#### partner_address
```sql
CREATE TABLE partner_address (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partner(id) ON DELETE CASCADE,
    address_type VARCHAR(30) NOT NULL, -- REGISTERED, OPERATIONAL
    line1 TEXT NOT NULL,
    line2 TEXT,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_partner_address_partner_id ON partner_address(partner_id);
CREATE INDEX idx_partner_address_type ON partner_address(address_type);
```

#### partner_kyc
```sql
CREATE TABLE partner_kyc (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partner(id) ON DELETE CASCADE,
    document_type VARCHAR(50) NOT NULL, -- GST, PAN, LICENSE, INCORPORATION_CERT
    document_number VARCHAR(100) NOT NULL,
    document_url TEXT,
    verification_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, VERIFIED, REJECTED
    verified_at TIMESTAMP,
    verified_by VARCHAR(100),
    rejection_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(partner_id, document_type)
);

CREATE INDEX idx_partner_kyc_partner_id ON partner_kyc(partner_id);
CREATE INDEX idx_partner_kyc_status ON partner_kyc(verification_status);
```

### 2.2 Service Tables

#### partner_service
```sql
CREATE TABLE partner_service (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    partner_id UUID NOT NULL REFERENCES partner(id) ON DELETE CASCADE,
    service_code VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL, -- FITNESS, NUTRITION, MENTAL_HEALTH, DIAGNOSTICS
    service_type VARCHAR(50) NOT NULL, -- DIGITAL, PHYSICAL, HYBRID
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- DRAFT, REVIEW, ACTIVE, PAUSED, RETIRED
    description TEXT,
    
    -- Metadata as JSONB
    labels JSONB DEFAULT '{}',
    annotations JSONB DEFAULT '{}',
    tags JSONB DEFAULT '[]',
    links JSONB DEFAULT '[]',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    UNIQUE (partner_id, service_code)
);

CREATE INDEX idx_service_partner_id ON partner_service(partner_id);
CREATE INDEX idx_service_code ON partner_service(service_code);
CREATE INDEX idx_service_status ON partner_service(status);
CREATE INDEX idx_service_category ON partner_service(category);
CREATE INDEX idx_service_labels ON partner_service USING GIN(labels);
CREATE INDEX idx_service_tags ON partner_service USING GIN(tags);
```

#### service_pricing
```sql
CREATE TABLE service_pricing (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id UUID NOT NULL REFERENCES partner_service(id) ON DELETE CASCADE,
    pricing_model VARCHAR(50) NOT NULL, -- FREE, SUBSCRIPTION, PER_USE, TIERED
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    amount DECIMAL(10,2) NOT NULL,
    billing_cycle VARCHAR(30), -- MONTHLY, YEARLY, QUARTERLY, ONE_TIME
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_service_pricing_service_id ON service_pricing(service_id);
```

#### service_availability
```sql
CREATE TABLE service_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id UUID NOT NULL REFERENCES partner_service(id) ON DELETE CASCADE,
    country VARCHAR(50) NOT NULL,
    city VARCHAR(100),
    platform VARCHAR(30) NOT NULL, -- APP, WEB, OFFLINE
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(service_id, country, city, platform)
);

CREATE INDEX idx_service_availability_service_id ON service_availability(service_id);
CREATE INDEX idx_service_availability_country ON service_availability(country);
```

#### service_contract
```sql
CREATE TABLE service_contract (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id UUID NOT NULL REFERENCES partner_service(id) ON DELETE CASCADE,
    contract_start DATE NOT NULL,
    contract_end DATE,
    revenue_share DECIMAL(5,2), -- Percentage (e.g., 15.50 for 15.5%)
    sla JSONB, -- Service Level Agreement details
    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT', -- DRAFT, ACTIVE, EXPIRED, TERMINATED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_service_contract_service_id ON service_contract(service_id);
CREATE INDEX idx_service_contract_status ON service_contract(status);
```

### 2.3 Entitlement Tables

#### user_entitlement
```sql
CREATE TABLE user_entitlement (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    service_id UUID NOT NULL REFERENCES partner_service(id) ON DELETE CASCADE,
    entitlement_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, EXPIRED, SUSPENDED, CANCELLED
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP,
    usage_count INTEGER DEFAULT 0,
    usage_limit INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(user_id, service_id)
);

CREATE INDEX idx_user_entitlement_user_id ON user_entitlement(user_id);
CREATE INDEX idx_user_entitlement_service_id ON user_entitlement(service_id);
CREATE INDEX idx_user_entitlement_status ON user_entitlement(entitlement_status);
CREATE INDEX idx_user_entitlement_dates ON user_entitlement(start_date, end_date);
```

### 2.4 Audit Tables (Optional but Recommended)

#### audit_log
```sql
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type VARCHAR(50) NOT NULL, -- PARTNER, SERVICE, ENTITLEMENT
    entity_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL, -- CREATE, UPDATE, DELETE, STATUS_CHANGE
    old_value JSONB,
    new_value JSONB,
    performed_by VARCHAR(100),
    performed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(50),
    user_agent TEXT
);

CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_performed_at ON audit_log(performed_at);
```

---

## 3. Project Structure

```
b2b-onboarding-api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── sapphire/
│   │   │           └── wellness/
│   │   │               ├── B2BOnboardingApiApplication.java
│   │   │               ├── config/
│   │   │               │   ├── DatabaseConfig.java
│   │   │               │   └── WebConfig.java
│   │   │               ├── controller/
│   │   │               │   ├── PartnerController.java
│   │   │               │   └── ServiceController.java
│   │   │               ├── dto/
│   │   │               │   ├── request/
│   │   │               │   │   ├── PartnerCreateRequest.java
│   │   │               │   │   ├── PartnerUpdateRequest.java
│   │   │               │   │   ├── ServiceCreateRequest.java
│   │   │               │   │   └── ServiceUpdateRequest.java
│   │   │               │   ├── response/
│   │   │               │   │   ├── PartnerResponse.java
│   │   │               │   │   └── ServiceResponse.java
│   │   │               │   └── common/
│   │   │               │       ├── MetadataDto.java
│   │   │               │       ├── SpecDto.java
│   │   │               │       └── LinkDto.java
│   │   │               ├── entity/
│   │   │               │   ├── Partner.java
│   │   │               │   ├── PartnerAddress.java
│   │   │               │   ├── PartnerKyc.java
│   │   │               │   ├── PartnerService.java
│   │   │               │   ├── ServicePricing.java
│   │   │               │   ├── ServiceAvailability.java
│   │   │               │   ├── ServiceContract.java
│   │   │               │   └── UserEntitlement.java
│   │   │               ├── repository/
│   │   │               │   ├── PartnerRepository.java
│   │   │               │   ├── PartnerAddressRepository.java
│   │   │               │   ├── PartnerKycRepository.java
│   │   │               │   ├── PartnerServiceRepository.java
│   │   │               │   ├── ServicePricingRepository.java
│   │   │               │   ├── ServiceAvailabilityRepository.java
│   │   │               │   ├── ServiceContractRepository.java
│   │   │               │   └── UserEntitlementRepository.java
│   │   │               ├── service/
│   │   │               │   ├── PartnerService.java
│   │   │               │   ├── PartnerServiceImpl.java
│   │   │               │   ├── ServiceManagementService.java
│   │   │               │   └── ServiceManagementServiceImpl.java
│   │   │               ├── exception/
│   │   │               │   ├── GlobalExceptionHandler.java
│   │   │               │   ├── ResourceNotFoundException.java
│   │   │               │   ├── InvalidStatusTransitionException.java
│   │   │               │   ├── DuplicateResourceException.java
│   │   │               │   └── ValidationException.java
│   │   │               ├── enums/
│   │   │               │   ├── PartnerStatus.java
│   │   │               │   ├── PartnerType.java
│   │   │               │   ├── ServiceStatus.java
│   │   │               │   ├── ServiceCategory.java
│   │   │               │   ├── ServiceType.java
│   │   │               │   └── EntitlementStatus.java
│   │   │               └── util/
│   │   │                   ├── MetadataMapper.java
│   │   │                   └── ValidationUtils.java
│   │   └── resources/
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       ├── application-prod.yml
│   │       └── db/
│   │           └── migration/
│   │               ├── V1__create_partner_tables.sql
│   │               ├── V2__create_service_tables.sql
│   │               ├── V3__create_entitlement_tables.sql
│   │               └── V4__create_indexes.sql
│   └── test/
│       └── java/
│           └── com/
│               └── sapphire/
│                   └── wellness/
│                       ├── controller/
│                       ├── service/
│                       └── repository/
├── pom.xml
└── README.md
```

---

## 4. API Endpoints Design

### 4.1 Partner APIs

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/api/v1/partners` | Create partner | PartnerCreateRequest | PartnerResponse |
| GET | `/api/v1/partners/{id}` | Get partner by ID | - | PartnerResponse |
| GET | `/api/v1/partners` | List partners (with filters) | Query params | Page<PartnerResponse> |
| PUT | `/api/v1/partners/{id}` | Update partner | PartnerUpdateRequest | PartnerResponse |
| POST | `/api/v1/partners/{id}/submit` | Submit for verification | - | PartnerResponse |
| POST | `/api/v1/partners/{id}/verify` | Verify partner | VerificationRequest | PartnerResponse |
| POST | `/api/v1/partners/{id}/activate` | Activate partner | - | PartnerResponse |
| POST | `/api/v1/partners/{id}/suspend` | Suspend partner | SuspensionRequest | PartnerResponse |
| POST | `/api/v1/partners/{id}/terminate` | Terminate partner | TerminationRequest | PartnerResponse |

### 4.2 Service APIs

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| POST | `/api/v1/partners/{partnerId}/services` | Create service | ServiceCreateRequest | ServiceResponse |
| GET | `/api/v1/partners/{partnerId}/services` | List partner services | Query params | Page<ServiceResponse> |
| GET | `/api/v1/services/{serviceId}` | Get service by ID | - | ServiceResponse |
| PUT | `/api/v1/services/{serviceId}` | Update service | ServiceUpdateRequest | ServiceResponse |
| POST | `/api/v1/services/{serviceId}/activate` | Activate service | - | ServiceResponse |
| POST | `/api/v1/services/{serviceId}/pause` | Pause service | - | ServiceResponse |
| POST | `/api/v1/services/{serviceId}/retire` | Retire service | - | ServiceResponse |

### 4.3 Query Parameters for Listing

**Partners:**
- `status`: Filter by status (DRAFT, ACTIVE, etc.)
- `partnerType`: Filter by type (GYM, LAB, etc.)
- `country`: Filter by country
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)
- `sort`: Sort field and direction (e.g., `createdAt,desc`)

**Services:**
- `status`: Filter by status
- `category`: Filter by category
- `serviceType`: Filter by type
- `page`, `size`, `sort`: Same as partners

---

## 5. Request/Response Models

### 5.1 Partner Models

#### PartnerCreateRequest
```json
{
  "spec": {
    "partnerCode": "GYM-ANYTIME-IND",
    "name": "Anytime Fitness India",
    "partnerType": "GYM",
    "contactEmail": "ops@anytimefitness.in",
    "contactPhone": "+91-9876543210",
    "country": "IN",
    "timezone": "Asia/Kolkata"
  },
  "metadata": {
    "labels": {
      "tier": "gold",
      "region": "south-india"
    },
    "annotations": {
      "io.sapphire.partner.onboardedBy": "sales-team-3"
    },
    "tags": ["fitness", "gym"],
    "links": [
      {
        "rel": "website",
        "href": "https://www.anytimefitness.co.in"
      }
    ]
  }
}
```

#### PartnerResponse
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "status": "DRAFT",
  "spec": {
    "partnerCode": "GYM-ANYTIME-IND",
    "name": "Anytime Fitness India",
    "partnerType": "GYM",
    "contactEmail": "ops@anytimefitness.in",
    "contactPhone": "+91-9876543210",
    "country": "IN",
    "timezone": "Asia/Kolkata"
  },
  "metadata": {
    "labels": {
      "tier": "gold",
      "region": "south-india"
    },
    "annotations": {
      "io.sapphire.partner.onboardedBy": "sales-team-3"
    },
    "tags": ["fitness", "gym"],
    "links": [
      {
        "rel": "website",
        "href": "https://www.anytimefitness.co.in"
      }
    ]
  },
  "createdAt": "2026-02-10T10:00:00Z",
  "updatedAt": "2026-02-10T10:00:00Z"
}
```

### 5.2 Service Models

#### ServiceCreateRequest
```json
{
  "spec": {
    "serviceCode": "YOGA-ONLINE-30D",
    "name": "30 Day Online Yoga Program",
    "category": "FITNESS",
    "serviceType": "DIGITAL",
    "description": "Instructor-led online yoga program"
  },
  "metadata": {
    "labels": {
      "difficulty": "beginner",
      "language": "en"
    },
    "annotations": {
      "io.sapphire.service.contentOwner": "yoga-team",
      "io.sapphire.service.sla": "99.5"
    },
    "tags": ["yoga", "mindfulness"],
    "links": [
      {
        "rel": "content",
        "href": "https://partner.site/yoga"
      }
    ]
  }
}
```

#### ServiceResponse
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "partnerId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "DRAFT",
  "spec": {
    "serviceCode": "YOGA-ONLINE-30D",
    "name": "30 Day Online Yoga Program",
    "category": "FITNESS",
    "serviceType": "DIGITAL",
    "description": "Instructor-led online yoga program"
  },
  "metadata": {
    "labels": {
      "difficulty": "beginner",
      "language": "en"
    },
    "annotations": {
      "io.sapphire.service.contentOwner": "yoga-team",
      "io.sapphire.service.sla": "99.5"
    },
    "tags": ["yoga", "mindfulness"],
    "links": [
      {
        "rel": "content",
        "href": "https://partner.site/yoga"
      }
    ]
  },
  "createdAt": "2026-02-10T11:00:00Z",
  "updatedAt": "2026-02-10T11:00:00Z"
}
```

---

## 6. State Machine Design

### 6.1 Partner Status Transitions

```
DRAFT → SUBMITTED → VERIFIED → ACTIVE
                                  ↓
                              SUSPENDED ⟷ ACTIVE
                                  ↓
                              TERMINATED (final)
```

**Valid Transitions:**
- DRAFT → SUBMITTED
- SUBMITTED → VERIFIED (on successful verification)
- SUBMITTED → DRAFT (on rejection)
- VERIFIED → ACTIVE
- ACTIVE → SUSPENDED
- SUSPENDED → ACTIVE
- ACTIVE → TERMINATED
- SUSPENDED → TERMINATED

### 6.2 Service Status Transitions

```
DRAFT → REVIEW → ACTIVE
                   ↓
                 PAUSED ⟷ ACTIVE
                   ↓
                RETIRED (final)
```

**Valid Transitions:**
- DRAFT → REVIEW
- REVIEW → ACTIVE (on approval)
- REVIEW → DRAFT (on rejection)
- ACTIVE → PAUSED
- PAUSED → ACTIVE
- ACTIVE → RETIRED
- PAUSED → RETIRED

---

## 7. Validation Rules

### 7.1 Partner Validation

**Required Fields:**
- `partnerCode`: Unique, 3-50 characters, alphanumeric with hyphens
- `name`: 3-255 characters
- `partnerType`: Must be valid enum value
- `contactEmail`: Valid email format
- `country`: ISO 3166-1 alpha-2 code
- `timezone`: Valid IANA timezone

**Business Rules:**
- Partner code must be unique across the system
- Cannot update partner code after creation
- Cannot delete partner with active services
- Cannot activate partner without verified KYC

### 7.2 Service Validation

**Required Fields:**
- `serviceCode`: Unique per partner, 3-100 characters
- `name`: 3-255 characters
- `category`: Must be valid enum value
- `serviceType`: Must be valid enum value

**Business Rules:**
- Service code must be unique within partner scope
- Cannot activate service without active partner
- Cannot retire service with active entitlements
- Service must have at least one pricing model before activation

---

## 8. Error Response Format

```json
{
  "timestamp": "2026-02-10T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/partners",
  "errors": [
    {
      "field": "spec.contactEmail",
      "message": "Invalid email format",
      "rejectedValue": "invalid-email"
    }
  ]
}
```

---

## 9. Key Design Decisions

### 9.1 JSONB for Metadata
- **Rationale**: Flexible schema for labels, annotations, tags, and links
- **Benefits**: No schema changes needed for new metadata fields
- **Trade-offs**: Slightly more complex querying, but GIN indexes help

### 9.2 UUID Primary Keys
- **Rationale**: Distributed system friendly, no collision risk
- **Benefits**: Can generate IDs client-side, better for microservices
- **Trade-offs**: Slightly larger storage than BIGINT

### 9.3 Soft Deletes via Status
- **Rationale**: Maintain audit trail and data integrity
- **Benefits**: Can restore data, maintain referential integrity
- **Implementation**: Use status fields (TERMINATED, RETIRED) instead of DELETE

### 9.4 Separate Tables for Related Data
- **Rationale**: Normalize data, maintain data integrity
- **Benefits**: Easier to query, update, and maintain
- **Examples**: partner_address, partner_kyc, service_pricing

### 9.5 Flyway for Database Migrations
- **Rationale**: Version control for database schema
- **Benefits**: Reproducible deployments, rollback capability
- **Convention**: V{version}__{description}.sql

---

## 10. Maven Dependencies (pom.xml)

```xml
<dependencies>
    <!-- Spring Boot Starters -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    
    <!-- PostgreSQL Driver -->
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <scope>runtime</scope>
    </dependency>
    
    <!-- Flyway for Database Migration -->
    <dependency>
        <groupId>org.flywaydb</groupId>
        <artifactId>flyway-core</artifactId>
    </dependency>
    
    <!-- Lombok (Optional but recommended) -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    
    <!-- Testing -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 11. Configuration (application.yml)

```yaml
spring:
  application:
    name: b2b-onboarding-api
  
  datasource:
    url: jdbc:postgresql://localhost:5432/wellness_db
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:postgres}
    driver-class-name: org.postgresql.Driver
    
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        
  flyway:
    enabled: true
    baseline-on-migrate: true
    locations: classpath:db/migration

server:
  port: 8080
  servlet:
    context-path: /api/v1

logging:
  level:
    com.sapphire.wellness: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
```

---

## 12. Next Steps for Implementation

1. **Setup Project**: Create Maven project with Spring Initializr
2. **Database Setup**: Create PostgreSQL database and run migrations
3. **Entity Layer**: Implement JPA entities with proper annotations
4. **Repository Layer**: Create Spring Data JPA repositories
5. **Service Layer**: Implement business logic and state transitions
6. **Controller Layer**: Create REST controllers with proper validation
7. **Exception Handling**: Implement global exception handler
8. **Testing**: Write unit and integration tests
9. **Documentation**: Add API documentation (optional: Swagger)
10. **Deployment**: Package and deploy application

---

## 13. Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    Admin / Partner Portal                    │
│                     (Frontend Application)                   │
└────────────────────────────┬────────────────────────────────┘
                             │ REST APIs (JSON)
                             │
┌────────────────────────────▼────────────────────────────────┐
│              Wellness Partner Service (Spring Boot)          │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │              Controller Layer                         │  │
│  │  - PartnerController                                  │  │
│  │  - ServiceController                                  │  │
│  │  - GlobalExceptionHandler                            │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                      │
│  ┌────────────────────▼─────────────────────────────────┐  │
│  │              Service Layer                            │  │
│  │  - PartnerService (Business Logic)                    │  │
│  │  - ServiceManagementService                           │  │
│  │  - State Machine Logic                                │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                      │
│  ┌────────────────────▼─────────────────────────────────┐  │
│  │              Repository Layer                         │  │
│  │  - PartnerRepository (Spring Data JPA)                │  │
│  │  - PartnerServiceRepository                           │  │
│  │  - Other Repositories                                 │  │
│  └────────────────────┬─────────────────────────────────┘  │
│                       │                                      │
└───────────────────────┼──────────────────────────────────────┘
                        │ JDBC
                        │
┌───────────────────────▼──────────────────────────────────────┐
│                    PostgreSQL Database                        │
│                                                              │
│  Tables:                                                     │
│  - partner (with JSONB metadata)                             │
│  - partner_address                                           │
│  - partner_kyc                                               │
│  - partner_service (with JSONB metadata)                     │
│  - service_pricing                                           │
│  - service_availability                                      │
│  - service_contract                                          │
│  - user_entitlement                                          │
└──────────────────────────────────────────────────────────────┘
```

---

## 14. Sample Implementation Snippets

### 14.1 Partner Entity (Simplified)

```java
@Entity
@Table(name = "partner")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Partner {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "partner_code", unique = true, nullable = false)
    private String partnerCode;
    
    @Column(nullable = false)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "partner_type", nullable = false)
    private PartnerType partnerType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PartnerStatus status = PartnerStatus.DRAFT;
    
    @Column(name = "contact_email", nullable = false)
    private String contactEmail;
    
    @Column(nullable = false)
    private String country;
    
    @Column(nullable = false)
    private String timezone;
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> labels = new HashMap<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> annotations = new HashMap<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> tags = new ArrayList<>();
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private List<Map<String, String>> links = new ArrayList<>();
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
```

### 14.2 Partner Repository

```java
@Repository
public interface PartnerRepository extends JpaRepository<Partner, UUID> {
    Optional<Partner> findByPartnerCode(String partnerCode);
    
    List<Partner> findByStatus(PartnerStatus status);
    
    List<Partner> findByPartnerType(PartnerType partnerType);
    
    @Query("SELECT p FROM Partner p WHERE p.country = :country AND p.status = :status")
    List<Partner> findByCountryAndStatus(
        @Param("country") String country, 
        @Param("status") PartnerStatus status
    );
}
```

### 14.3 Partner Service Interface

```java
public interface PartnerService {
    PartnerResponse createPartner(PartnerCreateRequest request);
    
    PartnerResponse getPartner(UUID id);
    
    Page<PartnerResponse> listPartners(PartnerFilterRequest filter, Pageable pageable);
    
    PartnerResponse updatePartner(UUID id, PartnerUpdateRequest request);
    
    PartnerResponse submitForVerification(UUID id);
    
    PartnerResponse verifyPartner(UUID id, VerificationRequest request);
    
    PartnerResponse activatePartner(UUID id);
    
    PartnerResponse suspendPartner(UUID id, SuspensionRequest request);
    
    PartnerResponse terminatePartner(UUID id, TerminationRequest request);
}
```

---

## 15. Testing Strategy

### 15.1 Unit Tests
- Test service layer business logic
- Test state transitions
- Test validation rules
- Mock repository layer

### 15.2 Integration Tests
- Test controller endpoints
- Test database operations
- Test complete request/response flow
- Use TestContainers for PostgreSQL

### 15.3 Test Coverage Goals
- Service Layer: 90%+
- Controller Layer: 85%+
- Repository Layer: 80%+

---

This design document provides a comprehensive blueprint for implementing the B2B Onboarding API. The next step would be to implement this design in code.