# Week 16 Defect Report � ToolShare

## DEF-01: Invalid certification returns HTTP 500

**Status:** Identified
**Severity:** Medium
**Area:** Member-certification registration API
**Endpoint:** POST `/api/toolshare/register-member-certification`

### Description

When the registration request contains a certification ID that does not exist, the database rejects the certification relationship because of its foreign-key constraint.

The API responds with HTTP 500 instead of returning a controlled client-error response.

### Reproduction

1. Use the Week 16 test database.
2. Submit a registration request with member ID `206`.
3. Use certification ID `999`, which does not exist.
4. Check the API response.
5. Query the `member` and `membercertification` tables for member ID 206.

### Actual result

- API response: HTTP 500.
- `member` count for ID 206: 0.
- `membercertification` count for ID 206: 0.

### Expected result

The API should return a controlled client-error response, such as HTTP 400, explaining that the certification ID is invalid.

### Confirmed technical cause

The `MemberCertificationService` inserts the member first and then inserts the member-certification relationship.

The method is annotated with `@Transactional`, so the failed second insert rolls back the first insert.

The `MemberCertificationController` calls the service directly and does not catch or translate the database constraint exception into an appropriate HTTP response.

### Impact

The database remains consistent, but the API reports an internal server error for invalid client input. This makes the error less understandable to frontend users and API clients.

### Recommended correction

Add controlled exception handling for invalid foreign-key references. Validate that the certification exists before starting the registration transaction, and return HTTP 400 when it does not.

Keep the transaction in place because it protects the database from partial registration.

### Retest criteria

After correction:

1. Submit a request using a nonexistent certification ID.
2. Confirm the API returns HTTP 400 with a clear message.
3. Confirm no member or member-certification record was inserted.
4. Submit a request using a valid certification ID.
5. Confirm both records are inserted successfully.

## Other observations

- The report-view access denial for `capstone_app` is intentional because the account does not have SELECT permission on the report view.
- The EXPLAIN plan uses the borrowing table's PRIMARY index for the member lookup and a temporary table for aggregation. This is an observation, not a confirmed defect.
- The member and tool delete methods load borrowing records and search them in application code. This may be inefficient for larger datasets, but no performance defect has been measured.
