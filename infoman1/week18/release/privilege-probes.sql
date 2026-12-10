-- Run each probe from the named identity against a disposable final database.
-- These statements are expected to fail. Do not execute as DBA or schema owner.

-- As capstone_app: expect CREATE denial; no persistent table should appear.
CREATE TABLE privilege_probe_should_be_denied (id INT NOT NULL);

-- As capstone_report: expect INSERT denial on the read-only report view.
INSERT INTO v_borrowing_report
    (member_id, member_name, tool_id, tool_name, borrow_date, return_date, borrowing_status)
VALUES (999999, 'Probe', 999999, 'Probe', '2026-12-10', NULL, 'Borrowed');

-- As capstone_report after DBA revokes view SELECT: expect SELECT denial.
SELECT * FROM v_borrowing_report LIMIT 1;
