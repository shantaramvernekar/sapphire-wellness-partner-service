# B2B Onboarding API - Health & Wellness Platform

A comprehensive Spring Boot-based B2B Onboarding API for managing wellness partners and their services with support for metadata (labels, annotations, tags, and links).

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Documentation](#documentation)
- [API Endpoints](#api-endpoints)
- [Database Schema](#database-schema)
- [Project Structure](#project-structure)
- [Development](#development)
- [Testing](#testing)
- [Deployment](#deployment)
- [Contributing](#contributing)

---

## 🎯 Overview

The B2B Onboarding API enables health and wellness platforms to onboard partners (gyms, labs, clinics, etc.) and manage their services. It provides a robust, scalable solution with:

- **Partner Management**: Complete lifecycle management from draft to active/terminated
- **Service Management**: Catalog and manage wellness services offered by partners
- **Entitlement System**: Link users to services they can access
- **Flexible Metadata**: Support for labels, annotations, tags, and links using JSONB
- **State Machines**: Controlled status transitions with validation

---

## ✨ Features

### Partner Management
- ✅ Create, read, update partners
- ✅ Partner lifecycle: DRAFT → SUBMITTED → VERIFIED → ACTIVE → SUSPENDED → TERMINATED
- ✅ KYC document management
- ✅ Address management
- ✅ Flexible metadata support

### Service Management
- ✅ Create and manage services under partners
- ✅ Service lifecycle: DRAFT → REVIEW → ACTIVE → PAUSED → RETIRED → REJECTED
- ✅ Pricing models (FREE, SUBSCRIPTION, PER_USE)
- ✅ Multi-region availability
- ✅ Contract management with SLA support
- ✅ Vector embeddings for semantic search (1024 dimensions, pgvector)

### Entitlement System
- ✅ User-service entitlement mapping
- ✅ Usage tracking and limits
- ✅ Expiration management

### Technical Features
- ✅ RESTful API design
- ✅ JSONB support for flexible metadata
- ✅ Database migrations with Flyway
- ✅ Comprehensive validation
- ✅ Global exception handling
- ✅ Pagination support

---

## 🛠 Technology Stack

| Component | Technology |
|-----------|-----------|
| **Language** | Java 17 (LTS) |
| **Framework** | Spring Boot 3.2.x |
| **Database** | PostgreSQL 14+ |
| **ORM** | Spring Data JPA / Hibernate |
| **Migration** | Flyway |
| **Build Tool** | Maven |
| **Validation** | Jakarta Bean Validation |
| **JSON Support** | Hypersistence Utils (JSONB) |

---

## 🏗 Architecture

```
┌─────────────────────────────────────┐
│   Admin / Partner Portal (Client)   │
└──────────────┬──────────────────────┘
               │ REST APIs (JSON)
┌──────────────▼──────────────────────┐
│   Wellness Partner Service          │
│   (Spring Boot Application)         │
│                                     │
│  ┌────────────────────────────┐   │
│  │  Controller Layer          │   │
│  │  - PartnerController       │   │
│  │  - ServiceController       │   │
│  └────────────┬───────────────┘   │
│               │                     │
│  ┌────────────▼───────────────┐   │
│  │  Service Layer             │   │
│  │  - Business Logic          │   │
│  │  - State Transitions       │   │
│  └────────────┬───────────────┘   │
│               │                     │
│  ┌────────────▼───────────────┐   │
│  │  Repository Layer          │   │
│  │  - Spring Data JPA         │   │
│  └────────────┬───────────────┘   │
└───────────────┼─────────────────────┘
                │ JDBC
┌───────────────▼─────────────────────┐
│         PostgreSQL Database         │
│  - partner, partner_service         │
│  - Metadata stored as JSONB         │
└─────────────────────────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites

Ensure you have the following installed:
- Java 17 or higher
- Maven 3.8+
- PostgreSQL 14+
- Git

### Installation

1. **Clone the repository**
```bash
git clone <repository-url>
cd b2b-onboarding-api
```

2. **Create PostgreSQL database**
```sql
CREATE DATABASE sapphire;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
```

3. **Configure database connection**

Edit [`src/main/resources/application.yml`](src/main/resources/application.yml:1):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/sapphire
    username: your_username
    password: your_password
```

4. **Build the project**
```bash
mvn clean install
```

5. **Run the application**
```bash
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/sapphire-wellness-partner-service`

---

## 📚 Documentation

Comprehensive documentation is available in the following files:

- **[DESIGN.md](DESIGN.md)** - Complete system design including:
  - Database schema with all tables
  - API specifications
  - Request/Response models
  - State machine definitions
  - Configuration examples

- **[DIAGRAMS.md](DIAGRAMS.md)** - Visual documentation including:
  - Entity Relationship Diagrams
  - State Machine Diagrams
  - Sequence Diagrams
  - Component Architecture
  - Deployment Architecture

- **[IMPLEMENTATION_GUIDE.md](IMPLEMENTATION_GUIDE.md)** - Step-by-step implementation guide:
  - Project setup instructions
  - Code examples for each layer
  - Testing strategies
  - Deployment guidelines

---

## 🔌 API Endpoints

### Partner APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/partners` | Create a new partner |
| GET | `/partners/{id}` | Get partner by ID |
| GET | `/partners` | List all partners (paginated) |
| PUT | `/partners/{id}` | Update partner |
| POST | `/partners/{id}/submit` | Submit for verification |
| POST | `/partners/{id}/verify` | Verify partner |
| POST | `/partners/{id}/activate` | Activate partner |
| POST | `/partners/{id}/suspend` | Suspend partner |
| POST | `/partners/{id}/terminate` | Terminate partner |

### Service APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/services` | List all services (paginated) |
| POST | `/partners/{partnerId}/services` | Create service |
| GET | `/partners/{partnerId}/services` | List partner services |
| GET | `/services/{serviceId}` | Get service by ID |
| PUT | `/services/{serviceId}` | Update service (full) |
| PATCH | `/services/{serviceId}` | Update service (partial) |
| POST | `/services/{serviceId}/activate` | Activate service |
| POST | `/services/{serviceId}/pause` | Pause service |
| POST | `/services/{serviceId}/retire` | Retire service |

### User Subscription APIs

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/users/{userId}/subscriptions` | Subscribe to a service |
| DELETE | `/users/{userId}/subscriptions/{serviceId}` | Unsubscribe from a service |
| GET | `/users/{userId}/subscriptions` | List user's subscriptions |

### Example Requests

#### 1. Create Partner
```bash
curl -X POST http://localhost:8085/sapphire-wellness-partner-service/partners \
  -H "Content-Type: application/json" \
  -d '{
    "spec": {
      "partnerCode": "GYM-ANYTIME-IND",
      "name": "Anytime Fitness India",
      "partnerType": "GYM",
      "contactEmail": "ops@anytimefitness.in",
      "country": "IN",
      "timezone": "Asia/Kolkata"
    },
    "metadata": {
      "labels": {
        "tier": "gold",
        "region": "south-india"
      },
      "tags": ["fitness", "gym"]
    },
    "userId": "admin-user-id"
  }'
```

#### 2. List Partners with Pagination
```bash
# Default pagination (page 0, size 20)
curl http://localhost:8085/sapphire-wellness-partner-service/partners

# Custom page and size
curl "http://localhost:8085/sapphire-wellness-partner-service/partners?page=0&size=10"

# With sorting (ascending by name)
curl "http://localhost:8085/sapphire-wellness-partner-service/partners?page=0&size=10&sort=name,asc"

# Multiple sort fields
curl "http://localhost:8085/sapphire-wellness-partner-service/partners?page=0&size=10&sort=status,desc&sort=name,asc"

# Sort by nested field
curl "http://localhost:8085/sapphire-wellness-partner-service/partners?page=1&size=20&sort=createdAt,desc"
```

**Pagination Query Parameters:**
- `page` - Page number (0-based, default: 0)
- `size` - Page size (default: 20, max: 100)
- `sort` - Sort field and direction (format: `field,direction`)
  - Direction: `asc` (ascending) or `desc` (descending)
  - Can specify multiple sort parameters

**Pagination Response:**
```json
{
  "content": [
    {
      "id": "partner-uuid",
      "status": "ACTIVE",
      "spec": { ... },
      "metadata": { ... }
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": {
      "sorted": true,
      "unsorted": false
    }
  },
  "totalElements": 45,
  "totalPages": 5,
  "last": false,
  "first": true,
  "numberOfElements": 10,
  "size": 10,
  "number": 0
}
```

#### 3. List All Services with Pagination
```bash
# Default pagination (page 0, size 20)
curl http://localhost:8085/sapphire-wellness-partner-service/partner-services/services

# Custom page and size
curl "http://localhost:8085/sapphire-wellness-partner-service/partner-services/services?page=0&size=10"

# With sorting (by name ascending)
curl "http://localhost:8085/sapphire-wellness-partner-service/partner-services/services?page=0&size=10&sort=name,asc"

# Sort by status and creation date
curl "http://localhost:8085/sapphire-wellness-partner-service/partner-services/services?sort=status,desc&sort=createdAt,desc"
```

**Response:**
```json
{
  "content": [
    {
      "id": "service-uuid",
      "partnerId": "partner-uuid",
      "status": "ACTIVE",
      "spec": {
        "serviceCode": "YOGA-ONLINE-30D",
        "name": "30 Day Online Yoga Program",
        "category": "FITNESS",
        "serviceType": "DIGITAL"
      },
      "metadata": {
        "labels": {"difficulty": "beginner"},
        "tags": ["yoga", "mindfulness"]
      }
    }
  ],
  "totalElements": 50,
  "totalPages": 5,
  "size": 10,
  "number": 0
}
```

#### 4. Subscribe to Service
```bash
curl -X POST http://localhost:8085/sapphire-wellness-partner-service/users/{userId}/subscriptions \
  -H "Content-Type: application/json" \
  -d '{
    "serviceId": "service-uuid",
    "endDate": "2027-02-11T23:59:59Z",
    "usageLimit": 100
  }'
```

#### 5. List User Subscriptions
```bash
# Get all subscriptions
curl http://localhost:8085/sapphire-wellness-partner-service/users/{userId}/subscriptions

# Get only active subscriptions
curl http://localhost:8085/sapphire-wellness-partner-service/users/{userId}/subscriptions?status=ACTIVE
```

**Unsubscribe from Service:**
```bash
curl -X DELETE http://localhost:8085/users/{userId}/subscriptions/{serviceId}
```

### Example Request

**Create Partner:**
```bash
curl -X POST http://localhost:8080/sapphire-wellness-partner-service/partners \
  -H "Content-Type: application/json" \
  -d '{
    "spec": {
      "partnerCode": "GYM-ANYTIME-IND",
      "name": "Anytime Fitness India",
      "partnerType": "GYM",
      "contactEmail": "ops@anytimefitness.in",
      "country": "IN",
      "timezone": "Asia/Kolkata"
    },
    "metadata": {
      "labels": {
        "tier": "gold",
        "region": "south-india"
      },
      "tags": ["fitness", "gym"]
    }
  }'
```

#### 6. Create Service with Vector Embedding

Services now support vector embeddings for semantic search capabilities. The embedding field is optional and accepts a 1024-dimensional vector.

```bash
curl -X POST http://localhost:8085/sapphire-wellness-partner-service/partner-services/partners/{partnerId}/services \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "admin@sapphirewellness.com",
    "spec": {
      "serviceCode": "YOGA-ONLINE-30D",
      "name": "30 Day Online Yoga Program",
      "category": "FITNESS",
      "serviceType": "DIGITAL",
      "description": "Comprehensive online yoga program for beginners"
    },
    "metadata": {
      "labels": {
        "difficulty": "beginner",
        "language": "en"
      },
      "tags": ["yoga", "mindfulness", "wellness"]
    },
    "embedding": [
      0.004886769695241672,
      0.010333407682147857,
      -0.023456789012345678,
      ... (1024 dimensions total)
    ],
    "pricing": [{
      "pricingModel": "SUBSCRIPTION",
      "currency": "USD",
      "amount": 29.99,
      "billingCycle": "MONTHLY"
    }],
    "availability": [{
      "country": "IN",
      "city": "Bangalore",
      "platform": "APP"
    }]
  }'
```

#### 7. Partial Update - Update Only Embedding (PATCH)

You can update just the embedding without providing the full service spec using the PATCH endpoint:

```bash
curl -X PATCH http://localhost:8085/sapphire-wellness-partner-service/partner-services/services/{serviceId} \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "lisa.anderson@sapphirewellness.com",
    "embedding": [
      0.004886769695241672,
      0.010333407682147857,
      -0.02517354305004454,
      ... (1024 dimensions total)
    ]
  }'
```

**PATCH vs PUT:**
- **PATCH**: Partial update - only updates fields provided in the request
- **PUT**: Full update - requires complete service spec

#### 8. Full Update - Update Service with Embedding (PUT)

For a complete service update including embedding:

```bash
curl -X PUT http://localhost:8085/sapphire-wellness-partner-service/partner-services/services/{serviceId} \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "admin@sapphirewellness.com",
    "spec": {
      "serviceCode": "YOGA-ONLINE-30D",
      "name": "30 Day Online Yoga Program - Updated",
      "category": "FITNESS",
      "serviceType": "DIGITAL",
      "description": "Enhanced online yoga program"
    },
    "embedding": [
      0.004886769695241672,
      0.010333407682147857,
      ... (1024 dimensions)
    ],
    "metadata": {
      "labels": {"difficulty": "beginner"}
    }
  }'
```

**Embedding Field Details:**
- **Optional**: Services can be created without embeddings
- **Dimensions**: Must be exactly 1024 dimensions (validated)
- **Type**: Array of floating-point numbers (Double)
- **Use Case**: Enables semantic search and similarity matching
- **Database**: Stored using PostgreSQL pgvector extension with HNSW index
- **Validation**: Automatically validates dimension count and value validity

**Response includes embedding:**
```json
{
  "id": "service-uuid",
  "partnerId": "partner-uuid",
  "status": "DRAFT",
  "spec": {
    "serviceCode": "YOGA-ONLINE-30D",
    "name": "30 Day Online Yoga Program",
    "category": "FITNESS",
    "serviceType": "DIGITAL"
  },
  "embedding": [0.004886769695241672, 0.010333407682147857, ...],
  "createdAt": "2026-02-17T14:30:00Z",
  "updatedAt": "2026-02-17T14:30:00Z"
}
```

---

## 🗄 Database Schema

### Core Tables

1. **partner** - Main partner information with JSONB metadata
2. **partner_address** - Partner addresses (registered, operational)
3. **partner_kyc** - KYC documents and verification status
4. **partner_service** - Services offered by partners
5. **service_pricing** - Pricing models for services
6. **service_availability** - Geographic and platform availability
7. **service_contract** - Contract terms and SLAs
8. **user_entitlement** - User access to services

### Key Features

- **UUID Primary Keys** for distributed system compatibility
- **JSONB Columns** for flexible metadata (labels, annotations, tags, links)
- **GIN Indexes** on JSONB columns for efficient querying
- **Foreign Key Constraints** for referential integrity
- **Timestamps** for audit trails

See [DESIGN.md](DESIGN.md) for complete schema definitions.

---

## 📁 Project Structure

```
b2b-onboarding-api/
├── src/
│   ├── main/
│   │   ├── java/com/sapphire/wellness/
│   │   │   ├── config/              # Configuration classes
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   │   ├── request/         # Request DTOs
│   │   │   │   ├── response/        # Response DTOs
│   │   │   │   └── common/          # Common DTOs
│   │   │   ├── entity/              # JPA entities
│   │   │   ├── repository/          # Spring Data repositories
│   │   │   ├── service/             # Business logic
│   │   │   ├── exception/           # Custom exceptions
│   │   │   ├── enums/               # Enumerations
│   │   │   └── util/                # Utility classes
│   │   └── resources/
│   │       ├── application.yml      # Configuration
│   │       └── db/migration/        # Flyway scripts
│   └── test/                        # Test classes
├── DESIGN.md                        # Design documentation
├── DIAGRAMS.md                      # Visual diagrams
├── IMPLEMENTATION_GUIDE.md          # Implementation guide
├── pom.xml                          # Maven configuration
└── README.md                        # This file
```

---

## 💻 Development

### Running Locally

```bash
# Start PostgreSQL
# Create database and run migrations

# Run application
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Building

```bash
# Clean and build
mvn clean install

# Skip tests
mvn clean install -DskipTests

# Build Docker image (if Dockerfile exists)
docker build -t sapphire-wellness-partner-service:latest .
```

### Code Style

- Follow Java naming conventions
- Use Lombok to reduce boilerplate
- Write meaningful commit messages
- Add JavaDoc for public APIs

---

## 🧪 Testing

### Unit Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=PartnerServiceTest

# Run with coverage
mvn test jacoco:report
```

### Integration Tests

```bash
# Run integration tests
mvn verify

# Use TestContainers for database tests
```

### Manual Testing

Use Postman collection (to be created) or curl commands to test endpoints.

---

## 🚢 Deployment

### Environment Configuration

Create environment-specific configuration files:
- `application-dev.yml` - Development
- `application-staging.yml` - Staging
- `application-prod.yml` - Production

### Docker Deployment

```bash
# Build image
docker build -t sapphire-wellness-partner-service:1.0.0 .

# Run container
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_HOST=postgres \
  sapphire-wellness-partner-service:1.0.0
```

### Cloud Deployment

The application can be deployed to:
- AWS (ECS, EKS, Elastic Beanstalk)
- Azure (App Service, AKS)
- Google Cloud (Cloud Run, GKE)
- Heroku

---

## 📊 Monitoring & Observability

### Logging

- Uses SLF4J with Logback
- Structured logging for production
- Log levels configurable per package

### Metrics

Consider adding:
- Spring Boot Actuator
- Micrometer for metrics
- Prometheus for monitoring
- Grafana for visualization

---

## 🔒 Security Considerations

For production deployment, add:
- Spring Security for authentication/authorization
- JWT tokens for stateless authentication
- HTTPS/TLS encryption
- Rate limiting
- Input sanitization
- SQL injection prevention (already handled by JPA)

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

## 👥 Authors

- **Sapphire Team** - Initial work

---

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- PostgreSQL community for the robust database
- Hypersistence Utils for JSONB support

---

## 📞 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation files

---

## 🗺 Roadmap

### Phase 1 (Current)
- ✅ Core partner management
- ✅ Service management
- ✅ Basic entitlement system

### Phase 2 (Planned)
- [ ] API documentation (Swagger/OpenAPI)
- [ ] Authentication & Authorization
- [ ] Advanced search and filtering
- [ ] Bulk operations

### Phase 3 (Future)
- [ ] Analytics and reporting
- [ ] Notification system
- [ ] Webhook support
- [ ] Multi-tenancy support

---

**Built with ❤️ for the Health & Wellness Industry**