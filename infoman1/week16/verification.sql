-- Week 16: ToolShare database verification
USE toolshare_week16_test;

-- 1. Confirm active database
SELECT DATABASE() AS active_database;

-- 2. Verify base table row counts
SELECT 'member' AS table_name, COUNT(*) AS total_rows FROM member
UNION ALL
SELECT 'tool', COUNT(*) FROM tool
UNION ALL
SELECT 'storagelocation', COUNT(*) FROM storagelocation
UNION ALL
SELECT 'borrowing', COUNT(*) FROM borrowing
UNION ALL
SELECT 'certification', COUNT(*) FROM certification
UNION ALL
SELECT 'membercertification', COUNT(*) FROM membercertification
UNION ALL
SELECT 'toolcertification', COUNT(*) FROM toolcertification;

-- 3. Verify report view
SELECT *
FROM v_borrowing_report
ORDER BY member_id, borrow_date;

-- 4. Verify borrowing totals, including members with zero borrowings
SELECT
    m.member_id,
    m.name,
    COUNT(b.tool_id) AS borrowing_count
FROM member AS m
LEFT JOIN borrowing AS b
    ON m.member_id = b.member_id
GROUP BY m.member_id, m.name
ORDER BY m.member_id;

-- 5. Check for borrowing rows with missing members or tools
SELECT b.*
FROM borrowing AS b
LEFT JOIN member AS m ON b.member_id = m.member_id
LEFT JOIN tool AS t ON b.tool_id = t.tool_id
WHERE m.member_id IS NULL OR t.tool_id IS NULL;

-- 6. Check for tools with missing storage locations
SELECT t.*
FROM tool AS t
LEFT JOIN storagelocation AS s
    ON t.location_code = s.location_code
WHERE s.location_code IS NULL;

-- 7. Verify successful transaction for member 207
SELECT * FROM member WHERE member_id = 207;
SELECT * FROM membercertification WHERE member_id = 207;

-- 8. Verify rollback for member 206
SELECT COUNT(*) AS rollback_member_count
FROM member
WHERE member_id = 206;

SELECT COUNT(*) AS rollback_certification_count
FROM membercertification
WHERE member_id = 206;

-- 9. Inspect report view definition
SHOW CREATE VIEW v_borrowing_report;

-- 10. Inspect borrowing query execution plan
EXPLAIN
SELECT
    m.member_id,
    m.name,
    COUNT(b.tool_id) AS borrowing_count
FROM member AS m
LEFT JOIN borrowing AS b
    ON m.member_id = b.member_id
GROUP BY m.member_id, m.name;
