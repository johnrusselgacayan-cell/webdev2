# Week 15 — Authentication and Authorization

## Permission matrix and ownership boundary

| Principal | Read ToolShare and Task APIs | Create/update/delete | Login/logout |
|---|---:|---:|---:|
| Anonymous | No (`401` for APIs) | No | Login and CSRF bootstrap only |
| `ROLE_READER` | Yes | No (`403`) | Yes |
| `ROLE_MANAGER` | Yes | Yes, with valid CSRF | Yes |

ToolShare records are shared community resources, not records owned by individual accounts. There is no per-user object ownership rule in this domain; a manager may administer the shared resources. Role enforcement is in Spring Security's request filter chain, independently of whether the browser hides manager controls. The Task API and legacy task pages are also protected.

Authentication establishes the session identity. Authorization checks that identity's assigned role against the requested operation. Hiding create/edit/delete controls is a usability feature, not an access boundary.

## Authentication and password handling

The project is on Spring Boot `4.1.1`; its dependency management selects Spring Security `7.1.1`. The security and test starters are version-managed by the Spring Boot parent. `SecurityConfiguration.passwordEncoder()` supplies `BCryptPasswordEncoder`, and the `UserDetailsService` encodes both configured test passwords before constructing the in-memory users. Passwords are never returned by `/api/auth/me`, logged, or accepted in a registration request.

No public account-registration endpoint exists. Local reader/manager test accounts are supplied through environment variables. Startup fails with a configuration message if either username/password pair is absent, the usernames collide, or a password is outside the 12–72 UTF-8-byte BCrypt range. The in-memory account store is suitable for the local test-account requirement; it is not a persistent identity store for a multi-instance production deployment.

The database account remains separate from application roles. `application.properties` requires `DB_USERNAME` and `DB_PASSWORD`; use the restricted `capstone_app` runtime account from [`../../infoman1/week15/access_control.sql`](../../infoman1/week15/access_control.sql), never MySQL `root`. Hibernate remains in `validate` mode; schema administration is separate.

## Session, cookie, CSRF, and CORS decisions

The app and API share an origin. Browser requests use `credentials: "same-origin"` and Spring Security's server-side `HttpSession`; the browser does not persist credentials or a session ID in local storage. Servlet session cookies are explicitly `HttpOnly` and `SameSite=Lax`. Local HTTP runs with `SESSION_COOKIE_SECURE=false`; set `SESSION_COOKIE_SECURE=true` when deployed behind HTTPS.

CSRF remains enabled with Spring Security's default session-backed token repository and request handler. The safe `GET /api/auth/csrf` endpoint exposes the current token's header name and token for the vanilla-JS client. The client keeps this value only in memory and sends the configured header on every unsafe request. Login itself is CSRF-protected. Authentication clears/rotates the token, so the login page fetches it again after successful login; logout also invalidates the session and expires the session cookie.

CORS is not authentication and is not configured. Same-origin serving avoids credentialed cross-origin cookie rules; it does not replace CSRF protection. If the deployment later separates origins, it must explicitly configure trusted origins and compatible credential/cookie policy rather than using wildcard credentialed CORS.

## Security configuration walkthrough

`SecurityConfiguration.securityFilterChain` is the request boundary:

- It explicitly retains CSRF protection.
- Public paths are limited to the login page/assets, login processing, and the safe CSRF bootstrap.
- `GET /api/auth/me` and logout require an authenticated session.
- Read-only `GET` routes under `/api/toolshare`, `/api/tasks`, and `/tasks` accept READER or MANAGER. The task creation form and all mutation verbs require MANAGER.
- The final `denyAll` prevents an unreviewed route from becoming public by omission.
- API requests use a JSON `401` entry point rather than redirecting `fetch` to HTML. Browser page requests redirect to `/login.html`.
- API access-denied handling distinguishes a `CsrfException` (`403`, missing/invalid token) from an authenticated role denial (`403`, insufficient role).
- The form login filter accepts URL-encoded credentials at `/api/auth/login` and returns JSON for both success and failure. Logout is a CSRF-protected POST to `/api/auth/logout`; it invalidates the session and deletes `JSESSIONID`.

The UI calls `/api/auth/me`, displays the current username/roles, hides manager-only forms and actions for READER, and handles expired sessions with a sign-in prompt. These controls do not authorize any request; the filter chain still rejects direct anonymous and read-only mutation requests.

## Interpreting the security tests

The MockMvc tests drive the Spring Security filter chain and distinguish anonymous `401`, authenticated role `403` with valid CSRF, missing-token `403`, successful manager mutation, successful login, invalid password, and session invalidation. The first run exposed an integration defect: the API entry point was also being selected for the dashboard, producing JSON `401` instead of a login-page redirect. The entry-point routing was corrected to choose by request path; regression tests now prove API `401` and browser `302` behavior separately.

Repository dependencies in these tests are mocks. A rejected mutation verifies that no repository save was invoked; a successful `201` verifies controller handling, not a MySQL commit. Live session-cookie and database-state evidence still requires the configured local runtime environment and is marked pending in [`checkpoint.md`](checkpoint.md).
