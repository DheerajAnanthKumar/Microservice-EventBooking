# 🎫 Event-Driven Ticket Booking System

This comprehensive readme file provides a step-by-step guide for constructing a ticket booking backend utilizing Spring Boot and Java 21. The project is built upon a microservices architecture, where independent services like inventory, booking, and orders interact through both synchronous REST APIs and asynchronous Kafka messaging. Throughout the course, the instructor demonstrates essential industry practices, including managing relational data with MySQL and Flyway migrations, securing the system via a Spring Cloud Gateway with Keycloak, and ensuring resilience through the Circuit Breaker pattern. The ultimate purpose of the text is to provide a practical framework for understanding how distributed systems function, concluding with the implementation of Swagger/OpenAPI for professional API documentation.

---

## 🎯 Technology & Pattern Blueprint

Before diving into the code, here is an executive overview of the technical stack and system design patterns leveraged to build this highly available, resilient booking engine:

### 🛠️ Core Technology Stack

* **Language Runtime:** Java 21
* **Backend Framework:** Spring Boot 4.0.x / Spring Cloud Ecosystem
* **Data Persistence:** Spring Data JPA, Hibernate ORM, MySQL 8.3
* **Data Migration:** Flyway DB *(Isolated, idempotent schema evolutionary scripts)*
* **Event Streaming Engine:** Apache Kafka & Zookeeper Distributed Event Log Broker
* **Identity & Security Engine:** Keycloak IAM *(Stateless JSON Web Token - JWT verification)*
* **Resiliency Suite:** Resilience4j Framework *(Circuit Breakers, Time Limiters, Retry Logic)*
* **Living Documentation:** Springdoc OpenAPI 3, Unified Swagger UI Aggregator

### 🏗️ Enterprise System Design Patterns Implemented

* **Database-per-Service Pattern:** Direct transactional boundaries isolated per microservice module to ensure decoupling.
* **API Gateway Pattern:** Unified edge reverse-proxy handling request filtering, authentication delegation, and path rewriting.
* **Event-Driven Choreography:** Asynchronous data propagation using a publish-subscribe log to smooth traffic surges.
* **Circuit Breaker Pattern:** Self-healing fault-isolation to prevent cascading thread starvation when downstream internal web nodes time out.
* **Error-Handling Consumer Wrapper (Poison Pill Protection):** Delegating Kafka error handling via robust fallback deserializers to eliminate pipeline stalling.
* **Centralized Swagger Documentation Aggregation:** Multi-service API spec routing exposed securely behind a single interface portal.

---

## 🏗️ System Architecture Workflow

The platform maintains strict domain separation. Inter-service data reading routes through **synchronous REST APIs** behind the edge server, whereas long-running transactional modifications use **asynchronous distributed logging**.

<img width="1300" height="816" alt="App-Flow" src="https://github.com/user-attachments/assets/4180d02e-59e2-444c-b9cc-cb3c116a2dcf" />

### Microservice Sub-Systems Breakdown

* **`apigateway` (Port 8090):** The monolithic barrier. Leverages Spring Cloud Gateway Server MVC to route client actions safely into downstream infrastructure.
* **`inventoryservice` (Port 8080):** Controls the inventory layer. Tracks venue spaces, ticket caps, prices, and concurrent checkout locking.
* **`bookingservice` (Port 8081):** Processes ticket orders. Integrates defensive Resilience4j circuit loops to bounce query load if `inventoryservice` fails.
* **`orderservice` (Port 8082):** Listens to events over the cluster wire. Safely compiles ledger accounts, customer tracking, and fulfillment parameters asynchronously.

---

## 📊 Database Design & Domain Schema

The system enforces a **Database-per-Service** pattern to keep data storage completely decoupled across microservice boundaries. The physical underlying relational schemas are continuously synced and evolved across local environments using individual **Flyway migration baselines**.

<img width="1300" height="816" alt="DB-schema" src="https://github.com/user-attachments/assets/b50888bb-87f0-4d2d-aada-8854ad1cb011" />

The domain data model consists of four core business entities orchestrated to handle transactional seat allocation safely:

### Entity Operational Data Profiles

#### 🏛️ Venue Entity (`inventoryservice` domain)

Represents the hosting facilities where events occur. It serves as the physical container holding absolute constraint dimensions.

* `id` *(BigInt, Primary Key)*: Autonomous entity unique key.
* `name` / `address` *(String)*: Location details.
* `total_capacity` *(BigInt)*: Maximum legal structural limit of the location.

#### 📅 Event Entity (`inventoryservice` domain)

Tracks item availability constraints, performance booking slots, and active pricing variables linked to a hosting space.

* `id` *(BigInt, Primary Key)*: Autonomous event reference identifier.
* `name` *(String)*: Headlining event description.
* `total_capacity` *(BigInt)*: Total tickets allocated specifically for this scheduling instance.
* `left_capacity` *(BigInt)*: Real-time inventory counter monitored closely during customer ordering flows.
* `ticket_price` *(Decimal)*: Precise financial unit value per ticket unit transaction.
* `venue_id` *(BigInt, Foreign Key)*: Direct mapping relation tracking back to the host `VENUE`.

