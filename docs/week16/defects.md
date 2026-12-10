# Week 16 Defects and Risks

## DEF-01 — Invalid certification reference previously returned HTTP 500

- **Area:** `POST /api/toolshare/register-member-certification`
- **Observed earlier:** the second insert violated the certification foreign key, the member insert rolled back, but the client received HTTP 500.
- **Root cause:** the database integrity exception was not translated to a controlled client response at the API boundary.
- **Current behavior:** the cumulative [`GlobalExceptionHandler`](../../src/main/java/com/acel/webdev2/exception/GlobalExceptionHandler.java) maps `DataIntegrityViolationException` to a user-safe HTTP `409`; it does not expose database exception text.
- **Retest:** `SecurityAuthorizationTest.registrationConstraintFailureReturnsSanitizedConflict` passed with a manager identity and valid CSRF token. It uses a mocked service exception and verifies `409` plus safe response content.
- **Database retest:** not executed in this session. The real MySQL rollback test is committed but skipped until the isolated test DB environment is configured. Do not treat the MockMvc retest as rollback proof.

This is the single confirmed defect carried from the earlier checkpoint. The current automated run did not reveal a second genuine application defect. Remaining unexecuted tests are release risks, not fabricated defects.

## Remaining release risks

- Two Spring/MySQL transaction tests are skipped until dedicated credentials and `WEEK16_MYSQL_IT=true` are supplied.
- Nine browser acceptance cases, keyboard navigation, and narrow-screen usability remain unexecuted.
- The default application datasource remains configurable by `DB_NAME`; release/test use must set a distinct database explicitly. The Week 16 test suite itself rejects any URL except `toolshare_week16_test`.
- The Moodle Final Project Handbook was unavailable because its page redirects to authentication.
