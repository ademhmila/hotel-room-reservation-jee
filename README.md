# Hotel Room Reservation System (Jakarta EE 11)

Full-stack Hotel Room Reservation and Housekeeping Management application built with **Jakarta EE 11**, **WildFly 36+**, **JPA (Hibernate)**, **CDI/EJB**, **Servlets/JSP (JSTL)**, and **JAX-RS**.

## Features
- **Public Guest Flow:** Search available rooms by date range and guest count, book rooms with instant confirmation codes, look up and cancel `CONFIRMED` reservations.
- **Half-Open Interval Availability & Concurrency:** Prevents double-booking using half-open date intervals (`checkIn < requestedCheckOut AND checkOut > requestedCheckIn`) and `LockModeType.PESSIMISTIC_WRITE` on the `Room` row during booking.
- **Automated Housekeeping Workflow:** Checking out a guest atomically marks the room `DIRTY`, creates a `CleaningTask`, and notifies the housekeeping dashboard. Check-in is blocked (`409 Conflict`) until a housekeeper claims (`CLEANING`) and completes (`READY`) the task (protected by `@Version` optimistic locking).
- **Role-Based Access Control (RBAC):** `ADMIN`, `STAFF`, and `HOUSEKEEPING` roles with BCrypt password hashing (cost 12), CSRF token protection, and session fixation defense.
- **REST API (`/api`):** JSON endpoints with DTOs, HTTP status mapping, and server-side authorization.

## Default Seed Accounts (Dev Profile)
| Role | Username | Password |
| :--- | :--- | :--- |
| Admin | `admin` | `admin123` |
| Front Desk Staff | `staff` | `staff123` |
| Housekeeping | `cleaner1` | `clean123` |
| Housekeeping | `cleaner2` | `clean123` |

## Build & Run
1. **Run Tests (JUnit 5 + Mockito + H2 Integration):**
   ```bash
   mvn clean test