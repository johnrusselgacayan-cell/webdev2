USE toolshare_week13_test;

CREATE OR REPLACE VIEW v_borrowing_report AS
SELECT
    b.member_id AS member_id,
    m.name AS member_name,
    b.tool_id AS tool_id,
    t.name AS tool_name,
    t.category AS tool_category,
    b.borrow_date AS borrow_date,
    b.return_date AS return_date,
    CASE
        WHEN b.return_date IS NULL THEN 'Currently Borrowed'
        ELSE 'Returned'
    END AS borrowing_status,
    sl.location_code AS location_code,
    sl.description AS location_description
FROM borrowing b
INNER JOIN member m
    ON b.member_id = m.member_id
INNER JOIN tool t
    ON b.tool_id = t.tool_id
INNER JOIN storagelocation sl
    ON t.location_code = sl.location_code;
