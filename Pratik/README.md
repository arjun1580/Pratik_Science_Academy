# Coaching ERP Backend

Production-grade Spring Boot backend for a coaching institute ERP.

## Stack

- Java 21
- Spring Boot 3.3
- MySQL 8
- Spring Security with JWT
- Flyway migrations
- OpenAPI / Swagger
- Firebase Cloud Messaging

## Run locally

1. Start MySQL with `docker compose up -d`
2. Configure environment variables if needed:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET`
   - `FIREBASE_CREDENTIALS_PATH`
3. Run `mvn clean test`
4. Run `mvn spring-boot:run`

## Default bootstrap admin

- Email: `admin@coachingerp.com`
- Password: `Admin@123`

Override with `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD`.

## API docs

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Admin operations included

- Student onboarding and activation updates
- Bulk delete of all student data
- Teacher onboarding and activation updates
- Course create/update/list
- Student course enrollment management
- Batch create/update/delete/list
- Student fee assignment, payment updates, and direct fee record edits

## Student password generation

- Admin does not provide a password while creating a student
- Initial student password is auto-generated as `{firstName + students.id}`
- The generated password is returned in the student creation response
