-- INFOMAN1 Week 15: Database Accounts and Least Privilege
-- Database: toolshare_prelim
-- Run using an authorized local MySQL administrator.
--
-- SECURITY:
-- The accounts already exist in this environment.
-- Never commit actual passwords or place them in this file.
-- For a fresh environment, create the accounts interactively
-- using a secure local password-entry process before running grants.
--
-- Example account creation syntax (REFERENCE ONLY; DO NOT EXECUTE):
-- CREATE USER 'capstone_app'@'localhost' IDENTIFIED BY '<LOCAL_SECRET>';
-- CREATE USER 'capstone_report'@'localhost' IDENTIFIED BY '<LOCAL_SECRET>';

-- 1. Application runtime permissions.
GRANT SELECT, INSERT, UPDATE, DELETE
ON toolshare_prelim.member TO 'capstone_app'@'localhost';

GRANT SELECT, INSERT, UPDATE, DELETE
ON toolshare_prelim.tool TO 'capstone_app'@'localhost';

GRANT SELECT
ON toolshare_prelim.borrowing TO 'capstone_app'@'localhost';

GRANT SELECT
ON toolshare_prelim.storagelocation TO 'capstone_app'@'localhost';

GRANT SELECT
ON toolshare_prelim.certification TO 'capstone_app'@'localhost';

GRANT SELECT, INSERT
ON toolshare_prelim.membercertification TO 'capstone_app'@'localhost';

GRANT SELECT
ON toolshare_prelim.toolcertification TO 'capstone_app'@'localhost';

-- 2. Reporting account: approved view only.
GRANT SELECT
ON toolshare_prelim.v_borrowing_report
TO 'capstone_report'@'localhost';

-- 3. Inspect privileges.
SHOW GRANTS FOR 'capstone_app'@'localhost';
SHOW GRANTS FOR 'capstone_report'@'localhost';

-- 4. Demonstration: revoke and restore report access.
-- Execute separately as administrator during the permission test.
-- REVOKE SELECT ON toolshare_prelim.v_borrowing_report
-- FROM 'capstone_report'@'localhost';
--
-- GRANT SELECT ON toolshare_prelim.v_borrowing_report
-- TO 'capstone_report'@'localhost';

-- 5. Least-privilege restrictions.
-- Do not grant the runtime or reporting accounts:
-- CREATE, ALTER, DROP, GRANT OPTION, or administrative privileges.
