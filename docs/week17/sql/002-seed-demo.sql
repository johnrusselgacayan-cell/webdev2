-- Fictional examples for a new disposable/demo database only.
-- Do not replay this file against a database that already contains these IDs.

INSERT INTO storagelocation (location_code, description) VALUES
    ('W17-A', 'Demo storage room A'),
    ('W17-B', 'Demo storage room B');

INSERT INTO member (member_id, name, phone, membership_start_date) VALUES
    (1701, 'Morgan Lee', '555-1701', '2026-01-10'),
    (1702, 'Riley Chen', '555-1702', '2026-02-15');

INSERT INTO certification (certification_id, name) VALUES
    (1701, 'Tool Safety'),
    (1702, 'Basic Maintenance');

INSERT INTO tool (tool_id, name, category, purchase_date, location_code) VALUES
    (1701, 'Cordless Drill', 'Power Tool', '2025-01-15', 'W17-A'),
    (1702, 'Hand Saw', 'Hand Tool', '2025-03-25', 'W17-B');

INSERT INTO membercertification (member_id, certification_id, completion_date) VALUES
    (1701, 1701, '2026-04-01');

INSERT INTO toolcertification (tool_id, certification_id) VALUES
    (1701, 1701);

INSERT INTO borrowing (member_id, tool_id, borrow_date, return_date) VALUES
    (1701, 1701, '2026-12-01', NULL),
    (1702, 1702, '2026-12-03', '2026-12-05');

INSERT INTO webdev2_task (title, description, completed) VALUES
    ('Prepare safety checklist', 'Review the shared tool safety checklist.', b'0'),
    ('Inspect hand tools', 'Record the annual inspection results.', b'1');
