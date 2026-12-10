-- Sanitized template: identities must already exist and have private passwords.
-- Replace the database and host after verifying the release target.
-- Run only as the DBA/schema owner; never run as capstone_app or capstone_report.

-- Application runtime: only the application's required data operations.
GRANT SELECT, INSERT, UPDATE, DELETE
    ON `toolshare_week18_release`.`member`
    TO 'capstone_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE
    ON `toolshare_week18_release`.`tool`
    TO 'capstone_app'@'localhost';
GRANT SELECT
    ON `toolshare_week18_release`.`storagelocation`
    TO 'capstone_app'@'localhost';
GRANT SELECT
    ON `toolshare_week18_release`.`certification`
    TO 'capstone_app'@'localhost';
GRANT SELECT
    ON `toolshare_week18_release`.`borrowing`
    TO 'capstone_app'@'localhost';
GRANT INSERT
    ON `toolshare_week18_release`.`membercertification`
    TO 'capstone_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE
    ON `toolshare_week18_release`.`webdev2_task`
    TO 'capstone_app'@'localhost';
GRANT SELECT
    ON `toolshare_week18_release`.`v_borrowing_report`
    TO 'capstone_app'@'localhost';

-- Read-only report identity. SQL SECURITY INVOKER requires only the view's
-- source columns in addition to SELECT on the view.
GRANT SELECT (`member_id`, `name`)
    ON `toolshare_week18_release`.`member`
    TO 'capstone_report'@'localhost';
GRANT SELECT (`tool_id`, `name`)
    ON `toolshare_week18_release`.`tool`
    TO 'capstone_report'@'localhost';
GRANT SELECT (`member_id`, `tool_id`, `borrow_date`, `return_date`)
    ON `toolshare_week18_release`.`borrowing`
    TO 'capstone_report'@'localhost';
GRANT SELECT
    ON `toolshare_week18_release`.`v_borrowing_report`
    TO 'capstone_report'@'localhost';

-- Intentionally absent for both runtime/report identities:
-- CREATE, ALTER, DROP, GRANT OPTION, and all INSERT/UPDATE/DELETE on the report account.
