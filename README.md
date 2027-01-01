# Enterprise Expense Reimbursement and Approval Engine

A backend application built with **Java, Spring Boot, and PostgreSQL** for managing enterprise expense claims, approval workflows, departmental budgets, and reimbursement operations.

The project follows a layered architecture and focuses on backend engineering practices, including transaction management, persistence optimization, security, caching, observability, and performance monitoring.

## 1. Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot | Application framework |
| Spring MVC | REST API development |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Persistence and ORM integration |
| Hibernate ORM | Object-relational mapping |
| PostgreSQL | Relational database |
| Flyway | Database schema migrations |
| HikariCP | Database connection pooling |
| Micrometer | Application metrics and observations |
| Prometheus | Metrics collection |
| Grafana | Metrics visualization and monitoring |
| Logback | Application logging |
| k6 | Load and performance testing |

## 2. Application Architecture

The application follows a synchronous, monolithic, layered architecture.

The primary layers are:

**Controller Layer:** Exposes REST endpoints and handles incoming HTTP requests.

**Service Layer:** Implements business logic, coordinates operations, and manages transaction boundaries.

**Repository Layer:** Handles database interactions through Spring Data JPA and JdbcTemplate.

**Persistence Layer:** Contains JPA entities and their relationships.

**DTO and Mapping Layer:** Separates API request/response representations from persistence entities.

**Configuration Layer:** Contains application infrastructure configurations, including JPA, security, and MVC configuration.

## 3. Core Domain Model

The application revolves around expense claims, their associated items, approval records, employees, and departmental budgets.

The primary domain entities are:

| Entity | Responsibility |
|---|---|
| Employee | Represents employees using the reimbursement system |
| Department | Represents organizational departments |
| DepartmentBudget | Maintains departmental budget information |
| ExpenseClaim | Represents an employee's expense reimbursement claim |
| ExpenseItem | Represents individual expenses belonging to a claim |
| ApprovalRecord | Maintains approval workflow history |
| AuthCredentials | Stores authentication credentials |
| AuditLog | Maintains application audit records |

### Expense Claim Lifecycle

Expense claims follow a defined lifecycle:

`DRAFT → SUBMITTED → APPROVED → PAID`

A claim can also be rejected, resulting in the `REJECTED` status.

The approval workflow supports `APPROVE`, `REJECT`, and `RE_SUBMITTED` actions.

Expense items belong to their parent expense claim and cannot exist independently.

## 4. Implemented Features

### Expense Management

The application supports expense claim management through REST APIs.

Implemented functionality includes claim creation, retrieval, updating, and deletion subject to business rules.

Draft claims can be deleted, while claims in other states are protected by the applicable business rules.

The application distinguishes between individual claim retrieval and collection retrieval through separate DTO representations.

### Approval Workflow

The application maintains approval records associated with expense claims.

Approval actions are represented through dedicated workflow records, preserving the approval history.

The system supports employee, manager, and finance administrator roles.

### Department and Budget Management

Departmental information and budget management are represented through dedicated entities and services.

Budget updates are incorporated into the application's audited operations.

## 5. Database and Persistence Management

PostgreSQL is used as the primary relational database.

Spring Data JPA and Hibernate handle ORM operations, while JdbcTemplate is available for direct SQL-based database interactions.

### Database Migrations

Flyway manages database schema migrations.

The initial schema is maintained through migration scripts under:

`src/main/resources/db/migrations`

Hibernate schema generation is configured with:

`ddl-auto: validate`

This ensures Hibernate validates the existing database schema rather than automatically modifying it.

### Transaction Management

The application uses Spring's declarative transaction management.

A dedicated JPA transaction manager is configured for persistence operations.

Audit logging uses a separate transaction boundary through `REQUIRES_NEW`, allowing audit records to be persisted independently of the surrounding business transaction.

### Query Optimization

Several persistence optimizations have been implemented, including:

JOIN FETCH queries to reduce unnecessary database round trips.

Targeted fetching strategies to avoid unnecessary associated entity loading.

Bulk JPQL operations for selected deletion operations.

Persistence-context detachment where required after bulk operations.

Careful handling of entity relationships and database foreign-key constraints.

### Connection Pooling

HikariCP manages database connections.

Connection pool metrics are exposed through Micrometer for monitoring connection utilization, active connections, idle connections, and pending connection requests.

