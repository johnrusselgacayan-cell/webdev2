# INFOMAN1 Week 14 — CRUD and Reliable Transactions

## 1. Application CRUD

The ToolShare application supports CRUD operations for two resources:

- Member: create, list, view, update, and delete.
- Tool: create, list, view, update, and delete.

The application validates required fields, duplicate IDs, missing records, and valid storage locations. Deletion is restricted when a member or tool is referenced by borrowing records.

## 2. Transactional Business Operation

The application registers a new member and assigns a certification in one transaction.

The operation inserts into:
- `member`
- `membercertification`

The Java service uses Spring `@Transactional` and `JdbcTemplate`. If either database operation fails, the transaction is rolled back.

API endpoint:
`POST /api/toolshare/register-member-certification`

## 3. Transaction Test Results

### Successful Commit
Member 101 and certification 3 were inserted successfully.

Evidence: `evidence/transaction-success.txt`

### Controlled Failure and Rollback
An invalid certification ID (999) caused a foreign-key constraint error. The transaction was rolled back.

Evidence:
- `evidence/transaction-failure.txt`
- `evidence/transaction-rollback.txt`

### Savepoint
Member 103 was inserted before a savepoint. The certification assignment was rolled back to the savepoint, while the member record remained committed.

Result:
- Member 103 exists.
- Certification assignment count is 0.

Evidence: `evidence/savepoint-test.txt`

## 4. Conclusion

The ToolShare application demonstrates CRUD operations, database validation, transaction commit, full rollback after a controlled failure, and partial rollback using a savepoint.
