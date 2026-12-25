# Mini BookMyShow – Microservices-Based Movie Ticket Booking Platform

**Document Type:** Software Design Document (SDD) & Technical Project Documentation  
**Project:** Mini BookMyShow  
**Architecture:** Microservices + Event-Driven Architecture  
**Backend:** Java 17, Spring Boot 4.2.0, Spring Cloud  
**Database:** MySQL  
**Messaging:** Apache Kafka  
**Cache:** Redis  
**Security:** Spring Security + Keycloak + JWT  
**Deployment:** Docker + Docker Compose  
**Version:** 1.0

---

# 1. Project Overview

## 1.1 Introduction

Mini BookMyShow is a microservices-based movie ticket booking platform inspired by BookMyShow.

The application allows customers to:
- Register and log in.
- Browse available movies.
- Search movies by name, language and genre.
- View theatres and available shows.
- Select movie seats.
- Temporarily reserve seats.
- Make payments.
- Receive booking confirmation through email.
- View booking history.
- Cancel eligible bookings and request refunds.

The primary objective is to develop a scalable, fault-tolerant and distributed application while implementing real-world backend engineering and system design concepts.

## 1.2 Project Objectives

1. Understand microservices architecture.
2. Implement synchronous and asynchronous communication.
3. Implement distributed caching using Redis.
4. Implement event-driven architecture using Kafka.
5. Implement authentication and authorization using JWT.
6. Handle concurrent seat booking requests.
7. Implement distributed transaction management.
8. Implement centralized logging and distributed tracing.
9. Monitor application health and performance.
10. Containerize and deploy microservices.

# 2. Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 3.5 |
| Microservices | Spring Cloud |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Eureka |
| Security | Spring Security |
| Identity Provider | Keycloak |
| Authentication | JWT (RS256) |
| ORM | Spring Data JPA / Hibernate |
| Relational Database | MySQL 8 |
| Caching | Redis |
| Messaging | Apache Kafka |
| Search Engine | Elasticsearch |
| Email | Spring Mail / SMTP |
| Circuit Breaker | Resilience4j |
| Distributed Tracing | OpenTelemetry |
| Tracing Backend | Zipkin |
| Metrics | Micrometer + Prometheus |
| Dashboards | Grafana |
| Logging | ELK / Grafana Loki |
| Containerization | Docker |
| Container Orchestration | Kubernetes |
| CI/CD | Jenkins |
| API Testing | Postman |
| Unit Testing | JUnit 5 + Mockito |

# 3. High-Level Architecture

The application follows microservices architecture.

Each microservice owns its business logic and database. Services communicate through REST APIs for synchronous operations and Kafka for asynchronous operations.

## 3.1 Architecture Diagram

```text
                   CLIENT
                     |
                     |
                API GATEWAY
                     |
          JWT Authentication
                     |
          SERVICE DISCOVERY
                     |
       +-------------+-------------+
       |             |             |
       v             v             v
   USER SERVICE  MOVIE SERVICE  BOOKING SERVICE
       |             |             |
       v             v             v
     MySQL         MySQL       MySQL + Redis
                                   |
                                   |
                              KAFKA BROKER
                                   |
                     +-------------+-------------+
                     |                           |
                     v                           v
               PAYMENT SERVICE           NOTIFICATION SERVICE
                     |                           |
                     v                           v
                   MySQL                    Email / SMTP


       SEARCH SERVICE
             |
             v
       ELASTICSEARCH


       OBSERVABILITY
             |
       +-----+------------------+
       |          |             |
       v          v             v
   PROMETHEUS   GRAFANA    ELK / LOKI
                  |
              ZIPKIN /
            OPENTELEMETRY
```

# 4. Microservices Design

The application consists of the following services.

## 4.1 API Gateway

**Responsibility:**
- Single entry point for clients.
- Route requests to appropriate microservices.
- Validate JWT tokens.
- Apply rate limiting.
- Handle CORS.
- Apply request filtering.
- Propagate correlation IDs.

Example routes:

| Route | Destination |
|---|---|
| `/api/users/**` | User Service |
| `/api/movies/**` | Movie Service |
| `/api/bookings/**` | Booking Service |
| `/api/payments/**` | Payment Service |

## 4.2 User Service

**Responsibility:**
- User registration.
- User profile management.
- User roles and permissions.
- Authentication integration.
- User information retrieval.

Database: `user_db`

Tables:
- users
- roles
- user_roles

