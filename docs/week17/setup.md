# Week 17 Setup and Release

## Release topology

The browser loads the vanilla-JS application and API from one Spring Boot origin:

`Browser (HTTPS in deployment) → Spring Boot static resources / session API → MySQL`

The browser uses the relative API path `/api/toolshare`; there is no configured production CORS origin. Production uses the `prod` profile, `HttpOnly`, `SameSite=Lax`, and `Secure` session cookies. Do not expose MySQL to browser clients or arbitrary public networks.

## Prerequisites

- Git and Java 17 or later; the Maven compiler target is Java 17.
- MySQL 8+ with InnoDB, `utf8mb4`, and permission to create the release schema as a separate schema owner.
- A restricted runtime account with the application table/view privileges described below.
- A protected local environment manager or deployment secret store for database and fictional test-user credentials.

## Install schema separately from application runtime

1. As a DBA/schema owner, create a **new empty** database named `toolshare_week17_release`. Do not use `toolshare_prelim` or a personal/live database for rehearsal.
2. Connect to the new database and verify the target with `SELECT DATABASE();`.
3. Execute [`sql/001-install-schema.sql`](sql/001-install-schema.sql) once. It creates the reviewed tables, Task Tracker table, and borrowing report view. It contains no `DROP`, `CREATE DATABASE`, or account/password statements.
4. For a disposable demo database only, execute [`sql/002-seed-demo.sql`](sql/002-seed-demo.sql) once. It contains fictional records and is not idempotent.
5. Provision the runtime account through the DBA's secure process. Grant only the required `SELECT`, `INSERT`, `UPDATE`, and `DELETE` on `member`, `tool`, and `webdev2_task`; `SELECT` on `borrowing`, `storagelocation`, and `certification`; `INSERT` on `membercertification`; and `SELECT` on `v_borrowing_report`. The view uses `SQL SECURITY INVOKER`, so its caller must also have `SELECT` on the view's source columns/tables. Do not grant `CREATE`, `ALTER`, `DROP`, `GRANT OPTION`, or global privileges to the runtime user.

The existing [`../../infoman1/week15/access_control.sql`](../../infoman1/week15/access_control.sql) and [`../../infoman1/week16/`](../../infoman1/week16/) evidence document the earlier database course work. Review and adapt account/database names for the current release; do not blindly rerun old grants against another database. The old `source-schema.sql` is a mysqldump containing `DROP TABLE` statements and a root view definer, so it is evidence/reference only and is **not** the Week 17 installer.

`spring.jpa.hibernate.ddl-auto=validate` is intentional: a missing or mismatched schema fails startup. The schema owner owns installation and future numbered SQL migrations; the application does not mutate schema at runtime. Back up the target before any future migration. Roll back by restoring that backup or applying a reviewed forward migration, not by running a destructive reset script.

## Environment configuration

Set these values privately; no passwords are committed. Variable names and safe placeholders are in [`environment.example`](environment.example).

| Variable | Required | Purpose |
|---|---:|---|
| `DB_NAME` | Yes | Selected schema, e.g. `toolshare_week17_release` |
| `DB_USERNAME`, `DB_PASSWORD` | Yes | Restricted runtime database identity |
| `DB_HOST`, `DB_PORT` | No | Defaults `localhost` and `3306`; set explicitly for deployment |
| `PORT` | No | HTTP listener, defaults to `8080` |
| `APP_READER_USERNAME`, `APP_READER_PASSWORD` | Yes | Fictional READER login |
| `APP_MANAGER_USERNAME`, `APP_MANAGER_PASSWORD` | Yes | Fictional MANAGER login |
| `SESSION_COOKIE_SECURE` | Local only | Defaults false for local HTTP; `prod` profile forces Secure cookies |
| `WEEK16_MYSQL_IT` | Test only | Set `true` to enable MySQL integration tests |
| `WEEK16_TEST_DB_URL`, `WEEK16_TEST_DB_USERNAME`, `WEEK16_TEST_DB_PASSWORD` | Test only | Dedicated integration target; URL must be `toolshare_week16_test` |

Application test passwords must be 12–72 UTF-8 bytes. Roles are fixed by the server; passwords are BCrypt encoded at startup. The accounts use an in-memory user store and are recreated from the secret store on restart. This is a capstone test-account provisioning approach, not a persistent production identity service.

## Clean build and packaged startup

From a clean checkout of branch `week17`:

```powershell
.\mvnw.cmd clean verify
Get-ChildItem .\target\*.jar
java -jar .\target\webdev2-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

The expected artifact name comes from the current `pom.xml`; confirm the generated file with `Get-ChildItem` after the build rather than renaming it. Use the same environment variables for the packaged process. Keep the process running in a private local rehearsal; do not expose a development server publicly.

For a local HTTP-only session, omit the `prod` profile and keep `SESSION_COOKIE_SECURE=false`. For HTTPS deployment/rehearsal, use the `prod` profile and terminate TLS only at a trusted proxy/load balancer. Configure that proxy to remove untrusted forwarded headers; the app does not globally trust arbitrary `X-Forwarded-*` values.

## Health and smoke checks

After startup, verify:

```powershell
curl.exe -i http://localhost:8080/api/health/live
curl.exe -i http://localhost:8080/api/health/ready
```

`live` only confirms that the process responds. `ready` executes `SELECT 1`; `503 {"status":"DOWN"}` means the database connection is unavailable, without returning connection details. Neither endpoint proves schema correctness, permissions, CRUD, report queries, or transaction rollback. Follow with sign-in and the release UAT checklist.

## Troubleshooting and recovery

- Missing `DB_NAME`, database credentials, or test users prevents safe startup; configure names/values in the environment rather than adding defaults to source.
- A `ready` 503 indicates the database cannot answer a trivial query. Check host, port, database selection, and runtime grants through the secure DBA process; do not print passwords.
- Startup schema-validation errors mean the installed DDL does not match the entity mappings. Compare the numbered installer with the committed source; never switch to Hibernate `update` to hide drift.
- `401` on an API means sign in; `403` can mean insufficient role or missing/invalid CSRF. Login refreshes the CSRF token.
- For recovery, stop the app, restore the pre-release database backup to a verified disposable target, reinstall the reviewed schema and seed only an empty rehearsal database, then rerun the smoke checks. No production recovery was attempted in this session.
