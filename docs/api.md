# REST API Contract (`/api`)

Base URL: `http://localhost:8080/hotel-reservation/api`

| Method | Path | Auth | Success | Error Codes | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/room-types` | Public | `200 OK` | — | List all room types with capacity and nightly rates |
| `GET` | `/availability?from=YYYY-MM-DD&to=YYYY-MM-DD&guests=2` | Public | `200 OK` | `400` | Search available rooms using half-open date intervals |
| `POST` | `/reservations` | Public | `201 Created` | `400, 404, 409` | Create a new reservation (with `PESSIMISTIC_WRITE` room lock) |
| `GET` | `/reservations/{code}` | Public | `200 OK` | `404` | Retrieve booking details by confirmation code |
| `POST` | `/reservations/{code}/pay` | Public / Guest | `200 OK` | `400, 404, 409` | Simulate online payment & confirm a `PENDING_PAYMENT` hold |
| `POST` | `/reservations/{code}/review` | Public / Guest | `201 Created` | `400, 403, 404, 409` | Submit a 1-5 rating review for a `CHECKED_OUT` stay |
| `DELETE` | `/reservations/{code}` | Public | `204 No Content` | `404, 409` | Cancel a `CONFIRMED` or `PENDING_PAYMENT` reservation |
| `GET` | `/reviews` | Public | `200 OK` | — | List approved guest reviews |
| `POST` | `/reclamations` | Public / Guest | `201 Created` | `400, 403, 404, 409` | Submit a room reclamation linked to a reservation code |
| `GET` | `/reclamations` | `MAINTENANCE`/`STAFF`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403` | List all room reclamations and maintenance tickets |
| `POST` | `/reclamations/{id}/claim` | `MAINTENANCE`/`STAFF`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403, 404, 409` | Claim an `OPEN` reclamation ticket |
| `POST` | `/reclamations/{id}/resolve` | `MAINTENANCE`/`STAFF`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403, 404, 409` | Resolve a reclamation and optionally restore room `READY` |
| `GET` | `/housekeeping/tasks` | `HOUSEKEEPING`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403` | List active (`PENDING` / `IN_PROGRESS`) cleaning tasks |
| `POST` | `/housekeeping/tasks/{id}/claim` | `HOUSEKEEPING`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403, 404, 409` | Claim a pending room cleaning task |
| `POST` | `/housekeeping/tasks/{id}/complete` | `HOUSEKEEPING`/`MANAGER`/`ADMIN` | `200 OK` | `401, 403, 404, 409` | Mark a claimed room as `READY` |
| `GET` | `/admin/stats` | `MANAGER`/`ADMIN` | `200 OK` | `401, 403` | Retrieve revenue, booking, and open reclamation KPIs |
| `PATCH` | `/admin/rooms/{id}/status?status=READY` | `MANAGER`/`ADMIN` | `200 OK` | `400, 401, 403, 404` | Override room housekeeping/maintenance status |
| `PATCH` | `/admin/users/{id}/toggle-active` | `ADMIN` | `200 OK` | `401, 403, 404, 409` | Enable or disable a user account |
