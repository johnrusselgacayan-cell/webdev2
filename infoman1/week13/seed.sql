USE toolshare_week13_test;

INSERT INTO storagelocation (location_code, description) VALUES
('A1', 'Shelf A1 - Power Tools'),
('B1', 'Pegboard B1 - Garden Tools'),
('C1', 'Cabinet C1 - Hand Tools');

INSERT INTO member (member_id, name, phone, membership_start_date) VALUES
(101, 'Alex Rivera', '09170000001', '2025-01-10'),
(102, 'Jamie Cruz', '09170000002', '2025-02-15'),
(103, 'Taylor Santos', '09170000003', '2025-03-20');

INSERT INTO certification (certification_id, name) VALUES
(201, 'Power Tool Safety'),
(202, 'Garden Equipment Use'),
(203, 'Welding Basics');

INSERT INTO tool (tool_id, name, category, purchase_date, location_code) VALUES
(301, 'Cordless Drill', 'Power Tools', '2024-01-15', 'A1'),
(302, 'Garden Trimmer', 'Garden', '2024-03-10', 'B1'),
(303, 'Welding Machine', 'Metalwork', '2024-05-20', 'C1');

INSERT INTO borrowing (member_id, tool_id, borrow_date, return_date) VALUES
(101, 301, '2025-04-01', '2025-04-05'),
(102, 302, '2025-04-03', NULL),
(103, 303, '2025-04-06', '2025-04-08');

INSERT INTO membercertification (member_id, certification_id, completion_date) VALUES
(101, 201, '2025-02-01'),
(102, 202, '2025-02-20'),
(103, 203, '2025-03-25');

INSERT INTO toolcertification (tool_id, certification_id) VALUES
(301, 201),
(302, 202),
(303, 203);
