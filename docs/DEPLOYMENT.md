# Deployment Guide — InternConnect

## Production Checklist
1. **Secrets & Config:**
   - Set a cryptographically strong `JWT_SECRET` (at least 48 random bytes).
   - Provide PostgreSQL credentials via environment variables (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`).
   - Enable TLS termination at your reverse proxy (Nginx / Caddy / Cloud Load Balancer).
   - Restrict `CORS_ALLOWED_ORIGINS` strictly to your production frontend origin(s).
2. **Razorpay:**
   - Configure live `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, and `RAZORPAY_WEBHOOK_SECRET`.
   - Point Razorpay webhook URL to `https://<api-domain>/api/v1/payments/webhook` subscribed to `payment.captured` and `payment.failed`.
3. **Email (SMTP):**
   - Set `MAIL_ENABLED=true`, `MAIL_FROM`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `SMTP_AUTH=true`, `SMTP_STARTTLS=true`.
4. **File Storage:**
   - Mount persistent storage at `UPLOAD_DIR` (or swap `FileStorageService` for an S3-compatible bucket with signed URLs).
5. **Security:**
   - Confirm `CHROME_OTP_ENABLED=true` and `MOBILE_WINDOW_ENFORCED=true`.
   - Verify `/actuator/health` is the only exposed actuator endpoint and `/swagger-ui.html` is restricted or disabled if desired in production.
6. **Build & Run:**
   ```bash
   cd backend
   mvn clean package -DskipTests
   java -jar target/internconnect-backend-1.0.0.jar
   ```
   Host `frontend/` on any static CDN or reverse proxy serving `index.html` and `pages/*.html`.

## Recovering from Flyway V5/V6 ownership errors

If Render reports PostgreSQL `must be owner of table users`, do not reset the database or delete Flyway history.

1. Create a Neon restore point or branch.
2. Run [`scripts/db/01-diagnose.sql`](../scripts/db/01-diagnose.sql) in the Neon SQL Editor. Record the current schema, object owners, migration versions, whether `users.must_change_password` exists, and any duplicate OPEN reports.
3. Compare the owning role with Render's `SPRING_DATASOURCE_USERNAME`.
4. If the application role should own the schema, edit `app_role` in [`scripts/db/02-transfer-ownership.sql`](../scripts/db/02-transfer-ownership.sql) to exactly match `SPRING_DATASOURCE_USERNAME`, then run it as a role authorized to transfer ownership. If PostgreSQL denies the role grant, use the current table-owner role as the Render datasource user instead, if that is permitted by your security policy.
5. Redeploy and inspect Flyway logs. Confirm V5 and V6 are applied and the health endpoint is UP.

The diagnostic script is read-only. The ownership script changes PostgreSQL ownership metadata; it does not change application rows, but it is a privileged operation and must only be run after a restore point. Do not run `flyway clean`, reset the database, or manually delete migration-history rows as a workaround.
