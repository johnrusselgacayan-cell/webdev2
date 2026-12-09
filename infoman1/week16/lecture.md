# Week 16 Lecture Notes — ToolShare Verification

## 1. Database and application verification

Database verification checks whether the application stores correct and consistent information. It uses both API requests and direct SQL queries.

The test database is `toolshare_week16_test`, which keeps Week 16 testing separate from the original database.

## 2. CRUD operations

CRUD means:

- Create — insert a new record.
- Read — retrieve existing records.
- Update — modify an existing record.
- Delete — remove a record.

The ToolShare application provides member and tool CRUD endpoints under `/api/toolshare`.

API results should be checked against the database to confirm that changes were actually saved.

## 3. Data validation and constraints

Application validation checks required fields before saving records.

Database constraints provide another layer of protection:

- Primary keys identify records uniquely.
- Foreign keys maintain relationships between tables.
- NOT NULL constraints prevent required columns from being empty.

The application checks duplicate member IDs and returns HTTP 409. Missing required member fields return HTTP 400.

## 4. Transactions and rollback

A transaction groups related database operations into one unit of work.

In the member-certification registration process, the application inserts a member and then inserts the member's certification record.

If the second operation fails, the transaction should roll back the first operation too.

Week 16 verification confirmed that the invalid certification test left zero records for member 206 in both affected tables. The successful transaction created member 207 and certification record 207/401.

## 5. Database views and permissions

A view is a saved SQL query that presents data from one or more tables.

The `v_borrowing_report` view joins borrowing, member, and tool information. It also uses a CASE expression to display `Borrowed` when `return_date` is NULL and `Returned` otherwise.

Database permissions control which accounts can access database objects.

The report account can SELECT from the report view. The application account receives a permission denial when attempting to SELECT from that view.

## 6. LEFT JOIN and aggregate functions

A LEFT JOIN keeps every row from the left table, even when there is no matching row in the right table.

The Week 16 borrowing-count query uses:

`COUNT(b.tool_id)`

This is important because COUNT(column) ignores NULL values. A member without borrowing records therefore receives a count of zero.

Verified totals:

- Alex Rivera: 2
- Jamie Cruz: 1
- Taylor Santos: 0
- Casey Morgan: 0

## 7. Referential integrity checks

LEFT JOIN checks can identify records that have no matching parent record.

The Week 16 verification script checked borrowing references to members and tools, as well as tool references to storage locations.

Both checks returned zero invalid rows.

## 8. EXPLAIN and indexes

EXPLAIN shows how MySQL plans to execute a query.

The Week 16 borrowing-count query used a covering index lookup on the borrowing table's PRIMARY index, using `member_id`.

The plan also showed a temporary table for aggregation. This is an execution-plan observation, not proof of a performance problem.

## 9. Importance of evidence

A test should be supported by reproducible steps and actual output.

API responses confirm application behavior. SQL queries independently verify stored data. Both are useful for diagnosing problems across the application and database layers.
