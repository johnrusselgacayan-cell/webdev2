# Backup and Restore Rehearsal

## Scope and safeguards

This procedure uses only a disposable database containing fictional demo rows. It never restores over the source database. Provision the restore database separately as `toolshare_week18_restore_test`, install the reviewed `schema.sql` there first, and verify `SELECT DATABASE()` before importing.

The client credentials file referenced below is created outside the repository, restricted to the operator, and not printed or committed. It must use a DBA-approved identity with access to the selected source/restore schemas. Do not put passwords in command arguments.

## Generate a data backup

PowerShell example (choose a private backup path with sufficient free disk space):

```powershell
$clientDefaults = $env:MYSQL_CLIENT_CNF
$backupFile = 'C:\private-backups\toolshare-week18-demo-data.sql'
mysqldump.exe "--defaults-extra-file=$clientDefaults" `
  --single-transaction --no-create-info --skip-triggers --skip-lock-tables `
  --set-gtid-purged=OFF `
  --result-file=$backupFile toolshare_week18_release
```

This exports data only. It does not create a database or replace schema/view definitions; run the versioned schema installation separately on the restore target. Store the backup securely and delete it according to local policy after the rehearsal.

## Restore to a separate target

1. As DBA, create a new empty `toolshare_week18_restore_test`.
2. Connect to it and confirm `SELECT DATABASE()` returns exactly `toolshare_week18_restore_test`.
3. Run `schema.sql` against that target.
4. Import the generated data-only file using the private MySQL client defaults:

```powershell
mysql.exe "--defaults-extra-file=$env:MYSQL_CLIENT_CNF" `
  --database=toolshare_week18_restore_test `
  --execute="source C:\private-backups\toolshare-week18-demo-data.sql"
```

5. Query row counts for `member`, `tool`, `borrowing`, `membercertification`, and `webdev2_task`; compare them with the source counts captured before export. Query `v_borrowing_report`, then set the application `DB_NAME` to the restore target and run the health checks plus read-only application smoke test.
6. Confirm the application runtime identity cannot run DDL, and never point the application at the source/release database during restore verification.

The steps above are a reproducible procedure, not evidence that restore was executed. Current execution status is in `../evidence/restore-run.md`.
