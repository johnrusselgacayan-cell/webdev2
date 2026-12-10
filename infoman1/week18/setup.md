# INFOMAN1 Week 18 Final Setup and Restore

The application source is the `finals` branch of the WEBDEV2 repository. Week 17's maintainer guide remains the source for same-origin deployment, role setup, production cookie configuration, health checks, and common troubleshooting: [`../../docs/week17/setup.md`](../../docs/week17/setup.md). This file records the final database-specific sequence and restore handoff.

## Clean installation

1. Check out `finals`, use Java 17+, and ensure MySQL 8+ is available privately.
2. As a DBA/schema owner, create an empty disposable database such as `toolshare_week18_release`. Connect to it and confirm `SELECT DATABASE();`.
3. Run [`release/schema.sql`](release/schema.sql) once. It creates the seven ToolShare relational tables, the borrowing view, and `webdev2_task`. It has no DROP, database creation, or user creation commands.
4. For a demo/test database only, run [`release/seed-demo.sql`](release/seed-demo.sql) once. It contains fabricated rows and is not idempotent.
5. Provision a restricted `capstone_app` account and read-only `capstone_report` account using a private secret process. Apply the sanitized grants in [`release/privilege-template.sql`](release/privilege-template.sql) after adapting the schema and source host. Grant no DDL, global privileges, or `GRANT OPTION` to runtime/report users.
6. Use [`release/application.env.example`](release/application.env.example) as the variable-name reference. Configure `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `APP_READER_USERNAME`, `APP_READER_PASSWORD`, `APP_MANAGER_USERNAME`, and `APP_MANAGER_PASSWORD` in a private environment store. Replace all placeholder passwords and never paste actual values into a committed file or the video.
7. Build and verify:

```powershell
.\mvnw.cmd clean verify
Get-ChildItem .\target\*.jar
```

The expected artifact is `target/webdev2-0.0.1-SNAPSHOT.jar`; use the actual filename returned by the listing.
8. For HTTPS use `java -jar .\target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`. The production profile marks the session cookie Secure. For local-only HTTP, omit the profile and use `SESSION_COOKIE_SECURE=false`.
9. Run `curl.exe -i http://localhost:8080/api/health/live` and `/api/health/ready`. Liveness is process response; readiness proves only `SELECT 1`, not full schema, report, CRUD, or transaction correctness.
10. Open the same origin in a browser and follow the role/CRUD/workflow guide. Verify persisted changes with a separate SQL session and restart the packaged JAR.

The current environment did not contain the database or app-account variables, so steps 2–10 were not executed as a final release rehearsal. See [`test_matrix.md`](test_matrix.md).

## Existing Week 16 database

Do not run the clean installer against an existing populated database. After a backup and manual inspection, an administrator may apply [`release/migrations/V2__task-persistence-and-invoker-view.sql`](release/migrations/V2__task-persistence-and-invoker-view.sql) once to an existing Week 16 schema. It adds the Task Tracker table and replaces the root-definer view with an invoker-secure view. This is a manually versioned migration, not an automatic Hibernate update.

## Restore to a different target

Use the step-by-step [`release/backup-restore.md`](release/backup-restore.md): create a data-only backup of fictional demo data, install the schema in a new `toolshare_week18_restore_test` database, verify its name, then import and compare row counts/view output. Point the application only to that restore target for the smoke check. No restore was performed in this session; see [`evidence/restore-run.md`](evidence/restore-run.md).

## Secure account provisioning and recovery

Have the DBA create application/report users with passwords delivered through an approved private secret channel. `release/privilege-template.sql` grants data operations only to the app and SELECT-only access to the report identity. Use [`release/privilege-revoke-restore.sql`](release/privilege-revoke-restore.sql) and `release/privilege-probes.sql` only in a disposable environment. Their actual outcomes must be recorded before claiming least-privilege proof.

Before any migration, take and verify a backup. If schema validation fails, stop and inspect the migration/target; do not set Hibernate to `update`. Recovery rehearsal restores to a separate database and checks schema, counts, view output, runtime connection, and application reads. Do not overwrite or drop the source database during a demonstration.
