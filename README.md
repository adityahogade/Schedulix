
<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:141E30,50:243B55,100:00C6FF&height=230&section=header&text=SCHEDULIX&fontSize=65&fontColor=ffffff&fontAlignY=38&desc=Distributed%20Job%20Scheduler%20%7C%20Reliable%20Background%20Execution&descAlignY=58&descSize=15&animation=fadeIn" width="100%" />

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=18&duration=3000&pause=1000&color=00C6FF&center=true&vCenter=true&width=850&lines=Schedule+Jobs+Now%2C+Later%2C+or+On+Recurring+Schedules;Concurrent+Workers+with+PostgreSQL+Coordination;Retries+with+Exponential+Backoff;Crash+Recovery+%7C+Dead+Letter+Handling;Metrics+with+Micrometer+and+Prometheus" alt="Schedulix animated typing banner" />

<br/>

<img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" />
<img src="https://img.shields.io/badge/Spring%20Boot-3-6DB33F?style=for-the-badge&logo=springboot" />
<img src="https://img.shields.io/badge/PostgreSQL-Database-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" />
<img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white" />
<img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven" />
<img src="https://img.shields.io/badge/GitHub%20Actions-CI-2088FF?style=for-the-badge&logo=githubactions&logoColor=white" />

<br/><br/>

**A distributed job scheduling system built with Java, Spring Boot, and PostgreSQL.**

