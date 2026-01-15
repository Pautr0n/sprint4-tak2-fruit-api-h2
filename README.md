# 🍎 FruitApi — Spring Boot REST API with H2 & MySQL

This repository contains a complete REST API for managing fruit inventory and providers, built with **Spring Boot** following **Test-Driven Development (TDD)** methodology.

The project is divided into two levels of increasing complexity:

- ⭐ **Level 1**: Basic CRUD operations with H2 (in-memory database)
- ⭐⭐ **Level 2**: Extended functionality with MySQL and entity relationships
- ⭐⭐⭐ **Level 3**: MongoDB integration with NoSQL document storage for orders


---

## 🚀 Technologies Used

- **Java 21** (LTS)
- **Spring Boot 3.x**
    - Spring Web
    - Spring Data JPA
    - Spring Data MongoDB
    - Spring Boot DevTools
    - Bean Validation
- **H2 Database** (Level 1)
- **MySQL** (Level 2)
- **MongoDB** (Level 3)
- **Maven** (build & dependency management)
- **Lombok** (reduce boilerplate code)
- **JUnit 5** (testing framework)
- **Mockito** (unit testing with mocks)
- **MockMvc** (web layer testing)
- **MapStruct** (DTO mapping)
- **Docker** (containerization)

---

## 📋 Requirements

Before running the project, ensure you have:

