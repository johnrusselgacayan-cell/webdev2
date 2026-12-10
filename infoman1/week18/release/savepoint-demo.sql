-- Demonstration only: use a verified disposable database with seed-demo.sql applied.
-- Run only the USE/SELECT preflight block first and inspect its output.
-- Continue with the START TRANSACTION section once, only if both member
-- counts are zero and the certification count is exactly one.
-- Do not execute the entire file unattended.
USE toolshare_week18_release;
SELECT DATABASE();

SELECT COUNT(*) AS id_1800000001_must_be_zero
FROM member WHERE member_id = 1800000001;
SELECT COUNT(*) AS id_1800000002_must_be_zero
FROM member WHERE member_id = 1800000002;
SELECT COUNT(*) AS certification_1701_must_exist
FROM certification WHERE certification_id = 1701;

-- Partial rollback: undo only the certification link, then commit the member.
START TRANSACTION;
INSERT INTO member (member_id, name, phone, membership_start_date)
VALUES (1800000001, 'Savepoint Partial Rollback', '555-1801', '2026-12-10');
SAVEPOINT before_certification_link;
INSERT INTO membercertification (member_id, certification_id, completion_date)
VALUES (1800000001, 1701, '2026-12-10');
ROLLBACK TO SAVEPOINT before_certification_link;
SELECT COUNT(*) AS member_before_commit
FROM member WHERE member_id = 1800000001;
SELECT COUNT(*) AS link_after_savepoint_rollback
FROM membercertification WHERE member_id = 1800000001;
COMMIT;
SELECT COUNT(*) AS committed_member_after_partial_rollback
FROM member WHERE member_id = 1800000001;
SELECT COUNT(*) AS committed_link_after_partial_rollback
FROM membercertification WHERE member_id = 1800000001;

-- Full rollback: roll back to the transaction boundary, not just the savepoint.
START TRANSACTION;
INSERT INTO member (member_id, name, phone, membership_start_date)
VALUES (1800000002, 'Full Transaction Rollback', '555-1802', '2026-12-10');
SAVEPOINT before_certification_link;
INSERT INTO membercertification (member_id, certification_id, completion_date)
VALUES (1800000002, 1701, '2026-12-10');
ROLLBACK TO SAVEPOINT before_certification_link;
SELECT COUNT(*) AS member_before_full_rollback
FROM member WHERE member_id = 1800000002;
SELECT COUNT(*) AS link_after_savepoint_rollback
FROM membercertification WHERE member_id = 1800000002;
ROLLBACK;
SELECT COUNT(*) AS member_after_full_rollback
FROM member WHERE member_id = 1800000002;
SELECT COUNT(*) AS link_after_full_rollback
FROM membercertification WHERE member_id = 1800000002;
