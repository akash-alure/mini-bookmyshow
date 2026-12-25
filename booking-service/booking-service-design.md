# Mini BookMyShow – Booking Service Design

**Document status:** Initial design  
**Service:** `booking-service`  
**Port:** `8084`  
**Database:** `booking_db`  
**Technology:** Java 17, Spring Boot 4.2.0, Spring Data JPA, MySQL 8, Spring Security OAuth2 Resource Server, Eureka, Spring Cloud LoadBalancer, RestClient

---

## 1. Purpose and responsibilities

The Booking Service owns the booking lifecycle for the Mini BookMyShow application.

Its responsibilities are expected to include:

- Accepting booking requests from authenticated customers.
- Validating show and seat information with Theatre Service.
- Recording booking and selected-seat details in its own database.
- Managing booking states such as pending, confirmed, failed, expired, and cancelled.
- Preventing the same seat for the same show from being confirmed in more than one booking.
- Coordinating with a payment workflow when that phase is implemented.

The service owns its data and does not directly access another service's database.

## 2. Position in the microservices architecture

```text
                         +------------------+
                         |   API Gateway    |
                         |     :8080        |
                         +--------+---------+
                                  |
                                  v
                         +------------------+
                         |  Booking Service |
                         |     :8084        |
                         +--------+---------+
                                  |
                    +-------------+-------------+
                    |                           |
                    v                           v
          +-------------------+       +-------------------+
          | Theatre Service   |       |   booking_db      |
          |       :8083       |       |      MySQL        |
          +-------------------+       +-------------------+
                    |
                    v
          +-------------------+
          |   theatre_db      |
          |      MySQL        |
          +-------------------+

          Movie information is managed by Movie Service.
          Booking Service should use service APIs rather than
          querying Movie Service or Theatre Service databases.
```

### Service discovery

Booking Service is registered with Eureka. For calls to Theatre Service, use its Eureka service name with Spring Cloud LoadBalancer rather than hardcoding a host and port.

Example logical base URL:

```text
http://THEATRE-SERVICE
```

The actual Theatre Service endpoint paths and response contracts must match the implemented Theatre Controller APIs.

## 3. Technology and configuration

| Item | Configuration |
|---|---|
| Maven module | `booking-service` |
| Base package | `com.bookmyshow.booking` |
| Application name | `booking-service` |
| HTTP port | `8084` |
| Database | `booking_db` |
| Database engine | MySQL 8 |
| Persistence | Spring Data JPA |
| Service discovery | Eureka Client |
| Client-side load balancing | Spring Cloud LoadBalancer |
| HTTP client | Spring `RestClient` |
| Authentication | Keycloak JWT Resource Server |
| Validation | Jakarta Bean Validation |
| Health | Spring Boot Actuator |

### Dependencies

The module is configured with the following dependencies:

- `spring-boot-starter-webmvc`
- `spring-boot-starter-data-jpa`
- `mysql-connector-j`
- `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-loadbalancer`
- `spring-boot-starter-validation`
- `lombok`
- `spring-boot-starter-security`
- `spring-boot-starter-oauth2-resource-server`
- `spring-boot-starter-actuator`
- `spring-boot-starter-test` (test scope)

## 4. Configuration

The service uses `application.yml` with the following configuration shape. Replace the database password with the local development value; do not commit real credentials.

```yaml
server:
  port: 8084

spring:
  application:
    name: booking-service

  datasource:
    url: jdbc:mysql://localhost:3306/booking_db
    username: root
    password: YOUR_MYSQL_PASSWORD
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8180/realms/bookmyshow

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

Main application class:

```java
package com.bookmyshow.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}
```

## 5. Package structure

The intended package structure is:

```text
booking-service/
└── src/
    └── main/
        ├── java/
        │   └── com/bookmyshow/booking/
        │       ├── BookingServiceApplication.java
        │       ├── client/
        │       ├── config/
        │       ├── controller/
        │       ├── dto/
        │       ├── entity/
        │       ├── exception/
        │       ├── repository/
        │       └── service/
        └── resources/
            └── application.yml
