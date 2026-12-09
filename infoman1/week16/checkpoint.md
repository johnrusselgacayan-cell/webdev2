# Week 16 Checkpoint — ToolShare

## Project information

- Project: ToolShare
- Course integration: INFOMAN1 and WebDev2
- Test database: `toolshare_week16_test`
- Application branch: `week16`

## Completed work

- [x] Created a dedicated Week 16 test database.
- [x] Prepared fictional test data.
- [x] Saved the source schema and seed SQL evidence.
- [x] Configured the application to use environment-based database settings.
- [x] Verified member CRUD through the API and SQL.
- [x] Verified required-field validation.
- [x] Verified duplicate member ID handling.
- [x] Verified successful member-certification registration.
- [x] Verified transaction rollback after an invalid certification reference.
- [x] Verified report-view access using the report account.
- [x] Verified report-view access denial using the application account.
- [x] Verified LEFT JOIN totals, including members with zero borrowings.
- [x] Checked borrowing and storage-location references.
- [x] Inspected the report view definition.
- [x] Inspected the borrowing-count query using EXPLAIN.
- [x] Created the lecture notes, test matrix, verification SQL, and defect report.

## Verification results

The verification script executed successfully against `toolshare_week16_test`.

Important results:

- Members: 4
- Tools: 3
- Borrowing records: 3
- Member certifications: 3
- Tool certifications: 3
- Invalid borrowing references: 0
- Invalid storage-location references: 0
- Rollback member count for ID 206: 0
- Rollback certification count for ID 206: 0

The report view returned three borrowing records.

The LEFT JOIN aggregate returned:

| Member | Borrowing count |
|---|---:|
| Alex Rivera | 2 |
| Jamie Cruz | 1 |
| Taylor Santos | 0 |
| Casey Morgan | 0 |

## Outstanding work

- [ ] Execute the remaining NOT YET TESTED cases in `test_matrix.md`, especially tool CRUD, missing-record handling, and delete restrictions.
- [ ] Correct the HTTP 500 response for invalid certification references.
- [ ] Retest the corrected error handling.
- [ ] Capture any remaining required evidence.
- [ ] Review all files before committing and pushing the Week 16 branch.

## Current assessment

The database verification, report permissions, transaction rollback, and LEFT JOIN aggregate checks have passed.

The invalid-certification request exposes an API error-handling defect. The transaction itself works correctly.

Week 16 is not yet marked fully complete because some test cases and the identified defect still require follow-up.
