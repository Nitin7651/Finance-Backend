# Finance Dashboard Backend

## 📌 Project Overview
A clean, robust, and strongly structured Spring Boot backend for managing financial records, user profiles, and generating analytical dashboard summaries. The primary goal of this project is to implement a highly maintainable, data-driven architecture that correctly groups logic flows and scales effectively without introducing unneeded complexity.

## 🛠️ Tech Stack
- **Java 21**: Leveraging modern language features (Records, Text Blocks).
- **Spring Boot 3.3**: Core framework for auto-configuration and dependency injection.
- **Spring Data JPA / Hibernate 6**: For database interactions and advanced query building.
- **PostgreSQL**: Robust, relational SQL datastore.
- **Bucket4j**: High-performance token-bucket API rate limiting.
- **Lombok**: Boilerplate reduction for Models and DTOs.
- **SpringDoc OpenAPI (Swagger)**: Automatic generation of interactive API documentation.

---

## 🎯 Assessment Focus & Architectural Decisions
This repository is specifically designed to demonstrate how I think about **backend architecture, structuring application logic, handling data flow correctly, and building reliable systems that are clear, maintainable, and logically organized**.

### ⚠️ Why Authentication/Authorization Was Excluded
Full-blown `Spring Security` (such as JWT tokens or OAuth interceptors) was **deliberately omitted** from this submission. 
- **Reasoning**: This is an assignment. Adding strict HTTP barriers makes the APIs significantly harder for reviewers to quickly test via Postman or Swagger. 
- **Instead**, the application structures the conceptual logic for Roles (e.g., `ADMIN`, `ANALYST`) natively inside the Database and `User` models, demonstrating an understanding of role hierarchies without adding unnecessary testing friction. 
- A smaller but well-designed, logically separated solution is heavily prioritized over a monolithic setup with excessive overhead.

---

## 🏗️ Technical Architecture
Instead of using complex wrappers, this application utilizes a highly cohesive **Layered Architecture** to strictly enforce separation of concerns:
- **`controller`**: Handles HTTP communication and immediately delegates to services. Never contains business logic.
- **`service`**: The single source of truth for all business operations. Fully transactional with elegant `Optional` workflows instead of redundant `if/else` clusters.
- **`repository`**: Spring Data JPA interfaces. Heavy dashboard calculations (like monthly trends or category breakdowns) are pushed down entirely into native JDBC-like Aggregations (e.g., `SUM`, `GROUP BY`) ensuring unmatched speed and eliminating multi-row in-memory bottlenecks.
- **`dto`**: A comprehensive set of exact Data Transfer Objects. No internal entities are ever exposed to the client. Responses utilize highly professional custom wrappers like `PagedResponse<T>` to completely decouple the frontend from Spring Data internals.
- **`exception`**: Centralized `@RestControllerAdvice` error handling providing consistent JSON error formats seamlessly across all APIs.

## 🌟 Premium Engineering Features
Even though this is an assignment, the codebase integrates several production-ready resilience and data-integrity patterns:
1. **API Rate Limiting**: Global Bucket4j interceptors restrict clients to **30 requests per minute**, protecting against potential scrapers.
2. **Transparent Soft Deletes**: Manual programmatic soft-deleting is securely implemented on Records, heavily reinforced globally by Hibernate `@SQLRestriction` to ensure deleted rows are universally excluded from queries, eliminating irreversible data loss.
3. **Structured Pagination**: Safe, offset-based pagination is executed natively on database lists via explicit API params (`page`, `size`) and Spring's `Pageable`.

---

## 🚀 How to Run

Ensure you have **Java 21** and **PostgreSQL** running locally. 

**Database Setup**:
The application connects to `jdbc:postgresql://localhost:5432/finance_DB`. Update `application.properties` if your local postgres credentials differ. The schema will generate automatically via `spring.jpa.hibernate.ddl-auto=update` to keep initialization absolutely frictionless.

**Start the Server**:
Run the following from the root directory of the project:
```bash
mvn clean spring-boot:run
```

**Explore the API endpoints**:
After the server successfully boots, open your browser and navigate to the interactive Swagger UI page to immediately test the endpoints:
`http://localhost:8080/swagger-ui.html`

*For detailed exact JSON requests and expected outputs to test all components, please check the included `api_flow.md` document in the repository!*
