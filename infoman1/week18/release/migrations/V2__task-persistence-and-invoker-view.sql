-- Apply once to the existing Week 16 ToolShare schema after a verified backup.
-- Confirm the selected database and ensure webdev2_task does not already exist.
-- No DROP statements or user/credential changes are included.

CREATE TABLE webdev2_task (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(500) DEFAULT NULL,
    completed BIT(1) NOT NULL DEFAULT b'0',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE OR REPLACE SQL SECURITY INVOKER VIEW v_borrowing_report AS
SELECT
    b.member_id AS member_id,
    m.name AS member_name,
    b.tool_id AS tool_id,
    t.name AS tool_name,
    b.borrow_date AS borrow_date,
    b.return_date AS return_date,
    CASE WHEN b.return_date IS NULL THEN 'Borrowed' ELSE 'Returned' END AS borrowing_status
FROM borrowing b
JOIN member m ON m.member_id = b.member_id
JOIN tool t ON t.tool_id = b.tool_id;
