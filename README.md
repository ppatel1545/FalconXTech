# Falcon Coaching Management System

Production-grade coaching institute management system built with Spring Boot 4, MySQL, and a plain HTML/CSS/Vanilla JavaScript frontend.

## Stack

- Java 17
- Spring Boot 4.0.5
- Spring Web, Spring Data JPA, Validation, Flyway
- Spring Security
- MySQL
- JUnit 5 + Mockito

## Run

1. Start MySQL and create a database named `falcon_coaching`.
2. Set environment variables if needed:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
3. Run the app:

```bash
mvn spring-boot:run
```

## Pages

- `/index.html`
- `/students.html`
- `/attendance.html`
- `/reports.html`

## API Base

- `/api/admin/students`
- `/api/admin/attendance`
- `/api/admin/reports`
- `/auth/student/login`
- `/auth/student/logout`

## Student Portal

- Register student with `userId` and password at `/student-register.html`
- Login with `userId` and password at `/student-login.html`
- Student sessions are maintained using the HTTP session cookie

## Admin Student Module

- Search and pagination are available on the student list
- Student delete is soft delete
- Admin can enable or disable student login accounts

## Notes

- Database schema is created through Flyway on startup.
- The codebase is organized in a layered architecture with DTOs, services, repositories, entities, exception handling, and basic logging.
