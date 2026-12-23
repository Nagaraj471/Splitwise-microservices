 
# Splitwise Microservices

A distributed expense-sharing application built using **Java, Spring Boot, Spring Cloud, MySQL, Apache Kafka, and Docker**.

The project follows a microservices architecture to explore real-world backend engineering concepts such as service discovery, API Gateway, inter-service communication, asynchronous messaging, event-driven architecture, and the Transactional Outbox Pattern.

The goal is to build a scalable and maintainable backend system while understanding how distributed services communicate, manage data, and handle failures.

---

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Microservices](#microservices)
- [Technology Stack](#technology-stack)
- [Implemented Features](#implemented-features)
- [Event-Driven Architecture](#event-driven-architecture)
- [Transactional Outbox Pattern](#transactional-outbox-pattern)
- [Project Structure](#project-structure)
- [Service Ports](#service-ports)
- [Getting Started](#getting-started)
- [Environment Configuration](#environment-configuration)
- [Running the Application](#running-the-application)
- [Testing the Application](#testing-the-application)
- [Database Design](#database-design)
- [Future Improvements](#future-improvements)
- [Learning Objectives](#learning-objectives)

---

## Overview

Splitwise Microservices is a backend application inspired by expense-sharing platforms.

Users can create groups, add members, record shared expenses, and manage expense-related information.

Instead of implementing the entire application as one monolithic backend, the system is divided into independently deployable services. Each service owns a specific business responsibility.

The project focuses not only on implementing REST APIs but also on understanding the challenges of distributed systems.

### Key Goals

- Build independent Spring Boot microservices.
- Implement service discovery and centralized API routing.
- Establish synchronous communication between services.
- Implement asynchronous communication using Apache Kafka.
- Understand database-per-service architecture.
- Implement reliable event publishing using the Transactional Outbox Pattern.
- Integrate email notifications.
- Containerize services using Docker and Docker Compose.

---

## Architecture

The application follows a microservices architecture.

### High-Level Architecture

```mermaid
flowchart TD
    Client[Client / Postman]

    Gateway[API Gateway]
    Eureka[Discovery Server]

    Auth[Auth Service]
    Group[Group Service]
    Expense[Expense Service]
    Balance[Balance Service]
    Notification[Notification Service]

    Kafka[(Apache Kafka)]
    MySQL[(MySQL)]

    Client --> Gateway

    Gateway --> Auth
    Gateway --> Group
    Gateway --> Expense
    Gateway --> Balance

    Auth --> MySQL
    Group --> MySQL
    Expense --> MySQL
    Balance --> MySQL

    Expense --> Kafka
    Kafka --> Notification
    Notification --> Auth

    Auth -. Registration .-> Eureka
    Group -. Registration .-> Eureka
    Expense -. Registration .-> Eureka
    Balance -. Registration .-> Eureka
    Notification -. Registration .-> Eureka
    Gateway -. Registration .-> Eureka
```

*Conceptual architecture diagram. Service integrations and deployment details may evolve as development continues.*

### Architectural Principles

- **Single Responsibility:** Each microservice handles a specific business domain.
- **Database per Service:** Services maintain ownership of their respective data.
- **Loose Coupling:** Services communicate through defined APIs and events.
- **Service Discovery:** Services register with Eureka for service lookup.
- **Event-Driven Communication:** Kafka supports asynchronous communication.
- **Fault Tolerance:** The Outbox Pattern helps prevent event loss when Kafka is temporarily unavailable.

---

## Microservices

| Service | Port | Responsibility |
|---|---:|---|
| API Gateway | 8083 | Central entry point for client requests |
| Auth Service | 8082 | User authentication and user-related operations |
| Group Service | 8081 | Group creation and membership management |
| Expense Service | 8084 | Expense creation and expense-related operations |
| Balance Service | 8085 | Expense balance management |
| Notification Service | 8086 | Event consumption and email notifications |
| Eureka Server | 8761 | Service discovery and registration |
| Apache Kafka | 9092 | Asynchronous event messaging |
| MySQL | 3307 (host) | Persistent relational storage |

---

## Technology Stack

### Backend
- Java
- Spring Boot
- Spring MVC
- Spring Data JPA
- Hibernate
- Spring Security
- Spring Cloud OpenFeign

### Microservices Infrastructure
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Apache Kafka
- Spring Kafka

### Database
- MySQL 8

### DevOps and Development Tools
- Docker
- Docker Compose
- Maven
- Git and GitHub
- IntelliJ IDEA
- Postman

### Notification Integration
- JavaMailSender
- Gmail SMTP

---

## Implemented Features

The following features have been implemented or integrated into the current development workflow.

### Authentication Service
- User registration and authentication functionality.
- Password handling and user management.
- JWT-based authentication.
- Internal user email lookup for notification processing.

### Group Service
- Create and manage expense groups.
- Add group members.
- Maintain group membership and roles.
- Validate group membership for expense operations.
- Separate group database.

### Expense Service
- Create expenses associated with groups.
- Manage expense participants.
- Validate group members before expense creation.
- Calculate participant shares.
- Store expense-related activity.
- Persist expense information in its own database.

### Service Discovery and API Gateway
- Eureka Server for service registration and discovery.
- API Gateway as the centralized application entry point.
- Inter-service communication using OpenFeign.

### Notification Service
- Consume expense-created events from Kafka.
- Retrieve participant email addresses from Auth Service.
- Send email notifications using JavaMailSender.
- Integrate with Gmail SMTP.

### Docker
- Containerize application services.
- Run infrastructure and microservices using Docker Compose.
- Use a shared Docker network for service communication.
- Configure Docker container log rotation.

---

## Event-Driven Architecture

Apache Kafka is used for asynchronous communication between the Expense Service and Notification Service.

When a new expense is created, the Expense Service generates an `ExpenseCreatedEvent`.

The event contains information such as:

- Event ID
- Expense ID
- Group ID
- Payer ID
- Total amount
- Creation timestamp
- Participant IDs

The event is published to the Kafka topic:

`expense-created`

### Event Flow

```mermaid
sequenceDiagram
    participant Client
    participant Expense as Expense Service
    participant Outbox as Outbox Publisher
    participant Kafka
    participant Notification as Notification Service
    participant Auth as Auth Service
    participant Email as Email Service

    Client->>Expense: Create expense
    Expense->>Expense: Save expense and outbox event
    Outbox->>Outbox: Read pending events
    Outbox->>Kafka: Publish ExpenseCreatedEvent
    Kafka->>Notification: Deliver event
    Notification->>Auth: Get participant email
    Auth-->>Notification: Return email address
    Notification->>Email: Send notification
```

This approach allows the Expense Service to complete its business operation without waiting for email delivery.

---

## Transactional Outbox Pattern

A major reliability feature implemented in this project is the **Transactional Outbox Pattern**.

### The Problem

Consider a situation where an expense is successfully saved in MySQL, but Kafka is unavailable.

Without a reliable event-publishing mechanism, the application could save the expense but fail to publish its corresponding event.

This could result in a missing notification.

### Our Solution

The Expense Service stores both the expense and its corresponding event in the same database transaction.

The Outbox Publisher periodically retrieves pending events and publishes them to Kafka.

### Outbox Flow

```mermaid
flowchart TD
    A[Create Expense] --> B[Database Transaction]
    B --> C[Save Expense]
    B --> D[Save Outbox Event]
    C --> E[Transaction Commit]
    D --> E
    E --> F[Scheduled Outbox Publisher]
    F --> G{Kafka Available?}
    G -->|Yes| H[Publish Event]
    H --> I[Mark Event as PUBLISHED]
    G -->|No| J[Keep Event PENDING]
    J --> F
```

### Outbox Event Information

The Outbox table maintains information such as:

- Event ID
- Aggregate type
- Aggregate ID
- Event type
- Event payload
- Event status
- Creation timestamp
- Published timestamp

### Benefits

- Prevents loss of events when Kafka is temporarily unavailable.
- Keeps expense persistence and event creation within one database transaction.
- Supports retrying pending events.
- Separates business operations from asynchronous event publishing.

**Note:** The Outbox Pattern provides reliable event publication, but duplicate delivery is still possible. Consumer-side idempotency is part of the planned reliability improvements.

---

## Project Structure

The repository contains independently maintained microservices and shared infrastructure configuration.

```text
Splitwise-microservices/
│
├── api-gateway/
│
├── auth-service/
│
├── group-service/
│
├── expense-service/
│
├── balance-service/
│
├── notification-service/
│
├── discovery-server/
│
├── compose.yaml
│
├── .env.example
│
├── .gitignore
│
└── README.md
```

*Adjust directory names if they differ from the actual repository.*

---

## Service Ports

| Component | Port |
|---|---:|
| Group Service | 8081 |
| Auth Service | 8082 |
| API Gateway | 8083 |
| Expense Service | 8084 |
| Balance Service | 8085 |
| Notification Service | 8086 |
| Eureka Server | 8761 |
| Kafka | 9092 |
| MySQL Host Port | 3307 |

---

## Getting Started

### Prerequisites

Install the following tools:

- Git
- Java (version compatible with each service)
- Maven
- Docker Engine
- Docker Compose
- Postman (optional, for API testing)

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/Splitwise-microservices.git
```

```bash
cd Splitwise-microservices
```

### 2. Configure Environment Variables

Create a `.env` file in the project root.

Use `.env.example` as the template.

Configure the required database, service, and email credentials.

Never commit your actual `.env` file or credentials to GitHub.

### 3. Start the Application

Build and start the services using Docker Compose:

```bash
docker compose up -d --build
```

### 4. Check Running Containers

```bash
docker compose ps
```

### 5. Check Application Logs

```bash
docker compose logs -f
```

To inspect an individual service:

```bash
docker compose logs -f expense-service
```

---

## Environment Configuration

The application uses environment variables to keep sensitive configuration outside source code.

Typical configuration categories include:

| Variable | Purpose |
|---|---|
| Database credentials | MySQL connection |
| JWT configuration | Authentication |
| Kafka bootstrap server | Kafka connectivity |
| Mail username | SMTP sender account |
| Mail app password | SMTP authentication |

Refer to `.env.example` for the exact variables required by the current Compose configuration.

**Security:** Do not publish passwords, JWT secrets, Gmail App Passwords, or other credentials in the repository.

---

## Testing the Application

Postman can be used to test the REST APIs.

Suggested testing workflow:

1. Register a user.
2. Authenticate and obtain a JWT.
3. Create an expense group.
4. Add members to the group.
5. Create an expense with participants.
6. Verify expense persistence in MySQL.
7. Verify the Outbox event is created.
8. Verify that the event is published to Kafka.
9. Verify that Notification Service consumes the event.
10. Verify email delivery.

Kafka topic:

```text
expense-created
```

---

## Database Design

The application follows a database-per-service approach.

Each service owns its own database, helping reduce direct database coupling between services.

| Database | Owner |
|---|---|
| `splitwise_auth` | Auth Service |
| `splitwise_group` | Group Service |
| `splitwise_expense` | Expense Service |
| `splitwise_balance` | Balance Service |

The Expense Service database also contains the Outbox events used for reliable event publication.

---

## Future Improvements

The project is actively being developed. The following improvements are planned.

### Reliability and Distributed Systems
- [ ] Consumer-side idempotency using `eventId`.
- [ ] Processed events table with a unique event ID constraint.
- [ ] Dead Letter Topic (DLT) for permanently failed messages.
- [ ] Retry policies and backoff strategies.
- [ ] Better failure handling for inter-service communication.
- [ ] Improve duplicate notification handling.

### Kafka and Messaging
- [ ] Explore Kafka consumer groups in depth.
- [ ] Understand partitioning and message ordering.
- [ ] Implement robust error handling and dead-letter publishing.
- [ ] Explore event versioning and schema evolution.

### Backend Improvements
- [ ] Add comprehensive unit and integration tests.
- [ ] Improve validation and exception handling.
- [ ] Add API documentation using OpenAPI/Swagger.
- [ ] Improve security for internal service-to-service communication.
- [ ] Add pagination and filtering where required.

### Observability
- [ ] Spring Boot Actuator and health checks.
- [ ] Centralized logging.
- [ ] Distributed tracing.
- [ ] Metrics and monitoring.

### DevOps
- [ ] CI/CD using GitHub Actions.
- [ ] Improve Docker image optimization.
- [ ] Production-oriented deployment configuration.
- [ ] Kubernetes exploration.

---

## Learning Objectives

This project is also a practical learning journey into backend and distributed systems engineering.

Key concepts explored:

- Monolith vs Microservices.
- Domain-driven service boundaries.
- Database-per-service architecture.
- Synchronous vs asynchronous communication.
- API Gateway.
- Service Discovery.
- OpenFeign.
- JWT authentication.
- Apache Kafka.
- Event-driven architecture.
- Transactional Outbox Pattern.
- At-least-once message delivery.
- Consumer idempotency.
- Docker and container networking.
- Distributed system failure handling.

---

## Project Status

**Status:** Actively under development.

The core microservices infrastructure, expense event publishing, Kafka-based notification flow, and email integration have been implemented and tested.

Reliability improvements, observability, testing, and production-oriented deployment are ongoing areas of development.

---

## Author
Nagaraj 

GitHub: [YOUR_GITHUB_PROFILE](https://github.com/Nagaraj471)

---

*Built as a hands-on project to understand Java backend development, microservices architecture, and distributed systems.*
