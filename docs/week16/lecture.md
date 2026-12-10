# Week 16 — Testing the Feature-Complete Candidate

## Test layers and what they prove

The application targets Spring Boot `4.1.1` and Java 17. Existing Maven-managed Spring test starters provide JUnit Jupiter, Mockito, MockMvc, and Spring Security test support; no test framework version was added or upgraded.

| Layer | Tests in this branch | What the result proves | What it does not prove |
|---|---|---|---|
| Service unit | `MemberCertificationServiceTest` (3) | The registration service issues the two writes in order, and does not hide a failure in either write. | The mocked `JdbcTemplate` does not prove SQL, a foreign key, or rollback. |
| API/security | `SecurityAuthorizationTest` (13), controller tests (18) | Spring request binding, validation, JSON/status handling, role checks, valid/missing CSRF, login/logout, and controller behavior. Security tests retain the real Spring Security filters. | Mocked repositories/services do not prove MySQL persistence. |
| MySQL integration | `MemberCertificationMySqlIntegrationTest` (2) | When enabled, the actual Spring-proxied service writes and verifies rows against the dedicated MySQL schema. | Not executed in this session because the test DB credentials were unavailable. |
| Browser acceptance | 9 cases in `test_matrix.md` | Intended end-to-end flows and observable outcomes. | The cases were not executed in a real browser in this session; Node helper tests are not browser acceptance evidence. |

## Transaction test boundary and false-positive risk

`MemberCertificationService.registerMemberWithCertification` is Spring-managed and annotated `@Transactional`. A common false-positive rollback test adds `@Transactional` to the test method, invokes the service, and observes empty state while the test framework rolls back its outer transaction. That does not prove the service transaction itself rolled back.

The MySQL integration tests therefore do not use a test-level transaction. They call the injected service proxy, let the method return or throw, and then query with `JdbcTemplate` after that boundary. The test explicitly checks that no transaction is active before the invocation and verifies `SELECT DATABASE()` is exactly `toolshare_week16_test`. A constraint failure on the second insert must leave neither the member row nor its link row. These tests are conditionally enabled only with `WEEK16_MYSQL_IT=true` and separate test-DB variables; both were skipped here.

## Diagnosed API defect and retest

The earlier Week 16 database checkpoint recorded an invalid certification reference returning HTTP 500 even though MySQL rolled back the first insert. That is an API error-contract defect: a client-caused foreign-key conflict should not surface as an unexpected server failure or expose database details.

The cumulative API has a `DataIntegrityViolationException` handler that returns a safe `409` response. Week 16 adds `registrationConstraintFailureReturnsSanitizedConflict`, a manager-authenticated MockMvc regression test with valid CSRF. It confirms the status and message and asserts the database exception detail is not returned. This verifies error translation at the API boundary, but does not replace the skipped MySQL rollback case. No second confirmed defect was observed; remaining coverage limitations are recorded as risks, not invented defects.

## Repeatability, configuration, and logs

The default application datasource is not used by Week 16 tests. Test-only Spring properties are supplied only when `WEEK16_MYSQL_IT=true`, and the URL parser rejects every database name except `toolshare_week16_test` before application context creation. Integration tests use a separately provisioned restricted account. No schema creation, database drop, or broad cleanup command is part of the test suite. Cleanup deletes only the unique member ID inserted by the test and its matching link in the guarded disposable schema.

`DB_USERNAME`, `DB_PASSWORD`, `APP_READER_*`, `APP_MANAGER_*`, and `WEEK16_TEST_DB_*` are environment-only values; see [`test-environment.example`](test-environment.example). Do not use the MySQL root account, a production URL, command-line password arguments, or committed secrets. The API's error response is user-safe. Unexpected exceptions are logged server-side; never log passwords, CSRF values, cookies, or full credential-bearing request bodies.

The handbook link required Moodle authentication in this environment. See [`test_report.md`](test_report.md) for exact commands, counts, skips, and environment limitations.