[Features](#-key-features) •
[Architecture](#-system-architecture) •
[Tech Stack](#-technology-stack) •
[API](#-rest-api) •
[Installation](#-getting-started) •
[Testing](#-testing)

</div>

---

## 🚀 Overview

**Schedulix** is a distributed job scheduler designed to execute background tasks immediately, at a specified time, or on a recurring schedule.

It allows clients to submit jobs through REST APIs, while a pool of worker threads automatically claims and executes them.

PostgreSQL acts as both the persistent job store and the coordination mechanism for multiple workers.

The project focuses on solving practical backend engineering challenges:

- Concurrent job execution
- Safe job claiming
- Retry mechanisms
- Crash recovery
- Recurring scheduling
- Duplicate execution prevention
- Monitoring and observability

## ✨ Key Features

<table>
<tr>
<td width="50%">

### ⚡ Job Scheduling
- Immediate job submission
- Delayed job execution
- Cron-based recurring jobs
- Job status tracking

</td>
<td width="50%">

### 🔄 Worker Management
- Concurrent worker pool
- Configurable thread pool
- Safe job claiming
- Multiple worker coordination

</td>
</tr>
<tr>
<td width="50%">

### 🛡️ Reliability
- Automatic retry mechanism
- Exponential backoff
- Crash recovery through leases
- Dead-letter handling
- Idempotency enforcement

</td>
<td width="50%">

### 📊 Monitoring
- Micrometer metrics
- Prometheus integration
- Queue-depth monitoring
- Execution status counters

</td>
</tr>
</table>

## 🏗️ System Architecture

Schedulix uses PostgreSQL as the source of truth for job storage and worker coordination.

```text
                    CLIENT
                      |
                      | POST /jobs
                      |
                      v
                +------------+
                |  REST API  |
                +------------+
                      |
                      v
             +------------------+
             |   PostgreSQL     |
             |    Jobs Table    |
             +------------------+
                      |
                      |
          SELECT FOR UPDATE SKIP LOCKED
                      |
             +--------+--------+
             |                 |
             v                 v
       +-----------+     +-----------+
       |  Worker 1 |     |  Worker N |
       +-----------+     +-----------+
             |                 |
             v                 v
       Execute Job        Execute Job
             |                 |
             +--------+--------+
                      |
                      v
               Update Job Status
                      |
           +----------+----------+
           |          |          |
           v          v          v
        SUCCESS     RETRY    DEAD LETTER
```

### Why PostgreSQL?

Instead of introducing a separate message broker, Schedulix uses PostgreSQL's row-locking mechanism.

The query:

```sql
SELECT ... FOR UPDATE SKIP LOCKED
```

allows multiple workers to claim available jobs safely without being assigned the same locked database row.

This keeps job persistence and worker coordination within one database system.

## 🔄 Job Lifecycle

Each job follows a defined lifecycle.

```text
             +-------------+
             |   PENDING   |
             +-------------+
                    |
                    v
             +-------------+
             | IN_PROGRESS |
             +-------------+
               /         \
              /           \
          SUCCESS        FAILURE
             |               |
             v               v
       +-----------+   Attempts Remaining?
       | SUCCEEDED |       /       \
       +-----------+     YES        NO
                          |          |
                          v          v
                      PENDING   DEAD_LETTER
                    (Backoff Delay)

PENDING -----------------> CANCELLED
```

Recurring jobs calculate their next execution time using their cron expression and return to `PENDING` for the next scheduled execution.

## 🛠️ Technology Stack

| Category | Technology |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 3 |
| Web Framework | Spring Web |
| Persistence | Spring Data JPA |
| Validation | Spring Validation |
| Database | PostgreSQL |
| Database Migration | Flyway |
| Monitoring | Micrometer |
| Metrics Visualization | Prometheus |
| Cron Scheduling | cron-utils |
| Build Tool | Maven |
| Containerization | Docker |
| Container Orchestration | Docker Compose |
| CI/CD | GitHub Actions |
| Unit Testing | JUnit 5, Mockito, AssertJ |
| Integration Testing | Testcontainers (planned) |

## 🔌 REST API

Schedulix provides REST endpoints to manage background jobs.

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/jobs` | Submit a new job |
| GET | `/jobs/{id}` | Retrieve job status |
| DELETE | `/jobs/{id}` | Cancel a pending job |

### 1. Submit a One-Time Job

```bash
curl -X POST http://localhost:8080/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "type": "log-message",
    "payload": "hello from Schedulix",
    "runAt": "2026-08-25T09:00:00Z"
  }'
```

### 2. Submit a Recurring Job

```bash
curl -X POST http://localhost:8080/jobs \
  -H "Content-Type: application/json" \
  -d '{
    "type": "log-message",
    "payload": "daily heartbeat",
    "cronExpression": "0 0 0 * * *"
  }'
```

### 3. Get Job Status

```bash
curl http://localhost:8080/jobs/{id}
```

### 4. Cancel a Pending Job

```bash
curl -X DELETE http://localhost:8080/jobs/{id}
```

## ⚙️ Worker Configuration

Worker settings are configured under `Schedulix.worker` in `application.yml`.

| Configuration | Default | Description |
|---|---:|---|
| `pool-size` | 4 | Number of worker threads |
| `poll-interval-ms` | 1000 | Scheduler polling interval |
| `lease-duration-seconds` | 30 | Worker lease duration |
| `batch-size` | 10 | Jobs claimed per polling cycle |

## 📊 Monitoring & Observability

Schedulix integrates Micrometer and Prometheus for monitoring job execution.

Prometheus metrics endpoint:

```text
http://localhost:8080/actuator/prometheus
```

The system exposes:

- Queue depth for each job status
- Executed job counters
- Successful execution counters
- Failed job counters
- Retried job counters
- Dead-lettered job counters

## 🐳 Getting Started

### Prerequisites

- Java 21
- Maven
- Docker Desktop
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/adityahogade/Schedulix.git
```

### 2. Navigate to the Project

```bash
cd Schedulix
```

### 3. Start Using Docker Compose

```bash
docker compose up --build
```

Docker Compose starts PostgreSQL, waits for its health check, and then starts the Schedulix application.

Flyway automatically applies the database migration during application startup.

### 4. Access the Application

```text
http://localhost:8080
```

## 🧪 Testing

Run the test suite using Maven:

```bash
mvn test
```

The documented unit tests cover:

- Job creation and cancellation
- Idempotency rules
- Concurrent job claiming
- Retry handling
- Dead-letter behavior

Testcontainers-based integration testing against a real PostgreSQL instance is planned.

## 📁 Project Structure

```text
Schedulix/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── src/
│   ├── main/
│   │   ├── java/com/Schedulix/
│   │   │
│   │   ├── job/
│   │   │   ├── Job.java
│   │   │   ├── JobStatus.java
│   │   │   └── JobService.java
│   │   │
│   │   ├── repository/
│   │   │   └── JobRepository.java
│   │   │
│   │   ├── api/
│   │   │   ├── JobController.java
│   │   │   ├── ApiExceptionHandler.java
│   │   │   └── dto/
│   │   │
│   │   ├── worker/
│   │   │   ├── JobHandler.java
│   │   │   ├── JobHandlerRegistry.java
│   │   │   ├── LoggingJobHandler.java
│   │   │   ├── CronScheduler.java
│   │   │   └── ConcurrentJobExecutor.java
│   │   │
│   │   └── config/
│   │       ├── WorkerPoolConfig.java
│   │       └── QueueMetrics.java
│   │
│   └── resources/
│       ├── application.yml
│       └── db/migration/
│           └── V1__create_jobs_table.sql
│
├── test/
│   └── java/com/Schedulix/
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 🧠 Important Engineering Decisions

### 1. PostgreSQL Instead of a Message Broker

PostgreSQL provides persistent storage and worker coordination through `SKIP LOCKED`, avoiding the need for an additional message broker for this project's target use case.

### 2. Separate Job Claiming and Execution

Job claiming happens inside a short transaction. Actual job execution happens afterward, preventing long-running tasks from holding database locks.

### 3. Retry Through Rescheduling

Failed jobs return to `PENDING` with a future execution time. This allows retries to reuse the normal job-claiming and execution workflow.

## 📌 Project Status

- [x] Domain model and database migration
- [x] REST API for job submission, status, and cancellation
- [x] Multi-worker execution using PostgreSQL `SKIP LOCKED`
- [x] Cron-based recurring jobs
- [x] Retry with exponential backoff
- [x] Idempotency enforcement
- [x] Dead-letter handling
- [x] Micrometer and Prometheus metrics
- [x] Dockerfile and Docker Compose
- [x] GitHub Actions CI
- [ ] Testcontainers integration tests against real PostgreSQL
- [ ] Live job monitoring dashboard

## 🔮 Future Enhancements

- Integration tests with Testcontainers and PostgreSQL
- Live dashboard for monitoring job execution

## ⚠️ Current Scope

Schedulix focuses on scheduled background job execution rather than general-purpose message brokering.

Its documented target is one PostgreSQL instance with multiple worker processes. Multi-tenancy, public-facing authentication hardening, and multi-data-center scaling are outside the current scope.

---

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:141E30,50:243B55,100:00C6FF&height=120&section=footer" width="100%" />

### SCHEDULIX

**Reliable Background Job Execution. Coordinated Workers. Resilient Scheduling.**

Built with ❤️ using Java and Spring Boot.

[GitHub Repository](https://github.com/adityahogade/Schedulix)

</div>
