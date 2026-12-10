-- Use a verified disposable database with seed-demo.sql applied.
-- Run as a controlled test-data operator with UPDATE on borrowing, not as the
-- restricted report account; no production data is used.
USE toolshare_week18_release;
SELECT DATABASE();

SELECT member_id, member_name, tool_id, tool_name, borrow_date, return_date, borrowing_status
FROM v_borrowing_report
ORDER BY member_id, tool_id, borrow_date;

-- The view should reflect this base-row update immediately in the transaction.
START TRANSACTION;
UPDATE borrowing
SET return_date = '2026-12-11'
WHERE member_id = 1701
  AND tool_id = 1701
  AND borrow_date = '2026-12-01'
  AND return_date IS NULL;
SELECT member_id, tool_id, borrow_date, borrowing_status
FROM v_borrowing_report
WHERE member_id = 1701 AND tool_id = 1701 AND borrow_date = '2026-12-01';
ROLLBACK;

-- Verify the original base data/report result was restored.
SELECT member_id, tool_id, borrow_date, borrowing_status
FROM v_borrowing_report
WHERE member_id = 1701 AND tool_id = 1701 AND borrow_date = '2026-12-01';
