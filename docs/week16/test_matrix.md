# Week 16 Test Matrix

Test run date: 2026-12-10. The results are from the cumulative `week16` worktree after merging the pushed Week 15 commit. Test counts and missing live evidence are recorded in [`test_report.md`](test_report.md).

## Service/business tests

| Requirement | Test | Expected | Actual | Evidence |
|---|---|---|---|---|
| Registration creates both rows in order | `MemberCertificationServiceTest.registersMemberBeforeCreatingCertificationLink` | Member insert precedes member-certification insert with supplied IDs/dates. | PASS; both ordered JDBC calls verified using a mock. | Surefire `MemberCertificationServiceTest`; does not prove SQL. |
| Second write failure is propagated | `MemberCertificationServiceTest.propagatesCertificationConstraintFailureAfterMemberInsert` | Failure escapes so the Spring transaction can roll back. | PASS; exception propagated after both calls were attempted. | Surefire service test; rollback proof is in MySQL test, currently skipped. |
| First write failure stops the workflow | `MemberCertificationServiceTest.doesNotAttemptCertificationLinkWhenMemberInsertFails` | Association insert is not attempted. | PASS; only the member insert was invoked. | Surefire service test. |

## API and security tests

| Requirement | Test | Expected | Actual | Evidence |
|---|---|---|---|---|
| Anonymous protected request denied | `SecurityAuthorizationTest.anonymousProtectedApiReadReturnsJson401` | JSON `401`. | PASS. | MockMvc; full filter chain. |
| Reader role can read | `SecurityAuthorizationTest.readerCanReadMembers` | `200`. | PASS. | MockMvc with READER; real authorization filters. |
| Reader cannot mutate with valid CSRF | `SecurityAuthorizationTest.readerCannotMutateEvenWithValidCsrf` | `403`; no repository save. | PASS. | MockMvc; distinguishes role denial from CSRF. |
| Manager mutation requires CSRF | `SecurityAuthorizationTest.managerMutationWithoutCsrfReturnsSpecific403` | `403` with CSRF-specific message. | PASS. | MockMvc. |
| Manager mutation succeeds | `SecurityAuthorizationTest.managerCanCreateMemberWithValidCsrf` | `201`. | PASS. | MockMvc, manager identity, valid CSRF. |
| Invalid form is rejected | `SecurityAuthorizationTest.invalidMemberPayloadReturnsFieldValidation400` | `400` with field errors. | PASS. | MockMvc, valid CSRF. |
| Missing record is observable | `SecurityAuthorizationTest.missingMemberReadReturnsJson404` | `404`. | PASS; this endpoint's not-found body is empty. | MockMvc. |
| Invalid related record is safely translated | `SecurityAuthorizationTest.registrationConstraintFailureReturnsSanitizedConflict` | `409`; no raw database exception detail. | PASS with a mocked service exception. | MockMvc, manager identity and valid CSRF; MySQL rollback is a separate test. |
| Valid and invalid login handled | `validLoginCreatesAnAuthenticatedSession`, `invalidPasswordReturns401WithoutRedirectingToHtml` | `200` and `401` JSON respectively. | PASS. | MockMvc login filter tests. |
| Logout invalidates session | `logoutInvalidatesTheAuthenticatedSession` | Logout `204`, subsequent protected request `401`. | PASS. | MockMvc with fresh CSRF token. |

The suite also includes ToolShare controller tests for create/update/delete, duplicate IDs, foreign-location validation, and delete restrictions; see `ToolShareControllerTest` (16 tests) and `MemberCertificationControllerTest` (2 tests).

## MySQL integration cases

Both tests call the actual Spring-managed `@Transactional` service, do not wrap the test in `@Transactional`, and inspect state after the service boundary. The class verifies that its connected schema is exactly `toolshare_week16_test`.

| Requirement | Test | Expected | Actual | Evidence |
|---|---|---|---|---|
| Multi-record commit | `MemberCertificationMySqlIntegrationTest.commitsMemberAndCertificationLinkAfterServiceTransactionReturns` | Member and certification link both exist after return. | NOT EXECUTED; skipped because `WEEK16_MYSQL_IT` and dedicated DB credentials were not configured. | Source test is committed; prior SQL-only INFOMAN1 results are in [`../../infoman1/week16/evidence/`](../../infoman1/week16/evidence/), not a substitute for this test. |
| Failure after first write rolls back | `MemberCertificationMySqlIntegrationTest.rollsBackMemberWhenCertificationForeignKeyFailsAfterFirstWrite` | Invalid certification FK fails; both member and link counts are zero afterward. | NOT EXECUTED; skipped for the same environment reason. | Source test is committed; no current Week 16 Spring/MySQL transaction proof captured. |

## Browser acceptance cases

No live application/browser session was available: the configured MySQL account was not present in the environment, and an explicit read-only connection attempt as `capstone_app` without a password was denied. The 5 passing Node tests exercise request/UI helpers with stubs; they are not counted as browser acceptance cases. The following acceptance cases remain **NOT EXECUTED** and are not represented as passes.

| ID | Case | Expected | Actual | Evidence/status |
|---|---|---|---|---|
| B-01 | Manager signs in, sees manager identity, then logs out. | Login succeeds; logout returns to sign-in and invalidates access. | Not run in browser. | BLOCKED: live app/database session unavailable. |
| B-02 | Reader opens member list and detail. | Read succeeds; mutation controls are not offered. | Not run in browser. | BLOCKED. |
| B-03 | Manager creates a member and reloads the list. | `201`; row remains after reload. | Not run in browser. | BLOCKED. |
| B-04 | Manager edits a member with complete PUT representation and reloads. | `200`; all changed values persist. | Not run in browser. | BLOCKED. |
| B-05 | Manager creates a tool using a location loaded from the API, then reloads. | `201`; selected relationship and tool persist. | Not run in browser. | BLOCKED. |
| B-06 | Submit invalid/duplicate member or tool data. | `400` field feedback or `409` conflict; entered values remain correctable. | Not run in browser. | BLOCKED. |
| B-07 | Confirm a delete for an unreferenced record and attempt deleting one with history. | Successful `204` persists; referenced delete is rejected with a helpful conflict. | Not run in browser. | BLOCKED. |
| B-08 | Use a reader session to attempt mutation, then exercise expired-session handling. | API rejects with `403`; expired session gives sign-in recovery rather than a JSON parse error. | Not run in browser. | BLOCKED. |
| B-09 | Submit the member-certification workflow with valid and invalid certification IDs; reload/query the result. | Success creates both rows; failed second write leaves neither; API reports safe conflict. | Not run in browser. | BLOCKED; must pair browser result with the MySQL integration test. |

Keyboard navigation and a narrow viewport also remain to be checked during the live browser pass. Record redacted screenshots or a screen recording only after execution; never capture credentials, cookies, or CSRF tokens.
