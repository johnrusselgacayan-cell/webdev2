# Final Release Database Package

This folder is the INFOMAN1 Week 18 database release for the `finals` application branch.

## Choose the correct path

- **New empty database:** run `schema.sql`, then optionally run `seed-demo.sql` once. The installer does not create/drop databases, tables, or users.
- **Existing Week 16 schema:** after backup and DBA review, apply `migrations/V2__task-persistence-and-invoker-view.sql` once to add the Task Tracker table and replace the old root-definer view. Do not run `schema.sql` against an existing database.
- **Privileges:** create the database identities through a secure DBA/secret-manager process, then adapt `privilege-template.sql` for the verified database and exact application host.
- **Environment:** `application.env.example` lists the required names and safe placeholders. Copy it to a private environment store and replace every password before launching; the example values are not credentials.

Before any script, connect to the target and confirm `SELECT DATABASE();`. Use an empty disposable database for rehearsal. Do not run the seed script twice or use production data.

`schema.sql` and `seed-demo.sql` are packaged copies of the Week 17 source files. Their SHA-256 hashes were checked during assembly. `backup-restore.md` describes an export to a separate disposable restore target. No credentials are stored in this folder.

For `savepoint-demo.sql`, first execute only its initial `USE` and preflight `SELECT` statements. Continue with the transaction section once only after confirming the two demonstration member IDs are unused and certification `1701` exists. Do not run that demonstration unattended or more than once against the same target.