#### 👥 Customer Entity (`bookingservice` / shared authentication reference)

Captures identity profile pointers interacting with the checkout system ecosystem.

* `id` *(BigInt, Primary Key)*: Unique identifier matching Keycloak account credentials.
* `name` / `email` / `address` *(String)*: Core registration data profiles.

#### 💳 Order Entity (`orderservice` / `bookingservice` transaction tracking)

Acts as the final, immutable transactional ledger entry registering successful booking operations processed over Kafka streams.

* `id` *(BigInt, Primary Key)*: Ledger execution tracking identification key.
* `ticket_count` *(Integer)*: Absolute quantity of seats reserved inside the single block transaction.
* `total_price` *(Decimal)*: Calculated gross invoice value derived from ticket unit value multiplier configurations.
* `placed_at` *(Timestamp)*: Audit log registering exact execution instant.
* `customer_id` *(BigInt, Foreign Key)*: Link identifying the purchasing user profile.
* `event_id` *(BigInt, Foreign Key)*: Mapping relation pinning the execution payload to the targeted performance lifecycle instance.
## 🚀 Key Architectural Deep Dives

### 🛡️ Fault Tolerance & The Circuit Breaker Pattern

To stop downstream resource death from cascading vertically up the call chain, the system sets active count-based sliding metrics via Resilience4j.

<img width="792" height="571" alt="Screenshot 2026-05-17 at 7 14 02 PM" src="https://github.com/user-attachments/assets/c150e87f-19aa-41fd-b76f-0f8b24359510" />

If transactional request loops fail or time out during inventory checks, the booking cluster flips into `OPEN` state, serving lightning-fast fallback degradation maps instead of leaving client connections hanging.

---

## 🐳 Infrastructure Ecosystem (`docker-compose.yml`)

The platform relies on a containerized infrastructure stack to manage persistent storage, asynchronous message streaming, and identity management. All backing components are orchestrated via the centralized root `docker-compose.yml` file.

### 🗺️ Port Mapping & Container Matrix

| Container Name | Base Image | Local Port | Internal Service Purpose |
| --- | --- | --- | --- |
| **`mysql`** | `mysql:8.x` | `3306` (or `${APP_DB_PORT}`) | Main transactional relational storage schemas |
| **`keycloak`** | `quay.io/keycloak/...` | `8080` (or `${KEYCLOAK_PORT}`) | Centralized OAuth2 / OpenID Connect Identity Provider |
| **`keycloak-mysql`** | `mysql:8.x` | *Internal Only* | Isolated, dedicated relational schema for Keycloak realms |
| **`kafka-broker`** | `confluentinc/...` | `9092` | Core distributed publish-subscribe event-streaming hub |
| **`zookeeper`** | `confluentinc/...` | `2181` | Cluster coordinator tracking broker states and configuration metadata |
| **`kafka-ui`** | `provectus/kafka-ui` | `8080` (or `${KAFKA_UI_PORT}`) | Web GUI dashboard to track messages, lag, topics, and consumer groups |

---

### 🚀 Spinning Up the Infrastructure

1. Ensure **Docker Desktop** is running in your host machine environment.
2. Navigate to the root folder `EventBooking-Microservices` where the orchestration file is located.
3. Bring up the backings in detached mode by running:
```bash
docker-compose up -d

```


4. To monitor the synchronization process or check container operational lifecycles:
```bash
# Check raw health statuses
docker-compose ps

# Watch continuous streaming container output logs
docker-compose logs -f [container_name]

```

---

## ⚙️ Application Profile Mapping (`.env`)

Map individual service runtime fields via the IntelliJ **EnvFile** plugin using isolated configurations. Example file parameters look like this:

```ini
SPRING_BOOKING_APP_NAME=bookingservice
BOOKING_SERVER_PORT=8081
SPRING_LOCAL_DB_PORT=3307
APP_DB_NAME=ticketing
SPRING_DB_USERNAME=root
SPRING_DB_PASSWORD=password
SPRING_DB_DRIVER=com.mysql.cj.jdbc.Driver
KAFKA_LOCAL_BOOTSTRAP_SERVERS=localhost:9092

```

*Note: Make sure to hit `Cmd + Shift + .` to see hidden environment configurations inside the file dialog interface.*

---

## 📖 Centralized API Portal Documentation

There is no need to manually crawl individual cluster ports to analyze API endpoints. The gateway translates, cross-compiles, and merges Swagger schema properties dynamically into one clear portal dashboard:

* **Unified API Swagger Dashboard UI:** [http://localhost:8090/swagger-ui.html](https://www.google.com/search?q=http://localhost:8090/swagger-ui.html)
* **Raw JSON OpenAPI Source Definition Specifications:** [http://localhost:8090/v3/api-docs](https://www.google.com/search?q=http://localhost:8090/v3/api-docs)
