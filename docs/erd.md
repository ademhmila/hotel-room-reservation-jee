# Entity-Relationship Diagram (`docs/erd.md`)

## Overview
The persistence layer contains **12 JPA entities** under `com.hotel.reservation.model`, all accessed exclusively through `@Stateless` repository classes using parameterized JPQL queries.

```mermaid
erDiagram
    ROOM_TYPES ||--o{ ROOMS : "categorizes"
    ROOM_TYPES ||--o{ SEASONAL_RATES : "overrides nightly rate"
    ROOMS ||--o{ RESERVATIONS : "booked for"
    ROOMS ||--o{ CLEANING_TASKS : "requires"
    ROOMS ||--o{ RECLAMATIONS : "reported on"
    GUESTS ||--o{ RESERVATIONS : "makes"
    USERS |o--o| GUESTS : "optional guest login"
    USERS ||--o{ CLEANING_TASKS : "assigned cleaner"
    USERS ||--o{ RECLAMATIONS : "submitted by / assigned tech"
    RESERVATIONS ||--o| PAYMENTS : "paid via"
    RESERVATIONS ||--o| REVIEWS : "reviewed after checkout"
    RESERVATIONS |o--o{ RECLAMATIONS : "linked stay"
```

## Entities & Key Constraints
1. **`room_types` (`RoomType`)**: `id`, `name` (unique), `description`, `capacity`, `nightly_rate`, `image_url`, `amenities`. Inverse `@OneToMany(mappedBy = "roomType")` to `Room`.
2. **`rooms` (`Room`)**: `id`, `room_number` (unique), `floor`, `room_type_id` (FK `@ManyToOne`), `housekeeping_status` (`READY`, `DIRTY`, `CLEANING`, `OUT_OF_SERVICE`), `image_url`, `version` (`@Version`).
3. **`guests` (`Guest`)**: `id`, `full_name`, `email`, `phone`, `user_id` (nullable unique FK `@OneToOne` to `User`). Inverse `@OneToMany(mappedBy = "guest")` to `Reservation`.
4. **`users` (`User`)**: `id`, `username` (unique), `password_hash` (BCrypt cost 12), `full_name`, `role` (`ADMIN`, `MANAGER`, `STAFF`, `HOUSEKEEPING`, `MAINTENANCE`, `GUEST`), `active`, `created_at`.
5. **`reservations` (`Reservation`)**: `id`, `confirmation_code` (unique), `room_id` (FK), `guest_id` (FK), `check_in_date`, `check_out_date`, `guests_count`, `total_price`, `status` (`PENDING_PAYMENT`, `CONFIRMED`, `CHECKED_IN`, `CHECKED_OUT`, `CANCELLED`, `EXPIRED`), `payment_status` (`UNPAID`, `PAID`, `REFUNDED`), `expires_at`, `special_requests`, `checked_in_at`, `checked_out_at`, `created_at`, `version` (`@Version`).
6. **`payments` (`Payment`)**: `id`, `reservation_id` (unique FK `@OneToOne`), `amount`, `payment_method`, `card_last4`, `transaction_ref` (unique), `status`, `paid_at`.
7. **`cleaning_tasks` (`CleaningTask`)**: `id`, `room_id` (FK), `assigned_to_id` (nullable FK to `User`), `status` (`PENDING`, `IN_PROGRESS`, `COMPLETED`), `notes`, `created_at`, `claimed_at`, `completed_at`, `version` (`@Version`).
8. **`reclamations` (`Reclamation`)**: `id`, `reservation_id` (nullable FK), `room_id` (FK), `submitted_by_id` (nullable FK), `reporter_name`, `category`, `priority`, `status` (`OPEN`, `IN_PROGRESS`, `RESOLVED`), `title`, `description`, `assigned_to_id` (nullable FK), `resolution_notes`, `created_at`, `resolved_at`, `version` (`@Version`).
9. **`seasonal_rates` (`SeasonalRate`)**: `id`, `room_type_id` (FK), `season_name`, `start_date`, `end_date`, `nightly_rate`.
10. **`reviews` (`Review`)**: `id`, `reservation_id` (unique FK `@OneToOne`), `rating` (1-5), `comment`, `approved`, `created_at`.
11. **`hotel_settings` (`HotelSettings`)**: Single-row site policy & branding configuration (`hotel_name`, `tagline`, `about_text`, `check_in_time`, `check_out_time`, `currency`, `hold_minutes`, `cancellation_deadline_hours`, `booking_enabled`, `amenities_summary`).
12. **`audit_logs` (`AuditLog`)**: Immutable audit trail (`actor_username`, `action`, `entity_type`, `entity_id`, `details`, `created_at`).
