# HR Onboarding System

A microservice-based employee onboarding portal built by a team of developers in a two-week Agile sprint at BeaconFire (May 2026).

New hires register through an emailed link, fill out the onboarding application and upload their documents. Employees then manage their personal information, track their STEM OPT visa steps and see their company housing. HR reviews applications and documents, generates registration tokens, monitors every employee's work authorization and manages the houses.

> This repository is a portfolio copy of the team's repository with secrets removed. The full commit history and authorship are preserved.

## Architecture

```mermaid
flowchart LR
    FE[React SPA<br/>:5173] --> GW[API Gateway<br/>:10000<br/>JWT filter]
    FE --> AUTH[Auth Service<br/>:8081]
    GW --> APP[Application<br/>:10001]
    GW --> EMP[Employee<br/>:10003]
    GW --> HIRE[Hiring Mgmt<br/>:10004]
    GW --> HOUSE[Housing<br/>:10005]
    APP -- OpenFeign --> EMP
    HOUSE -- REST --> EMP
    APP -- RabbitMQ --> MAIL[Email<br/>:10002]
    HIRE -- RabbitMQ --> MAIL
    EUREKA[(Eureka)] -.registry.- GW
    CONFIG[(Config Server<br/>:8888)] -.config.- APP & EMP & HIRE & HOUSE & MAIL
    APP --> MYSQL[(MySQL / RDS)]
    HOUSE --> MYSQL
    HIRE --> MYSQL
    AUTH --> MYSQL
    EMP --> MONGO[(MongoDB Atlas)]
    APP --> S3[(AWS S3)]
    EMP --> S3
```

| Service | Responsibility |
|---|---|
| **Auth** (outside the gateway) | Registration with an HR-issued token, login, JWT, roles |
| **Gateway** | Routing through Eureka and JWT validation for every downstream call |
| **Employee** | Employee profile, addresses, contacts, visa records and documents (MongoDB) |
| **Application** | Onboarding application workflow, STEM OPT visa steps, document uploads to S3 |
| **HiringManagement** | Registration tokens, application review (approve or reject with comments) |
| **Housing** | Houses, landlords, facilities, facility reports and comments |
| **Email** | Consumes RabbitMQ messages and sends notification emails |
| **Eureka / SpringConfig** | Service discovery and centralized configuration |

## Tech stack

**Backend:** Java 8 and 17 · Spring Boot 2.7 and 3.2 · Spring Cloud (Gateway, Eureka, Config, OpenFeign) · Spring Security + JWT · Spring Data JPA / Hibernate · MySQL (AWS RDS) · MongoDB (Atlas) · RabbitMQ · AWS S3 · Swagger/OpenAPI · Actuator · Spring AOP
**Frontend:** React 19 · Redux Toolkit · React Router · Vite
**Testing and process:** JUnit 5 · Mockito · MockMvc · JaCoCo · Jira · GitHub Flow with pull-request reviews

## Features

**Employee:** token-based registration, a multi-section onboarding form with document uploads and in-browser preview, a personal information page with section-by-section editing, STEM OPT steps (I-983 → I-20 → OPT receipt → EAD) with email notifications, and housing details with facility reports and comments.

**HR:** an application tracking table, employee profiles with search, a visa status overview (days left, approve or reject documents with comments), registration token generation and emails, onboarding review with comments per field and per document, and house management (landlord, facilities, residents and paginated facility reports).

## My contributions (Geon Kang)

I owned the **Employee service profile and document APIs**:

- Employee profile view and update APIs, plus the profile response and update request DTOs
- HR-side employee profile APIs: the list with summaries (legal name, last four digits of the SSN, start date, visa type) and search by name
- Employee document list API, and **S3 presigned URLs** for previewing and downloading documents
- Unit tests for `EmployeeService`, `EmployeeOnboardingService` and `EmployeeHousingService`

While preparing this public copy I also:
- removed credentials from the configuration and from the full git history (`git filter-repo`), and moved the configuration to environment variables (`env.example`)
- fixed test suites that had drifted from the code, including the visa-status view, so that **every backend test suite passes (331 tests)**
- made the HR visa-status endpoint return an empty list instead of an error when the Employee service is unavailable

## Running locally

Prerequisites: JDK 17 (it also builds the Java 8 modules), Node 20+, MySQL, MongoDB and RabbitMQ.

```bash
cp backend/HROnboardingSystem/env.example backend/HROnboardingSystem/env   # fill in your values
# MySQL schema: docs/mysql-schema.sql   ·   MongoDB document shape: docs/mongodb-schema.md

cd backend/HROnboardingSystem
./mvnw install -DskipTests            # builds every service except Auth
(cd Auth && ./mvnw spring-boot:run)   # Auth is a separate build
# then start: SpringConfig → Eureka → Gateway → Employee, Application, HiringManagement, Housing, Email

cd frontend/HROnboardingSystem
npm install && npm run dev            # http://localhost:5173
```

The services read their shared settings (database URLs, S3 bucket, mail) from a Spring Cloud Config Git repository. Point `CONFIG_REPO_URI` at your own config repository. The team's config repository is private.

```bash
./mvnw test                  # all services (run from backend/HROnboardingSystem)
(cd Auth && ./mvnw test)
```

## Team process

Daily stand-ups and reports, Jira sprint board, feature branches with pull requests into `main` (see [`docs/git-workflow.md`](docs/git-workflow.md)), and a final presentation and demo.