Key APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users/register` | Register user |
| GET | `/api/users/me` | Get logged-in user |
| GET | `/api/users/{id}` | Get user by ID |
| PUT | `/api/users/{id}` | Update profile |
| DELETE | `/api/users/{id}` | Delete user |

Key concepts:
- Spring Security
- Keycloak
- JWT
- RS256
- JWKS
- BCrypt (for locally managed credentials)
- Role-based authorization

Note: In the Keycloak-based implementation, Keycloak manages user credentials and token issuance. User Service manages application-specific user profiles and roles.

## 4.3 Movie Service

**Responsibility:**
- Manage movies.
- Manage theatres.
- Manage screens.
- Manage shows.
- Manage show timings.
- Manage seat layouts.

Database: `movie_db`

Tables:
- movies
- theatres
- screens
- seats
- shows

Key APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/movies` | Add movie |
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie details |
| GET | `/api/shows/{id}` | Get show details |
| GET | `/api/shows/{id}/seats` | Get seat availability |

Key concepts:
- Spring Data JPA
- MySQL
- Redis caching
- Elasticsearch integration
- Pagination
- Database indexing

## 4.4 Booking Service

**Responsibility:**
- Handle ticket booking.
- Manage seat selection.
- Reserve seats temporarily.
- Prevent double booking.
- Manage booking status.
- Process booking confirmation events.

Database: `booking_db`

Tables:
- bookings
- booking_seats
- seat_reservations

Booking statuses:

| Status | Meaning |
|---|---|
| INITIATED | Booking created |
| PENDING_PAYMENT | Awaiting payment |
| CONFIRMED | Payment successful |
| FAILED | Booking failed |
| EXPIRED | Reservation expired |
| CANCELLED | Booking cancelled |
| REFUND_PENDING | Refund requested |

Key APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/bookings` | Create booking |
| GET | `/api/bookings/{id}` | Get booking |
| GET | `/api/bookings/my` | Get user bookings |
| DELETE | `/api/bookings/{id}` | Cancel eligible booking |

Key concepts:
- Redis distributed locking
- TTL
- Concurrency control
- Idempotency
- Database transactions
- Kafka producer and consumer
- Saga pattern

## 4.5 Payment Service

**Responsibility:**
- Initiate payment.
- Process payment response.
- Maintain payment records.
- Handle payment failures.
- Handle refunds.
- Publish payment events.

Database: `payment_db`

Tables:
- payments
- refunds
- payment_transactions

Payment statuses:

| Status | Meaning |
|---|---|
| INITIATED | Payment started |
| SUCCESS | Payment completed |
| FAILED | Payment failed |
| REFUND_PENDING | Refund initiated |
| REFUNDED | Amount refunded |

Key APIs:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/payments` | Initiate payment |
| GET | `/api/payments/{id}` | Get payment details |
| POST | `/api/payments/{id}/refund` | Initiate refund |

Key concepts:
- Kafka
- Idempotency keys
- Transaction management
- Saga orchestration/choreography
- Retry mechanism
- Payment reconciliation

For the learning project, use a mock payment provider or sandbox payment gateway rather than handling real card details.

## 4.6 Notification Service

**Responsibility:**
- Send booking confirmation emails.
- Send payment failure emails.
- Send cancellation emails.
- Send refund notifications.

Database: `notification_db`

Tables:
- notifications
- notification_templates

Key concepts:
- Kafka consumers
- Spring Mail
- Asynchronous processing
- Retry mechanism
- Dead Letter Queue
- Idempotent event processing

## 4.7 Search Service

**Responsibility:**
- Search movies.
- Search by genre.
- Search by language.
- Search by theatre and location.
- Support filtering and sorting.

Technology: Elasticsearch.

Key concepts:
- Full-text search
- Indexing
- Inverted index
- Event-driven index updates

# 5. Database Design

Each microservice maintains its own database.

| Database | Owner |
|---|---|
| user_db | User Service |
| movie_db | Movie Service |
| booking_db | Booking Service |
| payment_db | Payment Service |
| notification_db | Notification Service |

## 5.1 Movie Database Relationships

```text
MOVIE
  |
  | 1:N
  v
SHOW
  |
  | N:1
  v
SCREEN
  |
  | N:1
  v
THEATRE

SCREEN
  |
  | 1:N
  v
SEAT
```

## 5.2 Booking Database Relationships