## 6. Security

Spring Security provides session-based authentication and role-based authorization.

The application supports the following roles:

`EMPLOYEE`

`MANAGER`

`FINANCE_ADMIN`

Authentication is integrated with the application's credential persistence model.

### Session Management

JDBC-based HTTP session persistence is configured through Spring Session.

Spring Session manages its JDBC session schema initialization.

The application uses session-based authentication, with the session identifier maintained through the `JSESSIONID` cookie.

### CSRF Protection

CSRF protection is enabled through Spring Security.

`HttpSessionCsrfTokenRepository` stores CSRF tokens in the HTTP session.

A dedicated token retrieval endpoint is available:

`GET /api/v1/authenticate/token`

Clients must retrieve a CSRF token and submit it through the appropriate request header for state-changing requests.

Following successful authentication, clients must retrieve a fresh CSRF token because Spring Security clears the previous token during authentication.

### Password Encoding

Password encoding is handled through Spring Security's `PasswordEncoder` abstraction.

## 7. API Design

The application exposes RESTful endpoints through Spring MVC.

API versioning uses Spring MVC's URI-based API versioning support.

The current supported API version is `1.0`, represented through the URI version segment.

Example:

`/api/v1/claims/2`

Versioning is configured centrally through `WebMvcConfigurer`.

### DTO-Based Responses

The application uses separate DTO representations for individual resource retrieval and collection retrieval.

This avoids unnecessarily exposing complete entity graphs in collection responses.

### Exception Handling

Centralized exception handling is implemented through `@RestControllerAdvice`.

Error responses follow the Problem Details approach associated with RFC 7807.

## 8. Auditing and Application Monitoring

The application incorporates cross-cutting concerns through Spring AOP and Micrometer.

### Audit Logging

A custom `@Auditable` annotation is used to identify operations requiring audit records.

Audit logging is implemented through an aspect and a dedicated audit service.

### Performance Monitoring

A custom `@TrackExecutionTime` annotation measures execution time for selected operations.

An execution threshold is configurable through application configuration.

Current threshold:

`app.monitoring.execution-threshold-ms: 500`

Micrometer observations are also used for application-level instrumentation.

## 9. Observability and Performance Testing

The application integrates Prometheus and Grafana for monitoring application performance.

Metrics include HTTP request rates, request latency, JVM memory, CPU utilization, and HikariCP connection pool statistics.

Custom observations are used to monitor selected repository operations.

### Load Testing

k6 is used to simulate concurrent application requests and observe performance under different workloads.

Testing has included staged virtual-user workloads reaching 500 VUs.

Performance measurements include average response time, P95 latency, HTTP request failures, connection pool utilization, and database query execution time.

The performance investigation has also focused on identifying the relationship between query execution time and database connection utilization.

These measurements represent observed results under the tested local environment and workload, not a guaranteed production capacity.

## 10. Logging

Logback handles application logging.

The logging configuration includes console output and rolling file logging.

`SizeAndTimeBasedRollingPolicy` is configured for log rotation.

Current rotation configuration:

| Setting | Value |
|---|---|
| Maximum active file size | 50 MB |
| Rotation interval | Daily |
| Archive retention | 30 days |
| Maximum archive size | 2 GB |

This prevents indefinite growth of a single application log file.

## 11. Configuration and Secrets Management

Application configuration is maintained using YAML-based configuration.

Sensitive configuration values are externalized through environment variables rather than hardcoded into application source files.

A `.env` file is used for local development through the `spring-dotenv` dependency by Paul Schwarz.

The application uses environment variables for database connection details:

`DB_URL`

`DB_USERNAME`

`DB_PASSWORD`

The `.env` file must remain excluded from version control.

Profile-based configuration is supported through Spring Boot configuration profiles.

## 12. Development Status

The current implementation covers the primary expense reimbursement domain, persistence layer, security, database migrations, caching, auditing, application monitoring, and performance testing.

Dockerization and further enhancements are intended as subsequent development work.

---

## Project Goals

This project is intended to demonstrate practical backend engineering concepts through a realistic enterprise application.

The primary engineering concerns include maintainable application architecture, transaction boundaries, database performance, secure authentication, persistence optimization, observability, and operational reliability.

**Project:** Enterprise Expense Reimbursement and Approval Engine

**Language:** Java

**Framework:** Spring Boot

**Database:** PostgreSQL