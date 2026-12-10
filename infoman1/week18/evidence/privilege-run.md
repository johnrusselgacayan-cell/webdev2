# Final Account Privilege Evidence

**Status: NOT EXECUTED.**

Templates:

- Grants: [`../release/privilege-template.sql`](../release/privilege-template.sql)
- Runtime DDL/report write probes: [`../release/privilege-probes.sql`](../release/privilege-probes.sql)
- Report access revoke/restore: [`../release/privilege-revoke-restore.sql`](../release/privilege-revoke-restore.sql)

Expected observations in a disposable final database:

1. `capstone_app` can perform only the listed application data operations; attempted `CREATE TABLE` is denied and no probe table appears.
2. `capstone_report` can SELECT the view and its permitted source columns but cannot INSERT/UPDATE/DELETE.
3. Revoking the view SELECT grant prevents report-view SELECT; restoring it allows SELECT again.
4. `SHOW GRANTS` contains no global grant, DDL, or `GRANT OPTION` for either identity.

Actual grant output, denied-operation codes, and post-probe state were not captured in this session. Never add account passwords or credential output to this evidence.
