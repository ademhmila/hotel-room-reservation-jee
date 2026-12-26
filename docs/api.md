# REST API Contract (`/api`)

Base URL: `http://localhost:8080/hotel-reservation/api`

| Method | Path | Auth | Success | Error Codes | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/room-types` | Public | `200 OK` | — | List all room types with capacity and nightly rates |
| `GET` | `/availability?from=YYYY-MM-DD&to=YYYY-MM-DD&guests=2` | Public | `200 OK` | `400` | Search available rooms using half-open date intervals |
| `POST` | `/reservations` | Public | `201 Created` | `400, 404, 409` | Create a new reservation (with pessimistic room lock) |
| `GET` | `/reservations/{code}` | Public | `200 OK` | `404` | Retrieve booking details by confirmation code |
| `DELETE` | `/reservations/{code}` | Public | `204 No Content` | `404, 409` | Cancel a `CONFIRMED` reservation |
| `GET` | `/housekeeping/tasks` | `HOUSEKEEPING` / `ADMIN` | `200 OK` | `401, 403` | List active (`PENDING` / `IN_PROGRESS`) cleaning tasks |
| `POST` | `/housekeeping/tasks/{id}/claim` | `HOUSEKEEPING` / `ADMIN` | `200 OK` | `401, 403, 404, 409` | Claim a pending room cleaning task |
| `POST` | `/housekeeping/tasks/{id}/complete` | `HOUSEKEEPING` / `ADMIN` | `200 OK` | `401, 403, 404, 409` | Mark a claimed room as `READY` |