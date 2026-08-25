# Sapphire Wellness Partner Service - Agent Documentation

## Overview
The Sapphire Wellness Partner Service is a comprehensive Spring Boot B2B onboarding API for managing wellness partners (gyms, labs, clinics) and their services. It provides complete lifecycle management with flexible metadata support using JSONB and vector embeddings for semantic search.

## Purpose & Role in Landscape
This service acts as the **partner and service catalog management system**, providing:
- **Partner Lifecycle Management**: DRAFT → SUBMITTED → VERIFIED → ACTIVE → SUSPENDED → TERMINATED
- **Service Catalog**: Manage wellness services with pricing, availability, and contracts
- **User Entitlements**: Link users to services they can access
- **Metadata Flexibility**: JSONB support for labels, annotations, tags, and links
- **Vector Embeddings**: 1024-dimensional embeddings for semantic search (pgvector)
- **State Machines**: Controlled status transitions with validation

The service is the source of truth for all partner and service data in the Sapphire wellness platform.

## Integration Points
- **Upstream**: 
  - Admin/Operations portals - Partner and service management
  - `sapphire-business-onboarding-service` - Workflow-based onboarding
- **Downstream Services**:
  - PostgreSQL with pgvector (port 5432) - Partner and service data
  - `sapphire-partner-service-search` - Searches partner services
- **Consumers**:
  - `recommendation-workflow-service` - Service recommendations
  - Frontend applications - Service discovery

## Boundary Conditions

### Partner Management
- **Lifecycle States**: DRAFT, SUBMITTED, VERIFIED, ACTIVE, SUSPENDED, TERMINATED
- **Required Fields**: partnerCode, name, partnerType, contactEmail, country, timezone
- **Partner Types**: GYM, LAB, CLINIC, NUTRITIONIST, THERAPIST, PHARMACY, HOSPITAL
- **KYC Documents**: Business license, tax ID, certifications
- **Address Types**: Registered, operational

### Service Management
- **Lifecycle States**: DRAFT, REVIEW, ACTIVE, PAUSED, RETIRED, REJECTED
- **Required Fields**: serviceCode, name, category, serviceType
- **Categories**: FITNESS, NUTRITION, MENTAL_HEALTH, MEDICAL, WELLNESS
- **Service Types**: PHYSICAL, DIGITAL, HYBRID
- **Pricing Models**: FREE, SUBSCRIPTION, PER_USE
- **Billing Cycles**: DAILY, WEEKLY, MONTHLY, QUARTERLY, YEARLY
- **Vector Embeddings**: Optional 1024-dimensional vectors for semantic search

### Entitlement System
- **User-Service Mapping**: Links users to accessible services
- **Status**: ACTIVE, EXPIRED, SUSPENDED, CANCELLED
- **Usage Tracking**: Current usage count and limits
- **Expiration**: Start and end dates for access

### Metadata Support
- **Labels**: Key-value pairs for categorization (e.g., tier: gold)
- **Tags**: Array of strings for tagging (e.g., ["fitness", "yoga"])
- **Annotations**: Extended metadata (e.g., sapphire.io/version: 1.0)
- **Links**: Related resources (e.g., booking URLs, content links)
- **Storage**: JSONB columns with GIN indexes

### Pagination
- **Default Page Size**: 20
- **Max Page Size**: 100
- **Sort Options**: Multiple fields with asc/desc
- **Response**: Spring Data Page object with metadata

### State Transitions
- **Partner**: submit(), verify(), activate(), suspend(), terminate()
- **Service**: activate(), pause(), retire(), reject()
- **Validation**: Only valid transitions allowed
- **Audit**: All transitions tracked with timestamps

### Known Limitations
- **No Bulk Operations**: Single entity operations only
- **No Versioning**: No historical versions of entities
- **No Soft Delete**: Terminated/retired entities remain in database
- **No Multi-tenancy**: Single database for all partners
- **No Workflow Integration**: State changes are synchronous

## Tech Stack

### Core Framework
- **Java 17** - Programming language (LTS)
- **Spring Boot 3.2.x** - Application framework
- **Maven** - Build tool

### Spring Boot Starters
- **spring-boot-starter-web** - REST API
- **spring-boot-starter-data-jpa** - Database access
- **spring-boot-starter-validation** - Bean validation

### Database
- **PostgreSQL 14+** - Relational database
- **pgvector** - Vector operations for embeddings
- **Hibernate** - ORM
- **Flyway** - Database migrations
- **Hypersistence Utils** - JSONB support

### Data & Validation
- **Jakarta Bean Validation** - Request validation
- **Lombok** - Boilerplate reduction
- **Jackson** - JSON serialization

### Testing
- **JUnit 5** - Unit testing
- **Spring Boot Test** - Integration testing
- **Testcontainers** - Database testing (optional)

### Deployment
- **Docker** - Containerization
- **Port 8085** - HTTP REST API (configurable)
- **Health Check** - Spring Boot Actuator

## Architecture Pattern
- **REST API** - Synchronous HTTP endpoints
- **Repository Pattern** - Spring Data JPA repositories
- **Service Layer** - Business logic and state transitions
- **DTO Pattern** - Request/Response data transfer objects
- **State Machine Pattern** - Controlled lifecycle transitions
- **JSONB Pattern** - Flexible metadata storage
- **Vector Search Pattern** - Embeddings for semantic search
- **Pagination Pattern** - Spring Data Page support
- **Audit Pattern** - Timestamps for all entities