# Week 15 — Report View Security Evidence

## View: v_borrowing_report

- Security mode: SQL SECURITY DEFINER
- Current definer: root@localhost
- Source tables: borrowing, member, tool
- Reporting account: capstone_report@localhost
- Reporting account has SELECT permission on this view only.
- Direct SELECT access to the member table was denied.

## Security Explanation

SQL SECURITY DEFINER executes the view using the privileges of its definer. This allows the reporting account to retrieve approved report data without direct SELECT permission on the underlying tables.

## Production Improvement

Use a dedicated, minimally privileged account as the view definer instead of root.
