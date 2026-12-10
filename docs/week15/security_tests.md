# Week 15 Security Test Matrix

The automated HTTP cases use MockMvc through the configured Spring Security filter chain. Runtime test passwords are generated per test run and are not printed or committed. Repository/service dependencies are mocked, so the table records actual HTTP statuses and attempted persistence calls, not live MySQL row contents.

| # | Identity / role | Request and CSRF context | Actual result | UI / data result |
|---:|---|---|---|---|
| 1 | Anonymous | `GET /api/toolshare/members`; safe read, no CSRF needed | `401` JSON | API does not redirect to HTML; no repository read |
| 2 | Anonymous | `GET /`; browser document request | `302` to `/login.html`; login page `200` | Public sign-in form is served |
| 3 | Manager test account | `POST /api/auth/login`, correct password and valid CSRF | `200` JSON; `/api/auth/me` returns `200` | Authenticated session established |
| 4 | Manager test account | `POST /api/auth/login`, invalid password and valid CSRF | `401` JSON | Generic invalid-credentials message; no HTML login response |
| 5 | Reader test account (`ROLE_READER`) | `GET /api/toolshare/members` | `200` | Read allowed; the browser identifies READER and hides mutation forms |
| 6 | Reader test account (`ROLE_READER`) | `POST /api/toolshare/members` with valid CSRF | `403` role denial | `MemberRepository.save` was not called |
| 7 | Manager test account (`ROLE_MANAGER`) | `POST /api/toolshare/members` without CSRF | `403` CSRF-specific error | `MemberRepository.save` was not called |
| 8 | Manager test account (`ROLE_MANAGER`) | `POST /api/toolshare/members` with valid CSRF | `201` | Authorized request reached controller; repository mock returned the representation |
| 9 | Reader test account (`ROLE_READER`) | `GET /api/auth/me` | `200` | Username and role returned; no password/hash fields |
| 10 | Manager test account, then anonymous | `POST /api/auth/logout` with fresh CSRF after login, then protected GET | Logout `204`; next GET `401` | Session invalidated and `JSESSIONID` expired |

The Java test class also verifies generated BCrypt-backed credentials through a real username/password filter login and a distinct 403 response for role denial versus CSRF denial. The Node browser-helper tests verify same-origin credentials, CSRF header use, reader-only UI hiding, network recovery messaging, and safe empty-204 handling.

## Live verification not performed

This session did not have `DB_USERNAME` or `DB_PASSWORD` configured, so tests did not start the full application against MySQL, inspect rows after denials, or exercise the browser with a real session cookie. Do not treat mocked-repository assertions as database evidence. To complete live evidence, run the app with `capstone_app`, repeat the 8 direct-request scenarios in DevTools/Postman, and query a representative row before/after a denied mutation. Record the identity/role, request, valid CSRF context, exact response, UI state, and row counts under `evidence/`. Never capture session cookies, CSRF values, or passwords.
