# Project memory

## Product intent & audience

- **InternConnect**: internship platform with two-sided audience — students (search/internships, resume builder, dashboard, public feed) and recruiters/companies (dashboards, posting management), plus admin, subscriptions/pricing, notifications, and security pages.
- ~13 pages total: home, internship detail, auth screens (login/register/recovery), student & recruiter dashboards, public Space feed, resume builder, subscriptions/pricing, notifications, admin, security.
- Platform includes a backend with tests; users may be mid-way through a full UI/UX transformation.

## Brand personality & voice

- Professional yet warm; trustworthy (trust signals like "verified companies," "secure payments" are core messaging).
- Brand accent is blue; premium, polished tone rather than playful.

## Visual design & UX direction

- Full design system with light + dark themes via shared theme tokens; all colors flow through the token system.
- Dark mode: deep charcoal surfaces with tuned blue accents — avoid pure black; light mode stays clean/professional.
- Theme choice persists between visits and defaults to device preference (prefers-color-scheme).
- Sun/moon theme toggle lives in the shared sticky header; applies instantly across all pages.
- Shared component patterns: cards lift on hover, toasts slide in with animation, frosted-blur sticky header, theme-aware table rows and badges.
- Homepage: premium dark "ink" hero with glowing brand-blue accents, eyebrow badge, two-field search panel with translucent inputs, popular-search links, trust bar (verified companies, transparent stipends, secure payments).
- Internship detail: two-column key-facts grid with icons (location, stipend, duration, start date, openings); application deadline shown as highlighted amber pill in sticky sidebar; apply card titled "Ready to apply?".
- Generous spacing rhythm and refined typography throughout.

## Decisions, constraints & rationale

- UI/UX overhaul is purely visual: no changes to routes, API calls, logins, or role permissions.
- Work is saved via Bolt's Version History (users can recover via clock icon in header).
- Auth screens (login/register/recovery) are next in the remaining order, followed by dashboards, Public Space feed, resume builder, subscriptions/notifications/admin/security pages, then final verification (syntax checks + backend tests).

## Open questions & assumptions

- Exact remaining page inventory for dashboards, feed, resume builder, and admin — to be confirmed when reached.
- Any additional brand color/typography specs beyond the blue accent are inferred from prior work, not explicitly documented.