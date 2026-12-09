# Week 16 Test Matrix — ToolShare

## Test environment

- Application: Spring Boot WebDev2
- Test database: `toolshare_week16_test`
- API base path: `/api/toolshare`
- Runtime application account: `capstone_app`
- Report account: `capstone_report_w16`
- Seed data: `evidence/seed-week16.sql`

**Status meanings**
- PASS — executed and verified using actual application or SQL output.
- NOT YET TESTED — reproducible test case prepared but execution is not yet confirmed.
- DEFECT — actual behavior was observed that needs correction or documentation.

## Test cases

| ID | Test case | Procedure / endpoint | Expected result | Status |
|---|---|---|---|---|
| TC-01 | List members | GET `/api/toolshare/members` | Returns seeded member records. | PASS |
| TC-02 | Read member details | GET `/api/toolshare/members/201` | Returns Alex Rivera. | PASS |
| TC-03 | Create member | POST `/api/toolshare/members` with ID 204 and valid fields. | Member is created and appears in SQL. | PASS |
| TC-04 | Update member | PUT `/api/toolshare/members/204` with updated name and phone. | Updated values are returned and stored. | PASS |
| TC-05 | Delete member | DELETE `/api/toolshare/members/204` after creation. | Returns no-content response and SQL confirms deletion. | PASS |
| TC-06 | Required-field validation | POST `/api/toolshare/members` with ID 205 but no name. | HTTP 400; no member 205 is inserted. | PASS |
| TC-07 | Duplicate member ID | POST `/api/toolshare/members` using existing ID 201. | HTTP 409; original member remains unchanged. | PASS |
| TC-08 | Missing member lookup | GET `/api/toolshare/members/999` | HTTP 404. | NOT YET TESTED |
| TC-09 | Prevent deleting member in use | DELETE `/api/toolshare/members/201` | HTTP 400 because borrowing records exist. | NOT YET TESTED |
| TC-10 | List tools | GET `/api/toolshare/tools` | Returns seeded tool records. | NOT YET TESTED |
| TC-11 | Create tool with valid location | POST `/api/toolshare/tools` with a new ID and existing location `W16-A`. | Tool is created. | NOT YET TESTED |
| TC-12 | Reject tool with missing location | POST `/api/toolshare/tools` using a nonexistent location code. | HTTP 400; no tool is inserted. | NOT YET TESTED |
| TC-13 | Update and delete tool | PUT and DELETE `/api/toolshare/tools/{id}` using a test tool not referenced by borrowing records. | Updated tool is stored, then deleted successfully. | NOT YET TESTED |
| TC-14 | Successful member-certification transaction | POST `/api/toolshare/register-member-certification` with member 207 and existing certification 401. | Success response; both member and certification link exist. | PASS |
| TC-15 | Transaction rollback on invalid certification | POST the same endpoint with member 206 and nonexistent certification 999. Verify both tables afterward. | Failed request; neither member 206 nor its certification link remains. | PASS |
| TC-16 | Report account access | Connect as `capstone_report_w16` and SELECT from `v_borrowing_report`. | Report rows are readable. | PASS |
| TC-17 | Application account report denial | Connect as `capstone_app` and SELECT from `v_borrowing_report`. | SELECT is denied because the account has no report-view grant. | PASS |
| TC-18 | LEFT JOIN borrowing totals | Execute the aggregate query in `evidence/left-join-verification.md`. | Members with no borrowings remain visible with a count of zero. | PASS |

## Verified report and aggregate results

The report view returned three borrowing records:

- Alex Rivera — Cordless Drill — Borrowed
- Alex Rivera — Extension Ladder — Returned
- Jamie Cruz — Hand Saw — Borrowed

The LEFT JOIN aggregate returned:

| Member ID | Member | Borrowing count |
|---:|---|---:|
| 201 | Alex Rivera | 2 |
| 202 | Jamie Cruz | 1 |
| 203 | Taylor Santos | 0 |
| 207 | Casey Morgan | 0 |

The aggregate uses `COUNT(b.tool_id)` so members without matching borrowing rows receive zero instead of being counted as one.

## Notes

- The invalid-certification transaction test returned HTTP 500, but SQL verification confirmed that the transaction rolled back both inserts. The error response should be reviewed separately.
- The report-view permission denial for `capstone_app` is intentional and confirms restricted report access.
- Do not change NOT YET TESTED statuses to PASS until the test has been executed and verified.
