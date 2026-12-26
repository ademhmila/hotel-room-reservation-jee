---

### 2. `PRODUCTION_CHECKLIST.md` — **[Markdown File]** (في الـ root)
```markdown
# Production Readiness Checklist

- [x] **Maven Profiles (`dev` / `prod`):** `dev` uses H2 (`update`, `show_sql=true`); `prod` uses `HotelProdDS` (`validate`, `show_sql=false`).
- [x] **No Hardcoded Secrets:** Database credentials are managed via WildFly JNDI Datasources, never in source code.
- [x] **Password Hashing:** BCrypt with cost factor 12 (`AuthService`).
- [x] **Session Security:** `HttpOnly` cookie enabled in `web.xml`; session invalidated and regenerated on login (`LoginServlet`).
- [x] **CSRF Protection:** Synchronizer token (`CsrfFilter`) enforced on all non-API `POST` forms.
- [x] **XSS & SQLi Prevention:** JSTL `<c:out>` escaping in all JSP views (zero scriptlets); parameterized JPQL named queries in all repositories.
- [x] **Error Handling:** Custom `error.jsp` for HTTP `403`, `404`, `500` and `BookingExceptionMapper` for REST JSON errors (no stack traces exposed).
- [x] **Concurrency Control:** `PESSIMISTIC_WRITE` lock on `Room` during reservation creation; `@Version` optimistic lock on `Room` and `CleaningTask`.