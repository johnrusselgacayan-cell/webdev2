USE toolshare_prelim;

-- 1. Successful transaction: register member + certification
START TRANSACTION;

INSERT INTO member
(member_id, name, phone, membership_start_date)
VALUES (101, 'Week14 Test Member', '09170000101', '2026-12-09');

INSERT INTO membercertification
(member_id, certification_id, completion_date)
VALUES (101, 3, '2026-12-09');

COMMIT;

SELECT * FROM member WHERE member_id = 101;
SELECT * FROM membercertification WHERE member_id = 101;


-- 2. Controlled failure: second insert fails, rollback both changes
START TRANSACTION;

INSERT INTO member
(member_id, name, phone, membership_start_date)
VALUES (102, 'Rollback Test Member', '09170000102', '2026-12-09');

INSERT INTO membercertification
(member_id, certification_id, completion_date)
VALUES (102, 999, '2026-12-09');

-- If the second insert fails, execute:
ROLLBACK;

SELECT * FROM member WHERE member_id = 102;


-- 3. Savepoint: preserve first change, undo second change
START TRANSACTION;

INSERT INTO member
(member_id, name, phone, membership_start_date)
VALUES (103, 'Savepoint Test Member', '09170000103', '2026-12-09');

SAVEPOINT after_member;

INSERT INTO membercertification
(member_id, certification_id, completion_date)
VALUES (103, 3, '2026-12-09');

ROLLBACK TO SAVEPOINT after_member;
COMMIT;

SELECT * FROM member WHERE member_id = 103;
SELECT * FROM membercertification WHERE member_id = 103;
