# SQL Savepoint Execution Evidence

**Status: NOT EXECUTED.**

Prepared procedure: [`../release/savepoint-demo.sql`](../release/savepoint-demo.sql), on a verified disposable database after applying `schema.sql` and `seed-demo.sql`.

Expected output:

- Partial case: after `ROLLBACK TO SAVEPOINT` and `COMMIT`, member `1800000001` count is `1`, link count is `0`.
- Full case: after `ROLLBACK TO SAVEPOINT` and then transaction `ROLLBACK`, member `1800000002` count is `0`, link count is `0`.

No final database connection was available, so no command output or row counts are claimed. Replace this file with redacted executed output before the defense.
