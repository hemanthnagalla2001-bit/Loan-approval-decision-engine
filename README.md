# Loan Approval Decision Engine

A backend system that automates loan application intake, validation, configurable rule-based decisioning, risk scoring, and full audit/status tracking for a lending workflow.

## Overview

The engine accepts loan applications, runs them through a configurable set of business rules and a weighted risk model, and produces a decision: automatic approval, automatic rejection, or manual review. Every state transition is recorded in a status history table and a separate audit log, giving a complete trace of who did what and when for each application.

## Features

- Applicant self-service: submit, view, update and cancel loan applications
- Configurable business rules (credit score, income, debt-to-income, loan-to-income) stored in the database, not hardcoded
- Weighted risk scoring engine producing a LOW / MEDIUM / HIGH risk grade
- Automatic decisioning pipeline with manual review fallback
- Full status history and audit trail for every application
- Role-based access control with JWT authentication (ADMIN, LOAN_OFFICER, APPLICANT)
- Dashboard summary endpoint with portfolio-level statistics
- Dockerized backend with Oracle Database support

## Tech Stack

- Java 17
- Spring Boot 3 (Web, Validation, Actuator)
- Spring Security with JWT (jjwt)
- Spring Data JPA / Hibernate
- Oracle Database (Oracle XE for local/Docker use)
- H2 (in-memory, used only for the automated test suite)
- Maven
- Docker / Docker Compose
- JUnit 5 and Mockito

## Architecture Summary

The backend follows a layered architecture:

```
controller   -> REST endpoints, request/response mapping, role enforcement
service      -> business orchestration (applications, rules, risk, dashboard)
rules        -> the decision engine that evaluates configurable business rules
audit        -> audit logging service and audit action vocabulary
security     -> JWT generation/validation, authentication filter, user details
repository   -> Spring Data JPA repositories
entity       -> JPA entities and enums
dto          -> request/response objects, decoupled from entities
exception    -> custom exceptions and a global exception handler
config       -> Spring Security configuration and startup data seeding
```

A loan application moves through the following statuses:

```
SUBMITTED -> UNDER_REVIEW -> APPROVED | REJECTED | MANUAL_REVIEW
                                                  \-> CANCELLED
```

Each transition is written to `application_status_history` (previous/current status, who changed it, why) and to `application_audit_logs` (a flatter, action-oriented log used for compliance and traceability).

## Backend Setup

### Prerequisites

- JDK 17+
- Maven 3.9+
- An Oracle Database instance (or use Docker Compose, see below)

### Running locally

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

The application reads its configuration from environment variables (see below) with sensible local defaults. By default it expects an Oracle instance reachable at `jdbc:oracle:thin:@localhost:1521/XEPDB1`.

On first startup (when `SEED_DATA` is not set to `false`), the application seeds:
- a default admin user
- a default loan officer and applicant user
- the eight configurable business rules used by the decision engine
- three sample loan applications

## Docker Setup

From the project root:

```bash
docker-compose up --build
```

This starts:
- `oracle-db`: an Oracle XE container (`gvenzl/oracle-xe`) with a health check
- `backend`: the Spring Boot application, built from `backend/Dockerfile`, waiting for the database to become healthy before starting

The API will be available at `http://localhost:8080`.

To stop and remove containers:

```bash
docker-compose down
```

## Oracle Database Setup

If you are not using Docker, point the application at any Oracle Database (XE, Standard, or Autonomous) by setting the environment variables below. Hibernate is configured with `ddl-auto: update`, so schema objects are created automatically on first run. No credentials are hardcoded anywhere in the codebase.

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC URL for the Oracle database | `jdbc:oracle:thin:@localhost:1521/XEPDB1` |
| `DB_USERNAME` | Database username | `loan_engine` |
| `DB_PASSWORD` | Database password | `loan_engine` |
| `DDL_AUTO` | Hibernate schema generation strategy | `update` |
| `JWT_SECRET` | Secret key used to sign JWT tokens | (must be overridden in production) |
| `JWT_EXPIRATION_MS` | Token expiry in milliseconds | `86400000` |
| `SEED_DATA` | Whether to seed default users/rules/applications | `true` |
| `SEED_ADMIN_EMAIL` | Email of the seeded admin account | `admin@loanengine.com` |
| `SEED_ADMIN_PASSWORD` | Password of the seeded admin account | `Admin@12345` |
| `SERVER_PORT` | Port the backend listens on | `8080` |

## REST API Endpoints

### Authentication
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

### Loan Applications
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/loan-applications` | APPLICANT, ADMIN |
| GET | `/api/loan-applications` | Authenticated (scoped to own applications for APPLICANT) |
| GET | `/api/loan-applications/{id}` | Owner, LOAN_OFFICER, ADMIN |
| GET | `/api/loan-applications/application-number/{applicationNumber}` | Owner, LOAN_OFFICER, ADMIN |
| PUT | `/api/loan-applications/{id}` | Owner, ADMIN (while SUBMITTED) |
| DELETE | `/api/loan-applications/{id}` | Owner, ADMIN (while SUBMITTED) |
| POST | `/api/loan-applications/{id}/submit` | Owner, ADMIN |
| POST | `/api/loan-applications/{id}/evaluate` | LOAN_OFFICER, ADMIN |
| GET | `/api/loan-applications/{id}/status` | Authenticated |
| GET | `/api/loan-applications/{id}/history` | Authenticated |

### Business Rules
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/business-rules` | ADMIN |
| GET | `/api/business-rules` | ADMIN |
| GET | `/api/business-rules/{id}` | ADMIN |
| PUT | `/api/business-rules/{id}` | ADMIN |
| DELETE | `/api/business-rules/{id}` | ADMIN |
| PATCH | `/api/business-rules/{id}/activate` | ADMIN |
| PATCH | `/api/business-rules/{id}/deactivate` | ADMIN |

