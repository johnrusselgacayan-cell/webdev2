# Automated Security Test Results

## Executed

| Command | Result |
|---|---|
| `.\mvnw.cmd -q -Dtest=!Webdev2ApplicationTests test` | 28 tests, 0 failures, 0 errors (security, CRUD, and workflow tests) |
| `.\mvnw.cmd -q -Dtest=SecurityAuthorizationTest test` | 10 tests, 0 failures, 0 errors |
| `node --test src\test\js\request.test.cjs` | 5 tests passed |
| `node --check src\main\resources\static\js\app.js` | Passed |
| `node --check src\main\resources\static\js\login.js` | Passed |
| `.\mvnw.cmd -q -DskipTests package` | Passed |

The security tests use a `@WebMvcTest` context with the Spring Security filter chain and runtime-generated test passwords. Protected controller repositories are Mockito mocks. Failed authorization tests verify that no save call occurs; authorized mutation tests verify the expected controller response. The logout test authenticates with the password filter, obtains a fresh CSRF token, logs out, checks session invalidation, and confirms a following protected request is denied.

The Node tests run the browser code with a stubbed DOM/fetch. They verify the reader hides manager forms, mutations include the CSRF header and same-origin credentials, `204` is handled without JSON parsing, and network failures remain recoverable.

## Full-suite limitation

An unfiltered `.\mvnw.cmd -q test` ran 29 tests: 28 passed and `Webdev2ApplicationTests.contextLoads` errored while opening its MySQL connection. This session has no configured database credentials; the datasource attempted to authenticate with the unresolved `${DB_USERNAME}` placeholder. Excluding only that database-dependent context smoke test passed all 28 controller, workflow, and security tests. This is an environment-blocked live persistence check, not a passed full-suite result.

## Not captured

No real session cookie, credential, or CSRF token is retained as evidence. No live MySQL row counts or visual-browser session screenshots were captured because the local database credentials are not configured. The exact live follow-up is listed in [`../security_tests.md`](../security_tests.md).
