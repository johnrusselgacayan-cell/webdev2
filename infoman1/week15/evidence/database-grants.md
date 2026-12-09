# Week 15 — Database Grants Evidence

## Runtime Account: capstone_app@localhost

- GRANT USAGE ON *.*
- GRANT SELECT ON toolshare_prelim.borrowing
- GRANT SELECT ON toolshare_prelim.certification
- GRANT SELECT, INSERT, UPDATE, DELETE ON toolshare_prelim.member
- GRANT SELECT, INSERT ON toolshare_prelim.membercertification
- GRANT SELECT ON toolshare_prelim.storagelocation
- GRANT SELECT, INSERT, UPDATE, DELETE ON toolshare_prelim.tool
- GRANT SELECT ON toolshare_prelim.toolcertification

## Reporting Account: capstone_report@localhost

- GRANT USAGE ON *.*
- GRANT SELECT ON toolshare_prelim.v_borrowing_report

## Review

- Runtime account has no global CREATE, ALTER, DROP, or GRANT OPTION.
- Reporting account has SELECT access only to the approved view.
- Both accounts are scoped to localhost.
- Root was used only for administrative inspection.
