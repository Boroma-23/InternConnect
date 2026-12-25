# InternConnect Deployment Guide

## Architecture
- Frontend: static HTML, CSS and JavaScript in \`frontend/\`, deployed to Vercel.
- Backend: Java 17 / Spring Boot 3.3.5, containerized from \`backend/Dockerfile\`, deployed to Render.
- Database: PostgreSQL on Neon, migrated with Flyway.
- Transactional email: Brevo or Resend HTTPS API; SMTP remains available where outbound SMTP is supported.
- Media and private resume storage: Cloudinary when all three Cloudinary credentials are configured. Local storage is a development fallback and is ephemeral on Render Free.
- Payments: Razorpay. Keep Test Mode until sandbox end-to-end verification is complete.

## Render backend environment
Configure these values in the Render service environment dashboard. Never commit real credentials.

### Required core configuration
- \`SPRING_DATASOURCE_URL\`, \`SPRING_DATASOURCE_USERNAME\`, \`SPRING_DATASOURCE_PASSWORD\`
- \`JWT_SECRET\`: generate at least 48 random bytes.
- \`OTP_PEPPER\`: generate a separate high-entropy secret; do not reuse the JWT secret.
- \`CORS_ALLOWED_ORIGINS\`: exact Vercel production origin, without a trailing slash. Add preview origins only when needed.
- \`APP_PUBLIC_URL\`: public frontend origin used in email links.

### Transactional email
Choose one provider:
- Recommended for Render Free: \`MAIL_PROVIDER=brevo\` and \`BREVO_API_KEY\`.
- Alternative: \`MAIL_PROVIDER=resend\` and \`RESEND_API_KEY\`.
- Or SMTP: \`MAIL_PROVIDER=smtp\` plus \`SMTP_HOST\`, \`SMTP_PORT\`, \`SMTP_USERNAME\`, \`SMTP_PASSWORD\`, \`SMTP_AUTH\`, and \`SMTP_STARTTLS\`.

For all providers set \`MAIL_FROM\` to a verified sender identity, and optionally set \`MAIL_FROM_NAME\` and \`MAIL_REPLY_TO\`. Keep \`MAIL_ALLOW_UNSENT_OTP=false\`. A real OTP delivery and verification test is a launch gate; a green build does not prove deliverability.

### Durable media
Set all three values:
- \`CLOUDINARY_CLOUD_NAME\`
- \`CLOUDINARY_API_KEY\`
- \`CLOUDINARY_API_SECRET\`

All three are required to activate Cloudinary storage. Public media is served from Cloudinary CDN URLs. Private resumes are stored as authenticated assets and returned only after the application's ownership/role check. Without Cloudinary credentials the app falls back to local disk; that is not durable on Render Free.

### Security and rate limiting
- Render's forwarded client address is read from the first \`X-Forwarded-For\` entry by default. Keep \`TRUST_FORWARDED_FOR=true\`, \`FORWARDED_FOR_HEADER=X-Forwarded-For\`, and \`FORWARDED_FOR_POSITION=first\` for the documented Render proxy topology.
- If the proxy topology changes, verify whether it overwrites or only appends the header before changing the position. Never trust a client-controlled header when the backend can be reached directly.
- Optional rate-limit overrides: \`RATE_LIMIT_AUTH_PER_MIN\`, \`RATE_LIMIT_GENERAL_PER_MIN\`, \`RATE_LIMIT_AUTH_GLOBAL_PER_MIN\`, and \`RATE_LIMIT_GENERAL_GLOBAL_PER_MIN\`.
- Keep \`CHROME_OTP_ENABLED=true\` and \`MOBILE_WINDOW_ENFORCED=true\` unless the product owner explicitly changes those policies.

### Razorpay
Configure \`RAZORPAY_MODE=test\`, \`RAZORPAY_KEY_ID\`, \`RAZORPAY_KEY_SECRET\`, and \`RAZORPAY_WEBHOOK_SECRET\` with sandbox credentials. Set the webhook URL to:
\`https://<api-domain>/api/v1/payments/webhook\`

Subscribe to \`payment.captured\` and \`payment.failed\`. Verify order amount/currency, signature validation, duplicate webhook handling, payment status, subscription activation/expiry, and failure/refund support with sandbox transactions. Do not switch to live credentials without account-owner approval and completed Razorpay KYC.

## Neon database
1. Confirm the exact Neon project and branch used by Render.
2. Create a restore point or branch before schema changes.
3. Confirm the Flyway migration version and seed data after deployment.
4. Verify the backup and restore procedure. Never run destructive SQL against the production branch without an approved recovery plan.

If Render reports PostgreSQL ownership errors during Flyway migration, do not reset the database or delete Flyway history. Create a Neon restore point, run the read-only diagnostic script at \`scripts/db/01-diagnose.sql\`, compare object owners with \`SPRING_DATASOURCE_USERNAME\`, and only then consider the privileged ownership script at \`scripts/db/02-transfer-ownership.sql\`. Do not run \`flyway clean\`.

## Deploy sequence
1. Merge only after GitHub Actions passes backend tests, frontend JavaScript/inline-script syntax checks, and the production Docker build.
2. Deploy the backend to Render and verify \`/actuator/health\`.
3. Deploy \`frontend/\` to Vercel and set the exact frontend origin in Render's \`CORS_ALLOWED_ORIGINS\`.
4. Verify the frontend can load public internship data and that authenticated student, recruiter and admin API calls work.
5. Run real OTP delivery and password-recovery tests using an account you control.
6. Test Cloudinary public media upload, private resume upload, authorized download and unauthorized download rejection.
7. Run Razorpay sandbox order, signature, webhook, duplicate-event and subscription lifecycle tests.
8. Review Render logs and Vercel deployment logs; verify no secrets or OTP contents are logged.

## Rollback
- For frontend regressions, promote the previous known-good Vercel deployment.
- For backend regressions, roll back to the previous successful Render deployment.
- Do not roll back database migrations by deleting Flyway history. Use a forward fix or a restore-point recovery plan reviewed against the actual migration state.

## Production readiness
CI success and service health establish build/startup confidence only. Production readiness additionally requires browser E2E coverage for student, recruiter and admin journeys, real provider verification for email and Cloudinary, Razorpay sandbox validation, backup/restore verification, and production monitoring. Do not mark these external checks complete until they have actually been run.
