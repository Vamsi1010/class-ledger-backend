# Class Ledger API

Spring Boot, Spring Data JPA and Hibernate for teacher workspaces. A teacher can register, enrol students, edit attendance and marks, and view weighted reports within their own batches. Public registration creates an isolated workspace. There is no school affiliation check.

## Local use

Run `mvn spring-boot:run` with JDK 17 or 21 and Maven 3.9+. The default database is a local H2 file under data/teachers. The local frontend origin is http://127.0.0.1:5173. To use a blank MySQL 8 database instead, set DB_URL, DB_USER and DB_PASSWORD in your environment. For example, DB_URL can be jdbc:mysql://localhost:3306/classledger. Hibernate creates the tables. Use a new database rather than assigning older unauthenticated student records to a teacher automatically.

## Render

Import main as a Docker web service. Set FRONTEND_ORIGIN to the exact Vercel HTTPS origin without a trailing slash. Set health check to /health. Render supplies PORT. The image listens on 0.0.0.0. A temporary demo can set DB_URL to jdbc:h2:mem:ledger;MODE=MySQL. All demo records disappear on restart. For persistent hosting configure a managed MySQL database with TLS and separate database credentials in Render. Do not commit credentials.

## Authentication

POST /api/auth/register and /api/auth/login accept username (3–32 letters, digits or underscores) and password (10+ characters, at most 72 UTF-8 bytes). The password is stored as a BCrypt hash. Send the returned token in Authorization as Bearer followed by a space and the token. POST /api/auth/logout invalidates the current token. Sessions expire in four hours or on server restart. Single server instance only. Add invitation or identity verification, abuse controls, backups and an appropriate student data policy before institutional use. Use fictional demo data.

## Teacher endpoints

- GET and POST /api/batches list or create batches.
- PUT /api/batches/{id} renames a batch.
- POST /api/batches/{id}/students enrols a student.
- PUT /api/batches/{id}/sheet saves all rows for a date or assessment in a transaction.
- GET /api/batches/{id}/report returns roster, totals and individual records.

Run `node test-api.mjs` with Node 20+ on a disposable database. This creates two fictional accounts, checks ownership, validates corrections and tests logout. The API defaults to http://127.0.0.1:8080 and can be overridden with API_ORIGIN.
