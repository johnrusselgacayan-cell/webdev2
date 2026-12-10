# Week 17 Release UAT

## Release target and UAT state

Target branch: `week17`. Target environment: local packaged Spring Boot release using the disposable `toolshare_week17_release` database, with schema installed by the Week 17 SQL scripts and fictional READER/MANAGER accounts.

**Actual status: blocked/not executed.** The current environment has no DB or account environment variables. No remote deployment was available. Therefore there are no live browser, packaged-JAR startup, MySQL row-count, or restart-persistence results. The test checklist below records expected and actual state without marking unrun cases as passing.

| ID | Scenario | Expected verification | Actual outcome | Status |
|---|---|---|---|---|
| UAT-01 | Anonymous protection, valid login, role display | Anonymous API gets JSON `401`; login succeeds; `/api/auth/me` displays expected role; health endpoints respond safely. | MockMvc tests cover API auth, login, role, logout, and health behavior; packaged browser login was not run. | PARTIAL: automated API pass, live release UAT blocked. |
| UAT-02 | Authorized manager CRUD | Manager creates and edits a member/tool; HTTP response succeeds; reload and an independent SQL query confirm persisted fields. | Controller tests pass with mocks; no package/database/browser run or row check. | NOT EXECUTED. |
| UAT-03 | Read-only denial | Reader can list/detail but cannot mutate with valid CSRF; compare DB state before/after. | MockMvc verifies reader `403` with valid CSRF and no repository save; no live DB row comparison. | PARTIAL: API/security pass, DB check blocked. |
| UAT-04 | Borrowing report and Task filter/pagination | Verify borrowing view results and task completion filter/page metadata; compare one report row with SQL. | Task service/API tests pass with repository mocks; earlier INFOMAN1 SQL report evidence exists, but current packaged release/report query was not run. | NOT EXECUTED as release UAT. |
| UAT-05 | Atomic workflow success and failed rollback | Valid registration creates both rows; invalid certification returns safe `409`; independent queries show both row counts return to before-state after failure. | API regression confirms safe `409` for a mocked exception. Gated MySQL commit/rollback tests are skipped; no live counts. | PARTIAL: response test pass, transaction UAT blocked. |
| UAT-06 | Logout, packaged restart, persistence | Logout invalidates session; restart packaged process; previously committed CRUD/task rows remain and reads still enforce role. | MockMvc logout test passes; packaged process/restart and persistence were not attempted. | PARTIAL: session test pass, release persistence blocked. |

## UAT execution steps when environment is ready

Follow [`setup.md`](setup.md) from a clean checkout, then:

1. Build with `.\mvnw.cmd clean verify` and note the actual JAR path.
2. Start the packaged JAR with the `prod` profile and dedicated runtime account.
3. Run UAT-01 through UAT-06 in a browser; record the exact HTTP code and UI result.
4. For UAT-02, UAT-03, and UAT-05, query only the relevant IDs from the disposable schema using a separate read-only verification session.
5. Stop and restart the packaged JAR; repeat reads for UAT-06.
6. Capture evidence with test identities and fabricated records only. Redact passwords, cookies, CSRF values, and personal data.

No values should be copied from this checklist into a production database. The SQL demo seed is intended for a verified empty disposable schema only.
