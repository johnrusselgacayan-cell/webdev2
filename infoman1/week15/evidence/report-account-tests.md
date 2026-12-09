# Week 15 — Reporting Account Test Evidence

## Successful Access
- Account: capstone_report@localhost
- SELECT USER(), CURRENT_USER(), DATABASE() confirmed the reporting identity.
- SELECT from v_borrowing_report succeeded and returned 6 records.

## Denied Access
- SELECT from the member base table failed with ERROR 1142.
- UPDATE on v_borrowing_report failed with ERROR 1142.

## Revoke Test
- SELECT permission on v_borrowing_report was revoked.
- After reconnecting, USE toolshare_prelim failed with ERROR 1044.
- This confirmed that the reporting account no longer had database access.

## Restore Test
- SELECT permission on v_borrowing_report was granted again.
- After reconnecting, the reporting account successfully selected from the view and retrieved 6 records.
