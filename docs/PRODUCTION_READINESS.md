# InternConnect production readiness and deployment

## Current architecture
- Frontend: static HTML/CSS/JavaScript on Vercel.
- Backend: Java 17 / Spring Boot 3.3.5, Docker image in `backend/Dockerfile`.
- Database: PostgreSQL on Neon; Flyway migrations live in `backend/src/main/resources/db/migration`.
- Payments: Razorpay integration is present; keep Test Mode until order, signature, webhook and refund/support workflows are verified.
- Email: the current release supports Brevo's HTTPS transactional email API. This avoids SMTP egress restrictions on Render Free. OTP is not production-verified until a real delivery and verification flow succeeds.
- File storage: Cloudinary-backed durable object storage is implemented behind the existing storage service. Public media uses Cloudinary CDN URLs; private resumes are uploaded as authenticated raw assets and only redirected to after the existing student/recruiter/admin ownership check. Local disk remains the development fallback when Cloudinary credentials are absent. Render must have all three Cloudinary variables configured before uploads are durable.

## Deployment state and known gates
The service has previously started on Render, connected to Neon, and validated the existing Flyway schema. That verifies startup only; it does not establish full production readiness or successful end-to-end user journeys.

The free-tier Render service has ephemeral storage. The Cloudinary adapter removes the dependency on Render disk once configured. Until a real upload/download test is completed on the deployed service, treat durable media as pending verification.

## Render configuration
Set all secrets in the Render environment dashboard, never in Git:
- `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET` (at least 32 random bytes), `OTP_PEPPER` (independent random secret)
- `CORS_ALLOWED_ORIGINS` (exact Vercel production origin; add preview origins only if required)
- `MAIL_PROVIDER=brevo`, `BREVO_API_KEY`, `MAIL_FROM` (verified Brevo sender), `APP_PUBLIC_URL`
- `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET` (required for durable media; keep all three as Render secrets)
- Razorpay test credentials and webhook secret until sandbox tests pass

Keep `MAIL_ALLOW_UNSENT_OTP=false`. The backend should fail the OTP operation if the provider rejects the delivery, rather than silently accepting an undelivered code.

## Neon database
1. Confirm the exact Neon project/branch used by Render.
2. Review migrations and create a Neon restore point/branch before schema changes.
3. Confirm schema version and seed data after deployment.
4. Verify backup/restore procedure. Do not run destructive SQL against the production branch.

## Email
Use Brevo's HTTPS API provider (`MAIL_PROVIDER=brevo`) on Render Free; SMTP ports are not a viable dependency on that host. Verify the sender identity in Brevo and run a real request/recovery OTP test against an account you control. Check delivery status and spam placement. Test recipient eligibility before relying on evaluator addresses.

## Payments
Use Razorpay Test Mode first. Configure the webhook URL ending in `/api/v1/payments/webhook`; subscribe to `payment.captured` and `payment.failed`. Verify amount/currency, signature, captured status, duplicate webhook handling and subscription activation/expiry with sandbox transactions. Do not enable live mode without account-owner approval and completed KYC.

## Security checklist
- JWT secret and OTP pepper are independent high-entropy secrets stored only in provider secret settings.
- CORS is restricted to exact deployed origins.
- HTTPS is enabled; proxy forwarding trust matches Render's proxy behavior.
- Spring Boot's generated in-memory development user is disabled; authentication uses the application's JWT/session flow.
- Auth endpoints, role checks, session revocation, OTP expiry/attempt limits and rate limits are tested.
- Private resume access is owner/recruiter/admin authorized; public media folders are explicitly allow-listed.
- Upload type/size validation is enforced; Cloudinary stores public media and authenticated private resumes. Add malware scanning before accepting untrusted documents at scale.
- Admin bootstrap credentials are one-time only and removed/rotated after initial setup.
- Database backup/restore and browser E2E flows are verified.

## Remaining launch gates
A successful container deployment and green CI do not verify the complete application. Before calling the service production-ready, run browser E2E tests for student, recruiter and admin journeys; verify OTP delivery; test Razorpay sandbox/webhooks; verify Cloudinary public uploads, authenticated resume upload and authorized/unauthorized resume retrieval; and inspect production logs/alerts. External-provider credentials and owner-controlled account verification cannot be completed by code changes alone.

## Client address, rate limiting and auth endpoint exposure
- `ClientIpResolver` resolves caller addresses for rate limiting, audit logs and login history. Render's first `X-Forwarded-For` entry is treated as the client address; change the position only if the proxy topology changes.
- `RateLimitFilter` applies per-client limits and platform ceilings; CORS preflight is excluded.
- Only the seven pre-session auth endpoints are public. Password change and other auth routes require a session.
- CI should run on pushes to the deployed release branch as well as pull requests, so a deployed branch tip cannot remain unchecked.
