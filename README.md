# Grand Horizon Hotel — Hotel Room Reservation & Operations System (Jakarta EE 11)

**Author:** Adem Hmila | **Assignment:** Project 6 — Hotel Room Reservation | **Platform:** Jakarta EE 11 / WildFly 36+

## Overview
Grand Horizon Hotel is a full-stack Jakarta EE 11 reservation, online checkout, housekeeping, maintenance, and property administration system. Guests can browse room photos and amenities, search live availability across half-open date intervals, place advance reservations held for a configurable TTL (`15` minutes by default) to prevent fake bookings from blocking inventory, complete simulated online payments, submit room reclamations, and leave post-checkout reviews. Front-desk staff, housekeeping, maintenance technicians, operations managers, and administrators share the same service layer across server-rendered JSP views and a JAX-RS JSON API. Concurrent double bookings are prevented via `LockModeType.PESSIMISTIC_WRITE` on the `Room` row inside `@Transactional` service boundaries, while an EJB `@Schedule` background timer automatically expires unpaid holds every minute. Payment processing and email/concierge notifications are simulated locally inside the application without external gateways.

## Roles & Capabilities
| Role | Access Paths | Capabilities |
| :--- | :--- | :--- |
| **Public Guest** | `/`, `/search`, `/book`, `/reservation`, `/register` | Browse rooms & photos, search availability, create advance holds, pay online, cancel, submit reclamations & reviews |
| **`GUEST`** | `/guest/portal` | Registered guest portal listing personal stays, payment status, and reclamation history |
| **`STAFF`** | `/staff/dashboard` | Filter reservations, walk-in/phone bookings, confirm pending holds, check-in (blocked unless room is `READY`), check-out, report issues |
| **`HOUSEKEEPING`** | `/housekeeping/dashboard`, `/api/housekeeping/*` | View live notifications & completed history, claim `PENDING` tasks (`@Version` locked), mark rooms `READY`, report room defects |
| **`MAINTENANCE`** | `/maintenance/dashboard`, `/api/reclamations/*` | Claim & resolve guest reclamations or internal room defects, restore `OUT_OF_SERVICE` rooms |
| **`MANAGER`** | `/manager/dashboard`, `/staff/*`, `/housekeeping/*`, `/maintenance/*` | Revenue & occupancy KPIs, seasonal pricing rules, review moderation, room status overrides |
| **`ADMIN`** | `/admin/dashboard`, `/admin/export`, `/api/admin/*` | Full site settings (`HotelSettings`), user lifecycle (create, role change, enable/disable, password reset), rooms & types, seasonal rates, bookings, CSV export, audit log |

## Architecture & CDI/EJB Scope Choices
- **Request Path:** `HTTP Client -> CsrfFilter -> AuthFilter -> SiteSettingsFilter -> Servlet / JAX-RS Resource -> Service (@Stateless) -> Repository (@Stateless, EntityManager) -> Database (H2 / PostgreSQL)`
- **Web Layer (`WEB-INF/views/*.jsp`):** Servlets + JSP + JSTL (`jakarta.tags.core`) + EL only (zero `<% %>` scriptlets), Post/Redirect/Get on all form mutations.
- **Bean Scopes:**
  - `@Stateless` (`ReservationService`, `RoomService`, `AuthService`, `HousekeepingService`, `ReclamationService`, `ReviewService`, `SettingsService`, `AuditService`, repositories): stateless transaction boundaries and thread-safe pooling per request.
  - `@SessionScoped` (`BookingSessionBean`): remembers a guest's last search dates and party size across redirects within their HTTP session.
  - `@Singleton` (`NotificationHubBean`, `@Startup DataSeeder`, `@Schedule ReservationExpirationScheduler`): shared in-memory notification feed, startup seed guard (`hotel.seed.enabled`), and periodic unpaid-hold expiration timer.

## Default Seed Accounts (Dev Profile)
> Obviously test-only credentials seeded when `hotel.seed.enabled` is not `false`.

| Role | Username | Password |
| :--- | :--- | :--- |
| `ADMIN` | `admin` | `admin123` |
| `MANAGER` | `manager` | `manager123` |
| `STAFF` | `staff` | `staff123` |
| `HOUSEKEEPING` | `cleaner1` / `cleaner2` | `clean123` |
| `MAINTENANCE` | `tech1` | `maint123` |
| `GUEST` | `guest1` | `guest123` |

## Running in Development (H2 + WildFly 36+)
1. Configure datasource `java:jboss/datasources/HotelDS` in `standalone.xml`:
   ```xml
   <datasource jndi-name="java:jboss/datasources/HotelDS" pool-name="HotelDS" enabled="true" use-java-context="true">
       <connection-url>jdbc:h2:file:~/hotel-db;DB_CLOSE_DELAY=-1</connection-url>
       <driver>h2</driver>
       <security user-name="sa" password="sa"/>
   </datasource>
   ```
2. Build and test from the repository root:
   ```bash
   mvn clean package
   ```
3. Copy `target/hotel-reservation.war` to `C:\servers\wildfly\standalone\deployments\` and start `standalone.bat` (or `./standalone.sh`).
4. Open `http://localhost:8080/hotel-reservation/`.

## Running in Production (PostgreSQL)
1. Install the PostgreSQL JDBC driver module in WildFly and configure `java:jboss/datasources/HotelProdDS` with credentials stored in server configuration / environment variables.
2. Initialize the PostgreSQL schema using [schema-postgres.sql](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/src/main/resources/db/schema-postgres.sql) (`prod` profile sets `hibernate.hbm2ddl.auto=validate`).
3. Build the production WAR and disable demo seed credentials via `-Dhotel.seed.enabled=false`:
   ```bash
   mvn clean package -Pprod
   ```
4. Deploy `target/hotel-reservation.war` and verify against `PRODUCTION_CHECKLIST.md`.

## Tests (`mvn test`)
- `ReservationServiceTest`: Protects night-based pricing, inverted/same-day range rejection (`400`), dirty-room check-in blocking (`409`), checkout-to-cleaning task creation, and simulated payment confirmation / hold expiration (`409`).
- `ReservationIntegrationTest`: Runs real JPA/JPQL queries against H2 verifying same-day turnover (`0` overlap), overlapping/enclosing date conflicts, expired `PENDING_PAYMENT` hold exclusion, and 2-thread concurrent booking under `PESSIMISTIC_WRITE` (`1` winner, `1` conflict).
- `HotelResourceTest`: Exercises JAX-RS `HotelResource` status codes (`201`, `400`, `204`).
- `ProtectedResourceAuthTest`: Verifies server-side `401` and `403` enforcement on protected REST resources (`HousekeepingResource`, `AdminResource`).

## API & Documentation
- REST API Contract: [docs/api.md](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/docs/api.md) (and runnable collection in [docs/requests.http](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/docs/requests.http))
- ER Diagram & Schema: [docs/erd.md](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/docs/erd.md)
- Security Notes: [docs/security.md](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/docs/security.md)
- Production Checklist: [PRODUCTION_CHECKLIST.md](file:///c:/Users/ADEM/Desktop/hotel-room-reservation-jee/PRODUCTION_CHECKLIST.md)

## Known Limitations
- Online card payments and guest/concierge notifications are simulated locally; no external PSP or SMTP server is integrated.
- `NotificationHubBean` stores the latest 30 housekeeping/system alerts in memory, so live alert feed entries reset on server restart (persistent tasks, reservations, payments, reclamations, and audit logs remain in the database).
