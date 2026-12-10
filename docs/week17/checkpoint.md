# Week 17 Checkpoint — Release Handoff

## Source and release notes

- Branch: `week17`, created from pushed `week16`.
- Source: `https://github.com/johnrusselgacayan-cell/webdev2/tree/week17`
- Project version family: Spring Boot `4.1.1`, Java target 17; no framework upgrade.
- Release schema revision: `docs/week17/sql/001-install-schema.sql` (ToolShare schema, `v_borrowing_report`, and `webdev2_task`); optional fictional seed is `002-seed-demo.sql`.
- Changes since Week 16: Task Tracker moved from an in-memory list to MySQL; task query filtering/sorting/pagination now uses Spring Data and stable response metadata; DB name is required rather than defaulting to `toolshare_prelim`; same-origin CORS exception removed; production profile forces Secure session cookies; safe liveness/readiness routes added; clean create-only schema/seed and release guides added.

The packaged artifact produced by the release build is `target/webdev2-0.0.1-SNAPSHOT.jar`. The exact build output and test counts are in [`evidence/release-build.md`](evidence/release-build.md). See [`../week16/test_report.md`](../week16/test_report.md) for prior branch evidence and [`uat.md`](uat.md) for this release's actual UAT state.

## Deployment and configuration

Follow [`setup.md`](setup.md) from a clean checkout. Provision a new database as schema owner, verify its selected name, run the numbered installer, optionally seed only a disposable empty DB, grant the runtime user data-only privileges, then supply environment variables through a private store. The app validates schema and never auto-updates it. Reader/manager accounts are fictional, BCrypt-encoded, server-defined roles recreated from environment at startup.

The local source workspace is `C:\Users\Nitro V15\Documents\webdev2-week17`. No remote hosting was attempted; this session lacks the necessary database and application environment variables. The clean packaged startup, live report, browser scenarios, and restart persistence remain unverified. The Moodle handbook page redirected to login in the prior work.

## Known limitations

- No application/runtime secrets are in the repository. The environment example contains empty placeholders.
- MySQL integration tests are gated to a dedicated `toolshare_week16_test` URL; they have not run in this session.
- No live packaged app, browser UAT, database restore, or restart test was performed.
- Authentication users remain in-memory test accounts, not a persistent production identity service.
- The database schema is manually versioned; a DBA must review backups and migrations.
- The report view is invoked with caller privileges; the app account needs source-table and view read permissions.
- Readiness `SELECT 1` confirms a DB connection only, not report access or transactional correctness.

## Week 18 recording outline (no Week 17 video)

1. State the branch, version family, architecture, and release target.
2. Show clean-checkout setup, schema-owner/runtime separation, and placeholder environment variables without revealing values.
3. Build and start the packaged artifact; show liveness/readiness.
4. Sign in as MANAGER, demonstrate member/tool CRUD and the atomic registration workflow.
5. Sign in as READER, demonstrate read-only access and direct API denial.
6. Show the borrowing report and Task pagination/filter behavior.
7. Demonstrate transaction success/failure and independent database verification.
8. Log out, restart the package, and verify persisted state and session protection.
9. Close with known limitations and the recovery approach.