```text
BOOKING
   |
   | 1:N
   v
BOOKING_SEATS
```

Important fields:

**BOOKING**

- id
- booking_reference
- user_id
- show_id
- total_amount
- status
- created_at
- updated_at

**BOOKING_SEATS**

- id
- booking_id
- seat_id
- seat_number
- price

`user_id`, `show_id` and `seat_id` are references to data owned by other services. They are not cross-service database foreign keys.

## 5.3 Payment Database

**PAYMENTS**

- id
- booking_id
- payment_reference
- idempotency_key
- amount
- payment_status
- payment_method
- created_at

# 6. Redis Implementation

Redis will be used for caching and temporary seat reservations.

## 6.1 Cache-Aside Pattern

Use Redis to cache frequently accessed movie and show information.

Flow:

1. Client requests movie details.
2. Movie Service checks Redis.
3. If data exists, return cached data.
4. If data does not exist, fetch from MySQL.
5. Store the result in Redis with TTL.
6. Return the response.

Example:

```java
@Cacheable(value = "movies", key = "#movieId")
public Movie getMovie(Long movieId) {
    return movieRepository.findById(movieId)
        .orElseThrow();
}
```

## 6.2 Distributed Seat Locking

Problem:

Two users try to book the same seat simultaneously.

Solution:

Use Redis atomic operations.

```text
SET seat:show101:A10 user123 NX EX 600
```

If the key is created successfully, the seat is temporarily reserved.

If another user tries to reserve the same seat, Redis rejects the operation.

Important production requirements:
- Lock ownership verification.
- Atomic lock release using Lua scripts.
- TTL management.
- Database-level final booking constraints.
- Protection against stale reservations.

Redis locks are temporary reservations, not the final source of truth. The booking database must enforce confirmed-seat uniqueness.

# 7. Kafka Implementation

Kafka will handle asynchronous communication.

## 7.1 Kafka Topics

| Topic | Producer | Consumer |
|---|---|---|
| booking-created | Booking Service | Payment Service |
| payment-success | Payment Service | Booking Service |
| payment-failed | Payment Service | Booking Service |
| booking-confirmed | Booking Service | Notification Service |
| booking-cancelled | Booking Service | Notification Service |
| refund-completed | Payment Service | Notification Service |

## 7.2 Booking Flow

```text
Customer
   |
   v
Booking Service
   |
   v
Create Pending Booking
   |
   v
Publish booking-created
   |
   v
Kafka
   |
   v
Payment Service
   |
   v
Process Payment
   |
   +------------------+
   |                  |
   v                  v
Payment Success    Payment Failed
   |                  |
   v                  v
Kafka Event        Kafka Event
   |                  |
   v                  v
Booking Service   Booking Service
   |                  |
   v                  v
CONFIRMED          FAILED
   |
   v
booking-confirmed
   |
   v
Notification Service
   |
   v
Send Confirmation Email
```

## 7.3 Kafka Concepts to Implement

- Producer and consumer.
- Consumer groups.
- Partitions.
- Replication.
- Offset management.
- Acknowledgments.
- Retry topics.
- Dead Letter Queue.
- Idempotent consumers.
- Transactional Outbox Pattern.
- Event ordering.
- At-least-once delivery.

Do not assume Kafka alone guarantees exactly-once business processing. Consumers must be idempotent.

# 8. Security Architecture

We will use Keycloak as the Identity Provider.

## 8.1 Authentication Flow

1. Customer logs in through the authentication system.
2. Keycloak validates credentials.
3. Keycloak generates JWT.
4. Client sends JWT to API Gateway.
5. Gateway validates JWT.
6. Gateway forwards the original JWT to the microservice.
7. Microservice independently validates JWT using public keys from JWKS.
8. Spring Security creates the SecurityContext.
9. The microservice performs authorization.

## 8.2 Security Components

| Component | Responsibility |
|---|---|
| Keycloak | Authentication and token issuance |
| API Gateway | Entry-point authentication |
| Spring Security | Service-level authentication and authorization |
| JWT | Identity and claims |
| JWKS | Public signing keys |
| RS256 | Asymmetric signing |
| BCrypt | Password hashing when credentials are locally managed |
| RBAC | Role-based authorization |
| mTLS | Internal service communication security |

## 8.3 Roles

ADMIN:
- Add movies.
- Manage theatres.
- Manage shows.

CUSTOMER:
- Search movies.
- Book tickets.
- View bookings.
- Cancel eligible bookings.

