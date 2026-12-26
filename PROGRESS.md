# InternConnect — Production Release Handoff

> **Last updated:** 2026-12-26  
> **Release branch:** `release/autonomous-completion`  
> **Frontend:** https://internconnect-boroma.netlify.app  
> **Backend:** https://internconnect-api-qnqz.onrender.com  
> **Status:** Build and deployment checks passed. Core user journeys and third-party live transactions are not fully end-to-end verified; do not describe the system as fully production-validated until those tests are completed.

## 1. Verified release evidence

| Area | Result | Evidence / limitation |
|---|---|---|
| GitHub Actions | **PASSED** | Run 51950664831 on commit 7e89d0677912b4d463476fdf645b76e8e32c291f. Frontend JavaScript syntax job passed; Java 17 Maven tests and production Docker image build passed. |
| Netlify production | **READY** | Current production deploy 6b2fb91ff8b6ebf7435663b8 on `release/autonomous-completion`. |
| Render backend | **LIVE** | Deploy dep-dcnr60d9fdbs73erksog, commit 7d7a8d0f410496fd27304b851fc3b5fcbd7eab7b. |
| Backend/database startup | **PASSED** | Render logs show PostgreSQL connection, 9 migrations validated, schema version 8 up to date, Tomcat started on port 8080, and Spring Boot application started. |
| Neon migrations | **PASSED** | Applied migrations V3–V8 report success. |
| Netlify edge responses | **NO 4xx/5xx OBSERVED IN AVAILABLE WINDOW** | Last 24-hour query returned 200, 301 and 304 responses only. This does not prove every application route works. |
| Database data | **POPULATED, SMALL TEST DATASET** | 6 users, 5 companies, 1 internship, 1 application, 0 payments at the time checked. |
| CI coverage | **LIMITED** | CI proves syntax, Maven test suite and Docker image build. It is not browser E2E or full integration coverage. |

The latest frontend commit after the Render deploy changed only `frontend/pages/admin.html`; the backend deployment is therefore aligned with the backend source and does not require a redeploy for that frontend-only change.

## 2. Deployment configuration and operational notes

- Netlify production site: `internconnect-boroma`; production branch `release/autonomous-completion`.
- Render service: `internconnect-api-qnqz`; root directory `backend`; health check path `/actuator/health`; free plan, Singapore region, one instance.
- Render startup took approximately 191 seconds in the captured deploy logs. The free instance can sleep and cold-start; the frontend includes API retry handling for this.
- Flyway emitted a compatibility warning because the connected Neon database reports PostgreSQL 18.7 while the deployed Flyway version reports tested support only through PostgreSQL 16. Migrations nevertheless validated and completed successfully. Upgrade Flyway to a release supporting the database version before relying on that combination long-term.
- Never commit or paste production secrets. Confirm required environment-variable values only inside the hosting provider's secret manager.

## 3. Remaining release acceptance tests

These checks require authenticated browser interaction and/or real provider credentials. They have **not** been established by CI or deployment state:

1. Student registration, login, profile save and session refresh.
2. Recruiter registration, company profile save, internship create/edit/publish.
3. Student internship search, application submission and recruiter status update; confirm status is visible to student.
4. Admin internship approval/rejection and report moderation.
5. Public Space post, media upload, visibility, likes, comments and connection workflow.
6. Resume upload, private access authorization, save and PDF export.
7. Email OTP delivery and verification through the configured mail provider.
8. Cloudinary upload and retrieval.
9. Razorpay test-mode order, signature verification, webhook handling and payment history. Current database has zero payment rows; no live payment success is claimed.
10. Responsive desktop/mobile browser checks.

Do not use real payment mode for acceptance testing. Use Razorpay test mode and provider test credentials.

## 4. Known limitations and risks

- No comprehensive Playwright/browser E2E suite has been demonstrated.
- No full Spring Boot integration test suite has been demonstrated; the current CI test job is the repository's Maven test suite.
- The database contains only one internship and one application, so broad marketplace/recruiter workflows need test data.
- Multilingual coverage is partial: core UI strings are translated, while deeper page labels and validation messages may remain English.
- Admin refund initiation/tracking, company verification controls and Public Space settings editor were previously identified as incomplete; verify current scope before promising them.
- Trusted-device listing/revocation exists, but automatic trust opt-in may not be implemented.
- The process-local rate limiter is not distributed across multiple instances. Render currently runs one instance; use a shared limiter before scaling horizontally.
- Resume PDF Unicode font coverage needs validation for non-Latin names and content.
- Free-tier backend cold starts can materially delay the first request.

## 5. Submission guidance

The current source revision has passed CI and both hosting providers report successful production deployment. This supports a **deployed release candidate**, not a claim that every business workflow and payment/email/media integration has passed end-to-end acceptance.

Before public submission, complete the acceptance tests in Section 3, especially registration/login, internship application lifecycle, admin moderation, private resume access, email delivery, Cloudinary, and Razorpay test-mode verification. Record the date, environment, and outcome for each test.

