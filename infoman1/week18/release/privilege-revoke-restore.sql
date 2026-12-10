-- DBA-only demonstration in a disposable final database.
-- The report user identity must already exist and have private credentials.

SHOW GRANTS FOR 'capstone_report'@'localhost';
REVOKE SELECT ON `toolshare_week18_release`.`v_borrowing_report`
    FROM 'capstone_report'@'localhost';

-- Reconnect as capstone_report and run:
-- SELECT * FROM toolshare_week18_release.v_borrowing_report LIMIT 1;
-- Expected: denied while the view grant is revoked.

-- After recording the denial, restore the intended least-privilege permission:
GRANT SELECT ON `toolshare_week18_release`.`v_borrowing_report`
    TO 'capstone_report'@'localhost';
SHOW GRANTS FOR 'capstone_report'@'localhost';

-- Reconnect as capstone_report and verify that SELECT from the view works again.
