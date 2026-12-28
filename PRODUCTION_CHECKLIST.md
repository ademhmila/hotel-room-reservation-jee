# Production Readiness Checklist

- [x] **Maven Profiles (`dev` / `prod`):** `dev` uses `java:jboss/datasources/HotelDS` (H2, `update`); `prod` uses `java:jboss/datasources/HotelProdDS` (PostgreSQL, `validate`, `show_sql=false`).
- [x] **No Hardcoded Secrets:** Database credentials live exclusively in WildFly datasource configuration or server environment variables, never in source code.
- [x] **PostgreSQL Schema Validation:** Production `hbm2ddl.auto` is `validate`; run `src/main/resources/db/schema-postgres.sql` before deploying the WAR.
- [x] **Clean Server Deployment:** Packaged WAR (`mvn clean package -Pprod`) deploys cleanly to WildFly 36+ outside the IDE and passes the main booking, payment, and housekeeping flows.
- [x] **Session Cookie Security:** `HttpOnly` is enabled in `WEB-INF/web.xml`; enable `<secure>true</secure>` in `web.xml` (or terminate TLS at reverse proxy) when serving over HTTPS.
- [x] **Logout Invalidation:** `LogoutServlet` calls `session.invalidate()` on the server.
- [x] **BCrypt Cost Factor:** `AuthService` uses `BCrypt.gensalt(12)` (`>= 10`).
- [x] **Controlled Error Pages:** `web.xml` routes HTTP `403`, `404`, and `500` to `WEB-INF/views/error.jsp` and `BookingExceptionMapper` returns JSON errors with zero stack traces exposed.
- [x] **Default Test Accounts Guard:** `DataSeeder` honors `-Dhotel.seed.enabled=false` (or `HOTEL_SEED_ENABLED=false`) so dev test credentials are disabled in production; change the `ADMIN` password immediately after initial setup.
- [x] **Database Backup & Restore Steps:**
  - **Backup:** `pg_dump -U hotel_user -h localhost -F c -f hotel_backup_$(date +%F).dump hotel_prod`
  - **Restore:** `pg_restore -U hotel_user -h localhost -d hotel_prod --clean --if-exists hotel_backup_YYYY-MM-DD.dump`
