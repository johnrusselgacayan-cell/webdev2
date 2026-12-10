# Week 17 Clean Build Evidence

- Date: 2026-12-10
- Branch/worktree: `week17`, `C:\Users\Nitro V15\Documents\webdev2-week17`
- Java runtime: 24.0.2
- Maven wrapper: repository `mvnw.cmd`
- Command: `.\mvnw.cmd clean verify`
- Build result: `BUILD SUCCESS`
- Test result: 45 discovered; 41 passed, 0 failures, 0 errors, 4 skipped.
- Packaged artifact: `target/webdev2-0.0.1-SNAPSHOT.jar` (59,623,760 bytes).
- Compiler target: Java 17.

The four skips are the DB-backed context smoke test, two member-certification MySQL transaction cases, and the task persistence MySQL case. The dedicated test database variables were not available, so these integration tests were not run.

Frontend checks:

- `node --test src\test\js\request.test.cjs`: 5 passed.
- `node --check src\main\resources\static\js\app.js`: passed.
- `node --check src\main\resources\static\js\login.js`: passed.

The packaged JAR was **not started**: the release DB/account and application test-user environment variables were absent. This file is build evidence only, not packaged startup or UAT evidence.
