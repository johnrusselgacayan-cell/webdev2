# Verification Record

## Automated checks executed

| Command | Result |
|---|---|
| `.\mvnw.cmd -q -DskipTests package` | Exit code 0; application packaged |
| `.\mvnw.cmd -q "-Dtest=ToolShareControllerTest,MemberCertificationControllerTest" test` | 18 tests, 0 failures, 0 errors |
| `node --test src\test\js\request.test.cjs` | 3 tests passed |
| `node --check src\main\resources\static\js\app.js` | Exit code 0 |
| `git diff --check` | Exit code 0 |

Controller tests cover both resources' create/update/delete decisions, invalid values/references, missing resources, conflict responses, and the one-call workflow success/failure response path. Repository/service calls are mocked. Node tests cover the request helper's empty `204`, structured `409`, and network error handling. These tests are not evidence of live database writes or rendered browser behavior.

## Live environment status

- The configured JDBC URL targets `jdbc:mysql://localhost:3306/toolshare_prelim`.
- TCP connectivity to `localhost:3306` succeeded.
- The process did not have `DB_PASSWORD`; credentials were not guessed, requested in chat, or written to files.
- The handbook URL redirected to Moodle authentication.
- No live application, DevTools, Postman, or endpoint-driven MySQL rollback case was run in this session.

## Live verification procedure

1. Configure `DB_PASSWORD` in the local launch environment without adding it to the repository; start the application.
2. Set `locationCode`, `certificationId`, the IDs, and the two borrowed-record IDs in the Week 14 Postman collection to known safe test values.
3. Use DevTools Network or Postman to execute the collection. Record actual codes and UI results for member and tool POST, PUT, DELETE, invalid field input, 404, referenced-record 409, empty 204, and backend-offline recovery.
4. Reload the page after each successful mutation and verify the row still exists or is absent.
5. For workflow failure, choose a fresh rollback member ID and an invalid positive certification ID. Send exactly one workflow POST. After the `409`, run:

   ```sql
   SELECT COUNT(*) AS member_rows
   FROM member
   WHERE member_id = <rollbackMemberId>;

   SELECT COUNT(*) AS certification_rows
   FROM membercertification
   WHERE member_id = <rollbackMemberId>;
   ```

   Both results must be `0`. Capture the request, response, and query result before marking this case complete. Do not reuse the ID if it already exists.

Earlier MySQL transaction exercise files are in [`../../../infoman1/week14/`](../../../infoman1/week14/); they demonstrate SQL transaction behavior but were not rerun as part of this verification.