### Risk Evaluation
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/risk-evaluations/{applicationId}` | LOAN_OFFICER, ADMIN |
| GET | `/api/risk-evaluations/{applicationId}` | LOAN_OFFICER, ADMIN |

### Audit
| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/audit/logs` | LOAN_OFFICER, ADMIN |
| GET | `/api/audit/logs/application/{applicationId}` | LOAN_OFFICER, ADMIN |

### Dashboard
| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/dashboard/summary` | LOAN_OFFICER, ADMIN |

## Security and Roles

Authentication is stateless and JWT-based. On login or registration the API returns a bearer token that must be sent as `Authorization: Bearer <token>` on every subsequent request. Passwords are hashed with BCrypt before being persisted; the plaintext password never touches the database.

Three roles are supported:

- **ADMIN** — manages business rules, can view and manage all applications and audit logs
- **LOAN_OFFICER** — evaluates applications, runs risk evaluations, views audit logs and the dashboard
- **APPLICANT** — creates and views their own applications only (ownership is determined by matching the authenticated user's email against the application's email)

Authorization is enforced with method-level `@PreAuthorize` checks in the controller layer, backed by Spring Security's role hierarchy.

## Business Rules Explanation

The decision engine evaluates a loan application against the following rules, in order, using values stored in the `business_rules` table (each rule can be edited or deactivated by an ADMIN without a code change):

1. **Minimum credit score** — reject if `creditScore < 600`
2. **Minimum income** — send to manual review if `annualIncome < 35000`
3. **Debt-to-income** — reject if `existingDebt / annualIncome > 0.45`
4. **Loan-to-income** — send to manual review if `loanAmount > annualIncome * 5`
5. **Automatic approval** — approve if all of the following hold:
   - `creditScore >= 720`
   - `annualIncome >= 60000`
   - `existingDebt / annualIncome <= 0.35`
   - `loanAmount <= annualIncome * 4`
6. **Fallback** — if none of the above conditions are triggered, the application is sent to `MANUAL_REVIEW`

If a configured rule is missing or deactivated, the engine falls back to these same default thresholds.

## Risk Scoring Explanation

Each evaluated application receives four component scores (0–100):

- **Credit score component** — linear scale across the 300–850 credit score range
- **Income component** — `annualIncome / 100000`, capped at 100
- **Debt-to-income component** — `100 - (debtToIncomeRatio * 100)`, capped at 0–100
- **Employment component** — fixed weight by employment status (EMPLOYED 100, SELF_EMPLOYED 80, RETIRED 70, STUDENT 50, UNEMPLOYED 20)

These are combined into a weighted total: 35% credit score, 25% income, 25% debt-to-income, 15% employment. The resulting score maps to a risk grade:

- **LOW**: score >= 75
- **MEDIUM**: score 50–74
- **HIGH**: score < 50

Each evaluation is persisted in `risk_evaluations`, so the full scoring history for an application is retained even if it is evaluated more than once.

## Audit Logging Explanation

Every meaningful action on a loan application — creation, update, submission, evaluation, approval, rejection, manual review, deletion — is written to `application_audit_logs` with the old and new status, who performed the action, a timestamp, and a human-readable reason. A separate `application_status_history` table tracks the strict sequence of status transitions for an application, independent of the audit log. Both are exposed through read-only REST endpoints so they can be queried without direct database access.

## Testing

Run the full test suite (uses an in-memory H2 database, no Oracle instance required):

```bash
cd backend
mvn test
```

Test coverage includes:
- `DecisionEngineTest` — automatic approval, rejection on low credit score, rejection on high debt-to-income, manual review on low income, manual review on loan-to-income, fallback to manual review
- `RiskEvaluationServiceTest` — risk grade boundaries and weighted score calculation
- `BusinessRuleServiceTest` — rule CRUD, duplicate rule codes, activate/deactivate
- `AuditLogServiceTest` — audit log creation and retrieval
- `LoanApplicationServiceTest` — application creation, status history updates, evaluation flow, ownership checks
- `AuthControllerTest`, `BusinessRuleControllerTest` — endpoint-level validation and role-based access control

## Sample API Requests

Register a user:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane.doe@example.com","password":"Password123","role":"APPLICANT"}'
```

Log in:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane.doe@example.com","password":"Password123"}'
```

Create a loan application:

```bash
curl -X POST http://localhost:8080/api/loan-applications \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "applicantName": "Jane Doe",
    "email": "jane.doe@example.com",
    "phone": "555-010-2002",
    "dateOfBirth": "1992-05-14",
    "employmentStatus": "EMPLOYED",
    "annualIncome": 72000,
    "creditScore": 730,
    "loanAmount": 18000,
    "loanPurpose": "AUTO",
    "loanTermMonths": 48,
    "existingDebt": 6000
  }'
```

Evaluate an application (LOAN_OFFICER or ADMIN token):

```bash
curl -X POST http://localhost:8080/api/loan-applications/1/evaluate \
  -H "Authorization: Bearer <token>"
```

## Screenshots

_Placeholder section — add screenshots of API responses, dashboard output, or Docker logs here once available._

## Future Improvements

- Pagination and filtering on the loan applications list endpoint
- Refresh tokens and token revocation
- Notification hooks (email/webhook) on decision events
- Versioned/auditable business rule changes (who changed a rule and when)
- OpenAPI/Swagger documentation
- Flyway-managed schema migrations instead of `ddl-auto: update`
