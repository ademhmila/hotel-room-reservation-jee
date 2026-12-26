# Security Architecture

1. **Authentication:** Handled by `AuthService` using `BCrypt.checkpw` (cost 12). On successful login, `LoginServlet` invalidates the previous HTTP session and creates a new one to prevent **Session Fixation**.
2. **Authorization (RBAC):**
    - **Web Layer:** `AuthFilter` intercepts `/staff/*`, `/housekeeping/*`, and `/admin/*`, redirecting unauthenticated users to `/login` and returning `403 Forbidden` for insufficient roles.
    - **REST Layer:** `HousekeepingResource` validates the session and role server-side, returning `401 Unauthorized` or `403 Forbidden` as JSON.
3. **CSRF Defense:** `CsrfFilter` generates a per-session UUID token (`csrfToken`) and validates it on every `POST` request outside `/api/*`.
4. **Input & Output Safety:** All JSPs are hidden under `/WEB-INF/views/`, contain zero Java scriptlets, and escape dynamic output with `<c:out>`. All database queries use JPQL named parameters.