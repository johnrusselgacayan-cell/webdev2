# Separate-Target Restore Evidence

**Status: NOT EXECUTED.**

The deterministic backup/restore procedure is [`../release/backup-restore.md`](../release/backup-restore.md). It requires a separate target named `toolshare_week18_restore_test`, schema installation before data import, and verification of `SELECT DATABASE()` before importing.

No backup file or restore database was created here. No source/restore row counts, view output, or application connection to a restored target are claimed. Execute the procedure only with fictional demo data and record redacted command output, source/target counts, view rows, and a working application smoke check.