# 9. Distributed Transactions and Saga Pattern

A booking involves multiple services:

- Booking Service
- Payment Service
- Notification Service

A normal database transaction cannot cover multiple independent service databases.

We will implement the Saga Pattern.

## 9.1 Example

1. Booking Service creates pending booking.
2. Payment Service processes payment.
3. If payment succeeds, Booking Service confirms booking.
4. Notification Service sends email.

If payment fails:
1. Booking remains unconfirmed.
2. Booking Service marks it failed.
3. Seat reservation is released.
4. Customer receives payment failure notification.

If payment succeeds but the booking confirmation process fails, the event must be retried and reconciled.

We will use Kafka and the Transactional Outbox Pattern to improve reliability.

# 10. Resilience and Fault Tolerance

Implement Resilience4j.

| Pattern | Purpose |
|---|---|
| Circuit Breaker | Stop repeated calls to failing services |
| Retry | Retry transient failures |
| Timeout | Prevent indefinite waiting |
| Bulkhead | Isolate resource consumption |
| Rate Limiting | Restrict excessive requests |
| Fallback | Provide alternative responses |
| Health Checks | Check service availability |

Example:

If Payment Service becomes unavailable, Booking Service should not continuously retry requests without limits.

# 11. Logging and Observability

## 11.1 Centralized Logging

Use ELK Stack or Grafana Loki.

Each service should generate structured logs.

Example:

```json
{
  "timestamp": "2026-12-12T10:30:00Z",
  "level": "INFO",
  "service": "booking-service",
  "correlationId": "corr-123",
  "bookingId": "booking-101",
  "message": "Booking created successfully"
}
```

Important logging practices:
- Correlation ID.
- Request ID.
- Booking ID.
- Service name.
- Log levels.
- Exception details.
- Avoid logging passwords, JWTs or sensitive payment information.

## 11.2 Metrics

Use Micrometer, Prometheus and Grafana.

Monitor:
- Request count.
- Response time.
- Error rate.
- JVM memory.
- CPU utilization.
- Database connection pool.
- Kafka consumer lag.
- Redis latency.
- Circuit breaker status.

## 11.3 Distributed Tracing

Use OpenTelemetry with Zipkin.

Example request trace:

```text
API Gateway
     |
     v
Booking Service
     |
     v
Payment Service
     |
     v
Kafka
     |
     v
Notification Service
```

A trace ID should help identify the complete request flow across services. Kafka consumers should propagate trace context through message headers.

# 12. Email Integration

Use Spring Boot Mail Starter and SMTP.

Email scenarios:
- Registration welcome email.
- Booking confirmation.
- Payment failure.
- Booking cancellation.
- Refund confirmation.

Notification Service consumes Kafka events and sends emails asynchronously.

Email delivery failures should be retried without repeating the business transaction.

# 13. Search Integration

Use Elasticsearch for movie discovery.

Example search:

```text
GET /api/search/movies?q=Avengers
```

Filters:
- Genre.
- Language.
- Release year.
- Theatre location.
- Movie rating.

Movie Service publishes movie updates and Search Service updates its Elasticsearch index.

Elasticsearch is a search projection, not the source of truth for movie data.

# 14. API Design

All public APIs should be accessed through API Gateway.

Example:

```text
http://localhost:8080/api/users
http://localhost:8080/api/movies
http://localhost:8080/api/shows
http://localhost:8080/api/bookings
http://localhost:8080/api/payments
```

Use:
- REST conventions.
- Correct HTTP status codes.
- Request validation.
- Global exception handling.
- Pagination.
- Consistent response DTOs.
- API versioning.

# 15. Non-Functional Requirements

## Scalability
- Horizontal scaling.
- Stateless services.
- Redis caching.
- Kafka partitioning.
- Load balancing.

## Availability
- Health checks.
- Retry mechanisms.
- Circuit breakers.
- Kafka replication.
- Database backups.

## Performance
- Database indexing.
- Connection pooling.
- Cache-aside.
- Pagination.
- Asynchronous processing.

## Security
- JWT validation.
- Role-based authorization.
- Private service networking.
- Secrets management.
- Input validation.
- Secure service-to-service communication.

## Reliability
- Idempotency.
- Event retries.
- DLQ.
- Transactional outbox.
- Payment reconciliation.

# 16. Project Folder Structure

