# Project memory

## Product intent & audience

- **InternConnect**: internship platform with two-sided audience — students (search, resume builder, dashboard, public feed) and recruiters/companies (dashboards, posting management), plus admin, subscriptions/pricing, notifications, and security pages.
- ~13 pages total: home, internship detail, auth screens (login/register/recovery), student & recruiter dashboards, public Space feed, resume builder, subscriptions/pricing, notifications, admin, security.
- Platform includes a backend with tests; mid-way through a full UI/UX transformation.

## Brand personality & voice

- Professional yet warm; trustworthy — trust signals ("verified companies," "secure payments") are core messaging.
- Blue accent; premium, polished tone rather than playful.

## Visual design & UX direction

- Full design system with light + dark themes via shared theme tokens; dark mode uses deep charcoal surfaces with tuned blue accents (avoid pure black).
- Theme persists between visits, defaults to `prefers-color-scheme`; sun/moon toggle in the shared sticky header.
- Shared patterns: hover-lift cards, animated slide-in toasts, frosted-blur sticky header, theme-aware tables/badges; homepage has dark "ink" hero with search panel and trust bar.
- Internship detail: two-column key-facts grid, amber deadline pill in sticky sidebar, "Ready to apply?" apply card.
- Password fields use an eye / crossed-eye visibility toggle with screen-reader labels and tooltips.
- Language switcher in the shared header supports 6 languages (English, Spanish, Hindi, Portuguese, Chinese, French); translation works via `data` translation keys on page text, and switching language re-renders the entire page (labels, placeholders, buttons, headings, dynamic messages) instantly.

## Decisions, constraints & rationale

- UI/UX overhaul is purely visual: no changes to routes, API calls, logins, or role permissions.
- Work saved via Bolt's Version History (recover via clock icon in header).
- Auth screens upgraded: sign-in page fully tagged for translation with dictionary strings in all 6 languages; show-password toggle rebuilt with eye icons; syntax checks pass. Remaining order: recovery screen, dashboards, Public Space feed, resume builder, subscriptions/notifications/admin/security pages, then final verification (syntax checks + backend tests).
- New pages/components should tag text with translation keys so the language switcher works everywhere.

## Open questions & assumptions

- Exact remaining page inventory for dashboards, feed, resume builder, and admin — confirm when reached.
- Other auth screens (recovery) and the rest of the app are not yet fully translation-tagged; tagging them is assumed desirable.
- Brand specs beyond the blue accent are inferred from prior work, not explicitly documented.
- Backend must be running for sign-in/registration to succeed; translation and password-visibility features work independently in preview.