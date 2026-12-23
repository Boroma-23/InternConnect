# InternConnect production readiness and deployment

## Current architecture
- Frontend: static HTML/CSS/JavaScript, deployed separately on Vercel.
- Backend: Java 17 / Spring Boot 3.3.5, Docker image in `backend/Dockerfile`.
- Database: PostgreSQL on Neon; Flyway migrations live in `backend/src/main/resources/db/migration`.
- Payment provider: Razorpay. Keep Test Mode credentials until end-to-end test verification.
- Email: SMTP-compatible configuration; Resend SMTP can be used after sender-domain verification.
- File storage: current implementation writes to local disk. This is not durable on an ephemeral container and must be backed by a persistent disk or replaced with an object-storage adapter before production media uploads are enabled.

## Render configuration
A Render Blueprint is provided at repository root in `render.yaml`. Review it before applying. Set the database connection values, CORS origin, sender address and provider secrets in Render's environment dashboard. Never commit real credentials.

The provided free-tier blueprint uses ephemeral storage. Do not accept production uploads until a persistent disk or object-storage adapter has been configured. A successful container deployment alone does not make file uploads production-safe.

For the first administrator, set `BOOTSTRAP_ADMIN_EMAIL` and a strong one-time `BOOTSTRAP_ADMIN_PASSWORD` in the provider dashboard before first startup. After confirming the administrator can sign in, remove both variables from the service environment and rotate the password through the application. The bootstrap runner creates an admin only when no admin exists.

## Neon database
1. Create/confirm the production database and obtain its pooled or direct connection details from Neon.
2. Configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as Render secrets.
3. Review all Flyway SQL migrations before first startup. The app uses `ddl-auto: validate`; Flyway is responsible for schema creation.
4. Take a Neon restore point/branch before production migration. Verify the schema and seed rows after migration.
5. Do not run migrations against production until the target branch/database is explicitly confirmed.

## Email
Set `MAIL_ENABLED=true` only after a verified sender is configured. For Resend SMTP use host `smtp.resend.com`, port 465, username `resend`, and the API key as SMTP password. Set `MAIL_FROM` to a verified sender address. The application must not be considered OTP-ready while mail delivery is disabled.

## Razorpay
Order creation is restricted in application code to 05:00–11:45 Asia/Kolkata; webhook delivery and verification remain available outside that window. Use Test Mode keys initially. Configure a webhook URL ending in `/api/v1/payments/webhook` and subscribe to `payment.captured` and `payment.failed`. Store the webhook secret separately from the API key secret. Verify order amount/currency, payment signature and captured status in test transactions before considering live mode. Do not enable live payments without explicit account-owner approval and KYC.

## Security checklist
- Generate a unique JWT secret (at least 32 random bytes) and store it only in provider secrets.
- Restrict CORS to the exact deployed Vercel origin(s).
- Enable HTTPS; do not trust client-supplied IP forwarding headers unless the proxy is configured.
- Configure mail delivery before enabling OTP-dependent flows.
- Configure durable private file storage and authorization before accepting resumes.
- Verify database backups/restore, rate limiting, session revocation, OTP delivery and webhook idempotency.
- Run browser end-to-end tests for student, recruiter and admin roles before public launch.

## Known external dependencies / launch gates
The source code can be built and unit-tested without provider accounts, but real email, Razorpay transactions, public hosting, custom domain verification and durable media storage cannot be verified without the corresponding owner-controlled configuration. Do not advertise these as operational until tested against the real provider.

## Client address handling (rate limiting and audit logs)

`RateLimitFilter`, login history and audit entries resolve the caller address through `ClientIpResolver`.

- Production sits behind Render's proxy, so `getRemoteAddr()` returns the proxy address for every request. Trusting `X-Forwarded-For` (the default via `app.network.trust-forwarded-for`) is what keeps per-client rate limiting meaningful.
- The proxy must overwrite `X-Forwarded-For` with the real peer address. Never leave this enabled when the backend port is reachable directly by clients, because a caller could then choose its own rate-limit bucket.
- Set `TRUST_FORWARDED_FOR=false` to fall back to the socket address. CORS preflight (`OPTIONS`) requests are never rate limited.