```

## 6. Initial domain model

The initial design introduces two entities:

1. `Booking` – one booking request for a particular show by a customer.
2. `BookingSeat` – an individual seat selected as part of that booking.

### 6.1 Booking

The `Booking` entity is intended to contain:

| Field | Suggested type | Purpose |
|---|---|---|
| `id` | `Long` | Internal database primary key |
| `bookingReference` | `String` | Customer-facing unique booking reference |
| `userId` | `String` | Authenticated user's identity from the JWT subject |
| `showId` | `Long` | Show identifier owned by Theatre Service |
| `totalAmount` | `BigDecimal` | Total booking amount |
| `status` | `Booking.Status` | Current booking lifecycle state |
| `bookingSeats` | `List<BookingSeat>` | Seats selected in this booking |
| `createdAt` | `LocalDateTime` | Creation timestamp |
| `expiresAt` | `LocalDateTime` | Pending booking expiry time |
| `updatedAt` | `LocalDateTime` | Last update timestamp |

Proposed status enum:

```java
public enum Status {
    PENDING,
    CONFIRMED,
    FAILED,
    EXPIRED,
    CANCELLED
}
```

The initial entity design uses:

- A generated database ID.
- A unique constraint on `bookingReference`.
- Indexes on `userId` and `showId`.
- `@Enumerated(EnumType.STRING)` for the status.
- A one-to-many association from `Booking` to `BookingSeat`.
- `CascadeType.ALL` and `orphanRemoval = true` for the owned booking-seat collection.
- JPA lifecycle callbacks for creation and update timestamps.

A customer-facing booking reference could look like:

```text
BMS-20261215-A8F92
```

This is an illustrative format, not yet a committed reference-generation algorithm.

### 6.2 BookingSeat

The planned `BookingSeat` entity represents one selected seat within a booking.

| Field | Suggested type | Purpose |
|---|---|---|
| `id` | `Long` | Internal database primary key |
| `booking` | `Booking` | Owning booking; expected foreign key to `bookings` |
| `seatId` | `Long` | Seat identifier owned by Theatre Service |
| `price` | `BigDecimal` | Price recorded for this seat at booking time |
| `status` | To be decided | Seat reservation state, if needed separately from booking state |

The exact `BookingSeat` implementation, status model, and database constraints remain to be finalized.

## 7. Database ownership and service boundaries

Booking Service uses `booking_db` and owns its booking tables.

It stores `showId` and `seatId` as scalar identifiers. It does not create JPA relationships to Theatre Service's `Show`, `Screen`, or `Seat` entities because those entities belong to another service and database.

The only planned JPA relationship in the initial model is:

```text
Booking 1 -------- * BookingSeat
```

Theatre Service remains the source of truth for show and seat catalogue information. Booking Service must obtain required information through service APIs.

## 8. Booking lifecycle – intended workflow

The detailed API and payment implementation are future steps. The high-level target workflow is:

```text
Customer
   |
   | Selects show and seats
   v
API Gateway
   |
   v
Booking Service
   |
   | Validate show and seats with Theatre Service
   v
Theatre Service
   |
   | Return show/seat details and availability information
   v
Booking Service
   |
   | Create PENDING booking and booking-seat records
   v
Payment workflow (future phase)
   |
   +---- Payment succeeds ----> CONFIRMED
   |
   +---- Payment fails -------> FAILED
   |
   +---- Payment times out ---> EXPIRED
```

This is a conceptual workflow. The exact order of seat reservation, payment initiation, confirmation, release, and expiry must be designed before implementing the booking transaction.

## 9. Critical design requirements still to implement

### 9.1 Prevent double booking

Two customers may attempt to reserve the same seat for the same show concurrently. A simple availability check followed by an insert is not sufficient to prevent this race condition.

The implementation must define an atomic reservation strategy. Possible approaches include:

- A dedicated show-seat inventory table owned by Booking Service, with a database uniqueness constraint on `(show_id, seat_id)` for active reservations, or
- A carefully designed locking/transaction strategy that guarantees only one active reservation can claim a show-seat pair.

The final approach must account for pending reservations, expiry, payment failure, and seat release. A plain unique constraint on `booking_seats(show_id, seat_id)` would also block future bookings unless reservation history and active ownership are modeled appropriately.

### 9.2 Pending booking expiry

Pending bookings need an expiry policy. A scheduled process or other reliable mechanism must expire stale pending bookings and release their seat reservations.

The expiry duration has not yet been finalized.

### 9.3 Payment consistency

Payment and booking state changes span service boundaries. They cannot be made atomic with a single local database transaction. The payment workflow should use idempotent processing and explicit state transitions; a saga-style workflow may be appropriate.

### 9.4 Idempotency

Booking creation and payment callbacks should be designed to tolerate retries without creating duplicate bookings or confirming a booking more than once.

### 9.5 Price snapshot

The booking should preserve the price accepted at booking time. It should not depend on a future change to the seat's current price.

### 9.6 Security and ownership

The customer identity should come from the validated JWT, not from a freely supplied `userId` in the request body. Customers should only be able to read or cancel their own bookings, subject to the authorization policy.

## 10. Implementation roadmap

| Step | Work item | Status |
|---|---|---|
| 1 | Create `booking-service` Maven module | Completed |
| 2 | Add dependencies and create `booking_db` | Completed |
| 3 | Configure port, datasource, JWT, and Eureka | Completed |
| 4 | Create and register `BookingServiceApplication` | Completed |
| 5 | Create entity package and initial entity files | Started |
| 6 | Implement `Booking` entity | In progress in the working session |
| 7 | Implement `BookingSeat` entity | Pending |
| 8 | Add repositories | Pending |
| 9 | Define booking request/response DTOs | Pending |
| 10 | Integrate with Theatre Service | Pending |
| 11 | Design and implement atomic seat reservation | Pending |
| 12 | Implement booking APIs and lifecycle transitions | Pending |
| 13 | Add payment integration and idempotency | Pending |
| 14 | Add expiry and seat-release handling | Pending |
| 15 | Add tests for concurrency and failure scenarios | Pending |

---

## 11. Current implementation boundary

At this stage, the Booking Service module, database, base configuration, Eureka registration, and initial entity design have been established.

The `Booking` entity has been provided as the next implementation step. `BookingSeat`, repositories, APIs, reservation concurrency controls, payment integration, and expiry handling are not yet confirmed as implemented.

This document records the design and progress reached so far; it does not imply that the pending features are already available.