- ☕ **Java 21** installed → [Download JDK](https://adoptium.net/)
- 🛠️ **Maven 3.9+** installed → [Download Maven](https://maven.apache.org/download.cgi)
- 🐬 **MySQL 8.0+** (for Level 2) → [Download MySQL](https://dev.mysql.com/downloads/)
- 🍃 **MongoDB 6.0+** (for Level 3) → [Download MongoDB](https://www.mongodb.com/try/download/community)
- 🐳 **Docker** (optional, for containerized deployment) → [Download Docker](https://www.docker.com/products/docker-desktop)

---

## 📂 Project Structure

src/main/java/cat/itacademy/s04/s02/n01/fruit
├── controllers/ # REST controllers (FruitController, ProviderController, OrderController)
├── dto/ # Data Transfer Objects (Request & Response DTOs)
├── exception/ # Custom exceptions & GlobalExceptionHandler
├── mapper/ # MapStruct mappers (Entity ↔ DTO)
├── model/ # JPA entities (Fruit, Provider) & MongoDB documents (Order)
├── repository/ # Spring Data JPA & MongoDB repositories
├── services/ # Business logic layer
├── validation/ # Custom validation annotations & validators
└── FruitApiApplication.java # Main Spring Boot application

src/test/java/cat/itacademy/s04/s02/n01/fruit
├── controllers/ # Controller integration tests (MockMvc)
└── services/ # Service unit tests (Mockito)


---

## ⭐ Level 1 — Basic CRUD with H2

### Features Implemented

- **Entity**: `Fruit` with properties:
    - `id` (Long, auto-generated)
    - `name` (String, validated)
    - `weightInKilos` (int, validated)

- **Endpoints**:
    - `POST /fruits` → Create fruit (HTTP 201 Created)
    - `GET /fruits` → List all fruits (HTTP 200 OK)
    - `GET /fruits/{id}` → Get fruit by ID (HTTP 200 OK / 404 Not Found)
    - `PUT /fruits/{id}` → Update fruit (HTTP 200 OK / 404 Not Found)
    - `DELETE /fruits/{id}` → Delete fruit (HTTP 204 No Content / 404 Not Found)

### Key Features

- ✅ **DTO Pattern**: Separation between entities and API contracts
- ✅ **Bean Validation**: `@NotBlank`, `@NotNull`, `@Positive`, `@Size`
- ✅ **Global Exception Handling**: `GlobalExceptionHandler` with custom `ApiErrorDTO`
- ✅ **H2 Console**: Enabled for development (accessible at `/h2-console`)
- ✅ **Transactional Services**: Optimized with `@Transactional(readOnly = true)` for queries
- ✅ **TDD Approach**: Tests written before implementation

### User Stories Covered

1. ✅ **Register a new fruit** → POST with validation
2. ✅ **List all fruits** → GET with empty array handling
3. ✅ **Get specific fruit** → GET by ID with 404 handling
4. ✅ **Update fruit** → PUT with validation
5. ✅ **Delete fruit** → DELETE with 404 handling

---

## ⭐⭐ Level 2 — Extended Functionality with MySQL

### New Features

- **New Entity**: `Provider` with properties:
    - `id` (Long, auto-generated)
    - `name` (String, unique, validated)
    - `country` (String, validated)
    - `fruits` (List<Fruit>, one-to-many relationship)

- **Updated Entity**: `Fruit` now includes:
    - `provider` (ManyToOne relationship, required)

- **Provider Endpoints**:
    - `POST /providers` → Create provider (HTTP 201 Created)
    - `GET /providers` → List all providers with fruit count (HTTP 200 OK)
    - `PUT /providers/{id}` → Update provider (HTTP 200 OK / 404 Not Found / 409 Conflict)
    - `DELETE /providers/{id}` → Delete provider (HTTP 204 No Content / 404 / 409 Conflict)

- **Enhanced Fruit Endpoints**:
    - `GET /fruits?providerId={id}` → Filter fruits by provider (HTTP 200 OK / 404 Not Found)

### Key Features

- ✅ **JPA Relationships**: `@ManyToOne` and `@OneToMany` with lazy loading
- ✅ **Business Rules**:
    - No duplicate provider names (HTTP 409 Conflict)
    - Cannot delete provider with associated fruits (HTTP 409 Conflict)
    - Cannot create fruit without valid provider (HTTP 404 Not Found)
- ✅ **DTO Mapping**: MapStruct for automatic entity ↔ DTO conversion
- ✅ **Advanced Validation**: Unique constraints, relationship validation
- ✅ **MySQL Integration**: Production-ready database configuration
- ✅ **Docker Support**: Multi-stage Dockerfile + docker-compose.yml
- ✅ **Environment Variables**: Database configuration via ENV vars

### User Stories Covered

1. ✅ **Register provider** → POST with unique name validation
2. ✅ **Add fruit with provider** → POST with provider validation
3. ✅ **Filter fruits by provider** → GET with query parameter
4. ✅ **Update provider** → PUT with duplicate name prevention
5. ✅ **Delete provider** → DELETE with integrity checks (cannot delete if has fruits)

---

## ⭐⭐⭐ Level 3 — MongoDB Integration for Orders

### New Features

- **New Document**: `Order` (MongoDB) with properties:
    - `id` (String, auto-generated ObjectId)
    - `orderNumber` (String, unique, auto-generated)
    - `productName` (String, validated)
    - `quantity` (int, positive, validated)
    - `deliveryDate` (LocalDate, must be at least tomorrow)
    - `orderDate` (LocalDate, auto-generated on creation)

- **Order Endpoints**:
    - `POST /orders` → Create order (HTTP 201 Created)
    - `GET /orders` → List all orders (HTTP 200 OK)
    - `GET /orders/{id}` → Get order by ID (HTTP 200 OK / 404 Not Found)
    - `PUT /orders/{id}` → Update order (HTTP 200 OK / 404 Not Found)
    - `DELETE /orders/{id}` → Delete order (HTTP 204 No Content / 404 Not Found)

### Key Features

- ✅ **MongoDB Integration**: NoSQL document storage with Spring Data MongoDB
- ✅ **Custom Validation Annotations**: `@FutureDate` for delivery date validation
- ✅ **Auto-generated Order Numbers**: Format `ORD-YYYYMMDD-XXXXX`
- ✅ **Business Rules**:
    - Delivery date must be at least tomorrow (custom validator)
    - Quantity must be positive
    - Product name is required and validated
- ✅ **Dual Database Architecture**:
    - MySQL for relational data (Fruits, Providers)
    - MongoDB for document-based data (Orders)
- ✅ **Docker Compose**: Multi-container setup (App + MySQL + MongoDB)
- ✅ **Network Configuration**: Containers communicate via Docker service names

### User Stories Covered

1. ✅ **Create order** → POST with custom date validation
2. ✅ **List all orders** → GET with MongoDB queries
3. ✅ **Get specific order** → GET by ObjectId
4. ✅ **Update order** → PUT with validation
5. ✅ **Delete order** → DELETE with 404 handling

---

## 📦 Build & Run

### Option 1: Production Mode (MySQL)
```
# Package application
mvn clean package

# Run with MySQL profile
java -jar target/fruit-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 🐳 Option 2: Docker Compose (App + MySQL)
Bash
```
docker compose up --build
```

## Services:

Spring Boot App: http://localhost:8080

MySQL: localhost:3306

MongoDB: localhost:27017

## 🛠️ Architecture Highlights
**Layered Architecture (MVC Pattern)**
- Controller: HTTP request handling and response formatting
- Service: Business logic and transaction management
- Repository: Data access layer (Spring Data JPA)
- DTO: Data transfer objects for API contracts
- Mapper: Automatic entity ↔ DTO conversion (MapStruct)

**Design Patterns Used**
- DTO Pattern: Decoupling API from domain model
- Repository Pattern: Data access abstraction
- Dependency Injection: Constructor injection with Lombok @RequiredArgsConstructor
- Exception Handler Pattern: Centralized error handling with @RestControllerAdvice
- Builder Pattern: Lombok @Data for entity builders

**Best Practices**
✅ RESTful Design: Proper HTTP verbs and status codes
✅ Validation: Bean Validation at DTO level
✅ Transaction Management: @Transactional for consistency
✅ Optimized Queries: readOnly = true for read operations
✅ Custom Exceptions: Domain-specific exceptions
✅ Consistent Responses: ApiErrorDTO for all error responses

## 🤝 Contribution
This project is part of a learning journey at IT Academy. Contributions are welcome!

Fork the repository

Create a feature branch (git checkout -b feature/AmazingFeature)

Commit your changes (git commit -m 'Add some AmazingFeature')

Push to the branch (git push origin feature/AmazingFeature)

Open a Pull Request