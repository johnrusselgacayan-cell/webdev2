# Week 16 Test Report

## Run metadata

- Date: 2026-12-10
- Branch/worktree: `week16`, `C:\Users\Nitro V15\Documents\webdev2`
- Runtime observed: Java 24.0.2; project compiler target remains Java 17
- Database: MySQL is listening locally, but no dedicated test username/password were configured in this session
- Test database policy: only `toolshare_week16_test` is accepted by the integration-test URL guard

## Executed commands and results

| Command | Result |
|---|---|
| `.\mvnw.cmd -q test` | 37 tests discovered: 34 passed, 0 failed, 0 errors, 3 skipped |
| `.\mvnw.cmd -q -DskipTests package` | Passed |
| `node --test src\test\js\request.test.cjs` | 5 passed, 0 failed |
| `node --check src\main\resources\static\js\app.js` | Passed |
| `node --check src\main\resources\static\js\login.js` | Passed |
| `git diff --check` and `git diff --cached --check` | Passed before commit |

The three skips are explicit and correspond to the DB-dependent Spring context smoke test and the two real MySQL transaction cases. The test classes are gated by `WEEK16_MYSQL_IT=true`; no application startup or database mutation was attempted by those skipped cases. The required test environment variable names and dedicated URL are listed in [`test-environment.example`](test-environment.example); no values or credentials are committed.

The 34 passing Maven tests comprise 3 service tests, 18 controller tests, and 13 Spring MVC/security tests. API/security tests keep the real security filter chain and use valid CSRF tokens where authorization is being checked. Repository/service calls are mocked at those layers.

## MySQL state and browser report

No MySQL commit or rollback pre/post counts were produced by this run because the dedicated account credentials were unavailable. A read-only connection attempt as `capstone_app` without a password was rejected; no other account, including `root`, was tried. Thus the current actual before/after state for both transaction integration scenarios is **NOT MEASURED**.

No live browser acceptance cases were run. The nine cases and their blocked status are listed in [`test_matrix.md`](test_matrix.md). Passing Node helper tests do not count as browser UAT or proof of persisted state.

The INFOMAN1 Week 16 checkpoint contains earlier SQL/schema/report evidence and reports a rollback state. It is cross-referenced as supplementary course evidence, not claimed as execution of the new Spring integration tests.

## Regression summary

- Week 14 CRUD controller tests and member-certification workflow controller tests pass.
- Week 15 authentication, authorization, CSRF, login/logout, and client-helper tests pass.
- Added API regression coverage verifies missing member `404`, validation `400`, and safe constraint-conflict `409`.
- Full automated Maven run has no failures, but is not fully green because three database-dependent tests were skipped.
- Release acceptance remains incomplete until the gated MySQL tests and browser UAT are run against the dedicated test database.
