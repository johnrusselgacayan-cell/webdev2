USE toolshare_week13_test;

-- Test 1: Duplicate primary key (expected to fail)
INSERT INTO member (member_id, name, phone, membership_start_date)
VALUES (101, 'Duplicate Member', '09179999999', '2025-05-01');

-- Test 2: Invalid foreign key (expected to fail)
INSERT INTO borrowing (member_id, tool_id, borrow_date, return_date)
VALUES (9999, 301, '2025-05-10', NULL);
