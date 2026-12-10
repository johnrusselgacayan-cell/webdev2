# Week 15 Checkpoint

## Branch and cumulative work

The `week15` branch includes the updated Week 14 browser CRUD workflow and the existing INFOMAN1 Week 15 least-privilege work. It was merged without replacing either history. The Week 14 forms, API DTOs, error handling, transaction workflow, and documentation remain present.

## Authentication, authorization, and API contract

- Spring Security `7.1.1` (managed by Spring Boot `4.1.1`) protects the browser routes and API.
- `GET /api/auth/csrf` exposes a session-bound token; `POST /api/auth/login` verifies URL-encoded credentials plus CSRF; `GET /api/auth/me` returns only username and roles; `POST /api/auth/logout` invalidates the session and returns `204`.
- Anonymous API requests return JSON `401`; role failures return JSON `403`; missing/invalid CSRF is a distinguishable `403`.
- READER can read ToolShare/Task resources. MANAGER can read and mutate. Direct requests are enforced in the security filter chain, not just by hidden controls.
- Session cookie is `HttpOnly`, `SameSite=Lax`, and controlled by `SESSION_COOKIE_SECURE`; use `true` under HTTPS. CORS is not enabled for this same-origin design.
- Passwords are encoded with BCrypt before the test users are installed in the in-memory `UserDetailsService`. There is no public registration or role assignment payload.

See [`../../API.MD`](../../API.MD) for the updated endpoint contract and [`security_tests.md`](security_tests.md) for the scenario matrix.

## Local setup without committed credentials

In the local VS Code launch configuration or a private environment manager, configure:

- `DB_USERNAME` as the restricted `capstone_app` account and `DB_PASSWORD` as its local password.
- `APP_READER_USERNAME` and `APP_READER_PASSWORD`.
- `APP_MANAGER_USERNAME` and `APP_MANAGER_PASSWORD`.
- `SESSION_COOKIE_SECURE=false` only for local HTTP; set it to `true` for HTTPS.

Each application password must be 12–72 UTF-8 bytes. The application hashes passwords with BCrypt at startup and retains only encoded values in `UserDetails`. Do not put credentials in the repository, command-line arguments, screenshots, Postman exports, or chat. Users are local test accounts; changing them requires restarting the app. No public registration is exposed.

The MySQL user remains distinct from application roles and must not be `root`. Hibernate uses `validate`, so the app account does not create or alter schema. The INFOMAN1 account grants and evidence are in [`../../infoman1/week15/`](../../infoman1/week15/).

## Verification and outstanding items

Automated filter-chain tests cover anonymous access, successful/failed login, reader reads and denied writes, manager CSRF/no-CSRF writes, current-user redaction, logout invalidation, and browser-vs-API unauthenticated responses. JavaScript tests cover role-aware controls and CSRF-bearing same-origin requests. Results are in [`evidence/security-test-results.md`](evidence/security-test-results.md).

Live DevTools/browser session tests and database before/after checks were not run because the required local database environment variables are not configured in this session. The Final Project Handbook also redirects to the Moodle login page here. See [`known-defects.md`](known-defects.md) for the remaining verification gap.
