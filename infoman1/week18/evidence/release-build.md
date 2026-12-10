# Final Branch Build and Automated Tests

**Branch:** `finals`
**Application source base:** `96f8823` (Week 17 parent; Week 18 changes in this run are documentation/release artifacts only)
**Executed:** 2026-12-10
**Command:** `.\mvnw.cmd clean verify`
**Result:** `BUILD SUCCESS`

Maven compiled 33 application source files for Java release 17. The local runtime was Java 24.0.2. Surefire reported **45 tests, 0 failures, 0 errors, 4 skipped**:

- 1 `Webdev2ApplicationTests` context/database test;
- 1 MySQL Task persistence test;
- 2 MySQL member-certification workflow tests.

The database-dependent cases were skipped because no final MySQL test configuration/credentials were available. This build is not evidence of final database integration, packaged application startup, or browser UAT.

The vanilla-JavaScript request helper tests also passed: `node --test src\test\js\request.test.cjs` reported **5 passed, 0 failed**. `node --check` passed for `src\main\resources\static\js\app.js` and `login.js`.

Packaged artifact:

- Path: `target/webdev2-0.0.1-SNAPSHOT.jar`
- Size: `59,623,760` bytes
- SHA-256: `AA2B30760B474A4E4AB9E12C079116F0F09088FE01BC8FA4C3A9A7CB04755A1C`

The JAR was not launched. No database or application environment values were configured, so startup and runtime checks remain outstanding.
