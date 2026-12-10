# Week 16 Checkpoint — Release Candidate

## Cumulative branch

`week16` includes the previous Week 14 CRUD and atomic member-certification workflow, Week 15 session authentication/authorization, and the existing INFOMAN1 Week 16 database materials. The updated Week 15 commit was merged into this branch so the secured UI and API are retained. The existing `midterm/` and Postman midterm collection directories in the worktree were left untouched and are not part of this Week 16 change.

## Automated coverage

- 3 service/business workflow tests.
- 18 controller tests for member/tool CRUD and registration behavior.
- 13 MockMvc API/security tests with Spring Security filters active.
- 2 dedicated MySQL service-transaction integration tests, gated by `WEEK16_MYSQL_IT=true` and a URL guard requiring `toolshare_week16_test`.
- Maven currently discovers 37 tests: 34 pass and 3 are skipped when the dedicated database environment is unavailable.
- 5 Node helper tests pass; these do not count as real-browser acceptance cases.

See [`test_matrix.md`](test_matrix.md) and [`test_report.md`](test_report.md) for requirement mapping and results.

## Safe test database setup

Provision the schema and seed rows in the disposable `toolshare_week16_test` database using the existing INFOMAN1 artifacts. Set the following in a private local environment or VS Code launch configuration; do not share or commit values:

- `WEEK16_MYSQL_IT=true`
- `WEEK16_TEST_DB_URL=jdbc:mysql://127.0.0.1:3306/toolshare_week16_test`
- `WEEK16_TEST_DB_USERNAME` and `WEEK16_TEST_DB_PASSWORD` for a restricted user scoped to this disposable DB
- `APP_READER_USERNAME`, `APP_READER_PASSWORD`, `APP_MANAGER_USERNAME`, `APP_MANAGER_PASSWORD` for starting the app for browser UAT
- `DB_NAME=toolshare_week16_test`, `DB_USERNAME`, and `DB_PASSWORD` for a local application/browser run

Never use MySQL root or a live/personal database for test execution. Check the selected database and grants before enabling tests. `Week16MySqlTestSupport` fails fast unless the configured integration URL points to the exact test DB. The tests only create unique rows and delete those exact test rows; they do not drop databases or reset all tables.

## Actual completion state

The service/API/security suite, package build, and frontend helper checks pass. The real MySQL test cases and all browser cases remain unexecuted because this session has no dedicated DB credentials. No actual transaction pre/post counts or browser persistence evidence are claimed. Prior INFOMAN1 database evidence is cross-referenced at [`../../infoman1/week16/`](../../infoman1/week16/), not duplicated or presented as Spring integration evidence.

The API error-handling defect documented in [`defects.md`](defects.md) now has a sanitized `409` API regression test. The complete acceptance checklist is not yet signed off until live MySQL and browser runs are recorded.