```text
mini-bookmyshow/
│
├── api-gateway/
│
├── service-discovery/
│
├── user-service/
│
├── movie-service/
│
├── booking-service/
│
├── payment-service/
│
├── notification-service/
│
├── search-service/
│
├── infrastructure/
│   ├── docker/
│   ├── kafka/
│   ├── redis/
│   ├── mysql/
│   ├── keycloak/
│   ├── prometheus/
│   ├── grafana/
│   └── elk/
│
├── docker-compose.yml
│
├── docs/
│   ├── architecture.md
│   ├── database-design.md
│   ├── api-documentation.md
│   ├── security.md
│   ├── kafka-events.md
│   └── deployment.md
│
└── README.md
```

# 17. Implementation Roadmap

We will build the project incrementally.

| Phase | Implementation | Expected Outcome |
|---|---|---|
| 1 | Project setup and Eureka | Running microservices |
| 2 | User and Movie Services | Basic CRUD APIs |
| 3 | API Gateway | Centralized routing |
| 4 | Keycloak and JWT | Secure microservices |
| 5 | Booking Service | Basic booking workflow |
| 6 | Redis | Caching and seat locking |
| 7 | Kafka | Event-driven communication |
| 8 | Payment Service | Payment workflow |
| 9 | Saga and Outbox | Reliable distributed transactions |
| 10 | Notification Service | Email integration |
| 11 | Elasticsearch | Movie search |
| 12 | Resilience4j | Fault tolerance |
| 13 | Observability | Logs, metrics and traces |
| 14 | Docker | Containerization |
| 15 | Jenkins and Kubernetes | Deployment and scaling |

# 18. Important System Design Problems to Solve

During implementation, we should deliberately solve these problems:

1. How do we prevent two users from booking the same seat?
2. What happens if payment succeeds but Booking Service crashes?
3. How do we prevent duplicate payment processing?
4. What happens if Kafka delivers the same event twice?
5. How do we handle a Notification Service outage?
6. How do we handle Redis failure?
7. How do we handle database connection pool exhaustion?
8. How do we scale Booking Service during peak traffic?
9. How do we handle JWT expiration?
10. How do we propagate correlation IDs across microservices?
11. How do we handle Kafka consumer lag?
12. How do we ensure a movie search index stays synchronized with MySQL?

# 19. Expected Learning Outcomes

After completing this project, you should be able to explain and implement:

**Java and Spring Boot**
- Spring Boot application development.
- Spring Security.
- Spring Data JPA.
- REST API design.
- Exception handling.
- Dependency injection.

**Microservices**
- API Gateway.
- Service Discovery.
- Database per Service.
- Synchronous and asynchronous communication.
- Distributed transactions.
- Saga Pattern.

**Distributed Systems**
- Redis distributed locking.
- Cache invalidation.
- Kafka messaging.
- Idempotency.
- Eventual consistency.
- Retry and DLQ.
- Circuit Breaker.

**Production Engineering**
- Centralized logging.
- Distributed tracing.
- Metrics and monitoring.
- Docker.
- CI/CD.
- Kubernetes.

# 20. Definition of Done

The project will be considered complete when:

- [ ] All microservices run independently.
- [ ] API Gateway routes requests correctly.
- [ ] JWT authentication works across services.
- [ ] Unauthorized direct service requests are rejected.
- [ ] Movie information is cached in Redis.
- [ ] Concurrent seat booking is handled safely.
- [ ] Kafka events are published and consumed.
- [ ] Duplicate event processing is handled.
- [ ] Payment and booking workflows are reliable.
- [ ] Email notifications work.
- [ ] Elasticsearch search works.
- [ ] Circuit breakers and retries work.
- [ ] Centralized logging is configured.
- [ ] Distributed tracing works.
- [ ] Prometheus and Grafana dashboards work.
- [ ] Services run using Docker Compose.
- [ ] Integration and unit tests pass.

---

# Final Project Goal

Build a production-inspired movie ticket booking platform using Java and Spring Boot microservices.

The main focus is not simply integrating technologies like Redis, Kafka and Spring Security. The focus is understanding **why we need them, which real-world problems they solve, and how to implement them correctly in a distributed system.**

This project should serve as both a practical backend engineering portfolio project and a comprehensive preparation project for SDE-2 Java backend interviews.# mini-bookmyshow
# mini-bookmyshow
keycloak creds:
- admin/admin123
- bms-user/user123@
- bms-admin/admin123@
