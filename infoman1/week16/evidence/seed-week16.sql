START TRANSACTION;

INSERT INTO storagelocation (location_code, description) VALUES
('W16-A', 'Week 16 Storage Room A'),
('W16-B', 'Week 16 Storage Room B');

INSERT INTO member (member_id, name, phone, membership_start_date) VALUES
(201, 'Alex Rivera', '09000000201', '2026-01-10'),
(202, 'Jamie Cruz', '09000000202', '2026-02-15'),
(203, 'Taylor Santos', '09000000203', '2026-03-20');

INSERT INTO certification (certification_id, name) VALUES
(401, 'Tool Safety'),
(402, 'Basic Maintenance'),
(403, 'Equipment Handling');

INSERT INTO tool (tool_id, name, category, purchase_date, location_code) VALUES
(301, 'Cordless Drill', 'Power Tool', '2025-01-15', 'W16-A'),
(302, 'Extension Ladder', 'Access Equipment', '2025-02-20', 'W16-A'),
(303, 'Hand Saw', 'Hand Tool', '2025-03-25', 'W16-B');

INSERT INTO membercertification (member_id, certification_id, completion_date) VALUES
(201, 401, '2026-04-01'),
(202, 402, '2026-04-05');

INSERT INTO toolcertification (tool_id, certification_id) VALUES
(301, 401),
(302, 403),
(303, 402);

INSERT INTO borrowing (member_id, tool_id, borrow_date, return_date) VALUES
(201, 301, '2026-12-01', NULL),
(201, 302, '2026-12-02', '2026-12-04'),
(202, 303, '2026-12-03', NULL);

COMMIT;

SELECT 'member' AS table_name, COUNT(*) AS total FROM member
UNION ALL SELECT 'tool', COUNT(*) FROM tool
UNION ALL SELECT 'storagelocation', COUNT(*) FROM storagelocation
UNION ALL SELECT 'borrowing', COUNT(*) FROM borrowing
UNION ALL SELECT 'certification', COUNT(*) FROM certification
UNION ALL SELECT 'membercertification', COUNT(*) FROM membercertification
UNION ALL SELECT 'toolcertification', COUNT(*) FROM toolcertification;

SELECT * FROM v_borrowing_report ORDER BY member_id, tool_id;
