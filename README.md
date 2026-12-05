# Academic ERP: Faculty Disburse Salary (use case 6.4)

Enterprise Software Development mini project. One feature of the Academic ERP is implemented end to end:
an Accounts employee signs in, reviews faculty salaries, edits salary details and disburses a month's
salary to one or several faculty members.

## Features

- Google sign-in with two roles: **Admin** (Accounts department) and **Normal User** (Faculty).
- Admin: list faculty with salary and paid/pending status for a chosen month, edit a faculty member's
  base salary, disburse salary to one or many faculty, and see a per-person result.
- Normal user: read-only history of their own disbursed salary. Admin screens and APIs are refused.
- Validation and error handling: every expected error returns a clean JSON message, never a 500.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | React (Vite), React Router, Axios, `@react-oauth/google` |
| Backend | Spring Boot 3, Spring Web, Spring Data JPA, Spring Security, Bean Validation |
| Auth | Google ID token verified by the backend, then a JWT for API calls |
| Database | MySQL 8 |

## Roles and how they are decided

The signed-in Google email is matched to a row in `employees`. The employee's department decides the role:

| Department | Role |
|---|---|
| Accounts | ADMIN |
| Faculty | USER |
| anything else, or an unknown email | rejected (403) |

## Database

Table and column names follow the shared Academic-ERP schema: `departments`, `employees` and
`employee_salary`. Three columns are additions for this feature: `employees.base_salary`,
`employee_salary.pay_month` and `employee_salary.disbursed_by`. A unique key on
`(employee_id, pay_month)` prevents paying the same person twice for one month.

## Project structure

```
backend/    Spring Boot app (controller, service, repository, entity, dto, security, exception)
frontend/   React app (api, auth, components, pages)
db/         create_tables.sql, alter_tables.sql, insert_data.sql
docs/       database design (class diagram, OR mapping, scripts) and class-diagram.puml
```

## Setup

### 1. Database

```sql
CREATE DATABASE salary_db;
CREATE USER 'esd_user'@'localhost' IDENTIFIED BY '<choose a password>';
GRANT ALL PRIVILEGES ON salary_db.* TO 'esd_user'@'localhost';
```

Replace the two `REPLACE_ME` emails in `db/insert_data.sql` with the Google accounts you will sign in with,
then run, in order:

```
mysql -u esd_user -p salary_db < db/create_tables.sql
mysql -u esd_user -p salary_db < db/alter_tables.sql
mysql -u esd_user -p salary_db < db/insert_data.sql
```

### 2. Google OAuth client

In Google Cloud Console create a project, configure the OAuth consent screen (External, Testing, add your
test users) and create an OAuth client of type **Web application** with authorised JavaScript origins
`http://localhost:5173` and `http://localhost`. Copy the Client ID.

### 3. Configuration

Backend: copy `backend/src/main/resources/application-local.properties.example` to
`application-local.properties` and fill in the DB password, Google Client ID and a JWT secret
(32+ characters). Frontend: copy `frontend/.env.example` to `frontend/.env` and set `VITE_GOOGLE_CLIENT_ID`.
Both files are git-ignored.

### 4. Run

```
cd backend  && mvn spring-boot:run        # http://localhost:8080
cd frontend && npm install && npm run dev  # http://localhost:5173
```

## API

| Method | Path | Role | Purpose |
|---|---|---|---|
| POST | `/api/auth/google` | public | Exchange a Google ID token for a JWT |
| GET | `/api/auth/me` | any | Current user |
| GET | `/api/faculty?month=YYYY-MM` | ADMIN | Faculty with salary and paid status for the month |
| PUT | `/api/faculty/{id}/salary` | ADMIN | Update base salary |
| POST | `/api/salary/disburse` | ADMIN | Disburse `{employeeIds[], month}`, per-person results |
| GET | `/api/salary/me` | any | Own disbursement history |

## Validation and error handling

| Case | Result |
|---|---|
| No faculty selected, bad month format, salary not above 0 | 400 with details |
| Future month | 400 |
| Already disbursed for that person and month | reported per person; also blocked by a database unique constraint |
| Employee not found or not faculty | reported per person |
| Missing, invalid or expired token | 401 |
| Non-admin calls an admin endpoint | 403 |
| Google account not in the system | 403 |

Errors share one JSON shape: `timestamp`, `status`, `error`, `message`, `details`.

## Where to change things

| Change | Place |
|---|---|
| New field on salary (for example a bonus) | `db/alter_tables.sql`, `Employee` / `SalaryDisbursement` entities, DTOs, `SalaryService`, admin page |
| Another role or department rule | `AuthService.resolveRole`, `Roles` |
| New error type | `GlobalExceptionHandler` |
| Endpoint protection | `SecurityConfig`, `@PreAuthorize` on controllers |
