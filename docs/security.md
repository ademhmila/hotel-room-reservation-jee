# Security Architecture

1. **Authentication & Password Storage:** `AuthService` hashes and verifies passwords with `BCrypt` (`cost = 12`) and rejects disabled accounts (`active == false`). On login (`LoginServlet`) and guest registration (`RegisterServlet`), any existing HTTP session is invalidated and a fresh session + `csrfToken` is created to prevent **Session Fixation**.
2. **Server-Side Authorization (RBAC & Ownership):**
   - **Web Layer:** `AuthFilter` protects `/admin/*`, `/manager/*`, `/staff/*`, `/housekeeping/*`, `/maintenance/*`, and `/guest/*`, redirecting unauthenticated requests to `/login` and returning HTTP `403` for unauthorized roles.
   - **REST Layer:** `HousekeepingResource`, `ReclamationResource`, and `AdminResource` enforce session and role checks server-side, returning JSON `401 Unauthorized` or `403 Forbidden`.
   - **Object-Level Ownership:** `ReclamationService.submitByGuest` and `ReviewService.submitReview` verify that a logged-in `GUEST` user can only submit actions on reservations owned by their account (`403` otherwise).
3. **CSRF Defense:** `CsrfFilter` issues a per-session UUID `csrfToken` and validates it on every state-changing non-API `POST` request (`403` on mismatch).
4. **Input, Payment & Output Safety:** All JSPs live under `/WEB-INF/views/`, contain zero scriptlets, and escape dynamic text with `<c:out>`. Simulated card checkout strips digits and persists only `cardLast4` (never full card numbers or CVV). All queries use named JPQL parameters.
