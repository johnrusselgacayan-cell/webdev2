# INFOMAN1 Week 18 — Design and Defense Notes

## Problem and requirements

ToolShare tracks shared community tools, their storage locations, member borrowing history, and safety certifications. The Spring Boot application provides authenticated member/tool CRUD, read-only borrowing data, a member-certification registration workflow, and a persisted Task Tracker module. The final application's browser and API use the same origin; MySQL is not exposed to the browser.

## Relational design and normalization

```mermaid
erDiagram
    MEMBER ||--o{ BORROWING : borrows
    TOOL ||--o{ BORROWING : is_borrowed
    STORAGELOCATION ||--o{ TOOL : stores
    MEMBER ||--o{ MEMBER_CERTIFICATION : earns
    CERTIFICATION ||--o{ MEMBER_CERTIFICATION : qualifies
    TOOL ||--o{ TOOL_CERTIFICATION : requires
    CERTIFICATION ||--o{ TOOL_CERTIFICATION : covers

    MEMBER {
        int member_id PK
        varchar name
        varchar phone
        date membership_start_date
    }
    TOOL {
        int tool_id PK
        varchar name
        varchar category
        date purchase_date
        varchar location_code FK
    }
    STORAGELOCATION {
        varchar location_code PK
        varchar description
    }
    BORROWING {
        int member_id PK, FK
        int tool_id PK, FK
        date borrow_date PK
        date return_date
    }
    CERTIFICATION {
        int certification_id PK
        varchar name
    }
    MEMBER_CERTIFICATION {
        int member_id PK, FK
        int certification_id PK, FK
        date completion_date
    }
    TOOL_CERTIFICATION {
        int tool_id PK, FK
        int certification_id PK, FK
    }
    WEBDEV2_TASK {
        bigint id PK
        varchar title
        varchar description
        boolean completed
    }
```

The principal functional dependencies are:

- `member_id → name, phone, membership_start_date`
- `tool_id → name, category, purchase_date, location_code`
- `location_code → description`
- `certification_id → name`
- `(member_id, tool_id, borrow_date) → return_date`
- `(member_id, certification_id) → completion_date`

Each column is atomic. The bridge tables represent many-to-many relationships and have composite keys; `completion_date` depends on the full member/certification key. `description` belongs to `storagelocation`, not every tool row, avoiding a transitive dependency through `location_code`. These choices reduce repeated facts and update anomalies. Foreign keys protect borrowing, storage, and certification references. The composite borrowing key allows a member to borrow the same tool on different dates while preventing a duplicate event for the same key.

## Report interpretation

`release/schema.sql` creates `v_borrowing_report`. It joins borrowing to member and tool and derives `borrowing_status` with a `CASE`: a NULL return date is `Borrowed`, otherwise `Returned`. The Week 17 fictional seed is expected to yield Morgan Lee/Cordless Drill/Borrowed and Riley Chen/Hand Saw/Returned. The report-view demonstration updates the underlying borrowing row inside a transaction, checks the view, then rolls back to the original result. These are expected results from the committed seed and SQL, not claims of final-branch execution.

The view uses `SQL SECURITY INVOKER`, avoiding the old dump's `root` definer. An invoker must have the needed source-column SELECT rights as well as SELECT on the view. A LEFT JOIN aggregate and its zero-count reasoning are retained in the prior INFOMAN1 Week 16 evidence; see [`../week16/evidence/left-join-verification.md`](../week16/evidence/left-join-verification.md).

## Workflow, ACID, and savepoints

`MemberCertificationService.registerMemberWithCertification` issues two JDBC writes inside one Spring-managed `@Transactional` method: insert the member, then its certification link. InnoDB commit makes both durable; a failure in the second insert is a runtime data-integrity exception and rolls the entire service transaction back. A duplicate member ID is protected by the primary key, and a missing certification by the foreign key. Concurrent conflicting inserts are decided by those database constraints; only one conflicting insert can commit. This workflow does not claim to implement a loan/copy availability lock.

The application's MySQL integration tests deliberately avoid an outer test transaction. They call the Spring proxy and query after it returns/throws, which avoids mistaking test-framework rollback for service rollback. In the current run those tests were skipped because the disposable MySQL test credentials were not configured.

[`release/savepoint-demo.sql`](release/savepoint-demo.sql) is a separate SQL exercise. In its first transaction, rollback to a savepoint removes only the certification link; the later commit preserves the member. In its second transaction the same savepoint rollback is followed by full `ROLLBACK`, so the member also disappears. A savepoint is a partial rollback point inside one still-open transaction; it is not a nested commit and does not replace the service transaction boundary. The script has not been executed in the final database during this session.

## Identities and least privilege

Three identities have separate jobs:

1. A schema owner installs reviewed DDL/migrations and provisions accounts; it is not the application runtime user.
2. `capstone_app` has only the required application data operations and no DDL/grant privileges.
3. `capstone_report` is read-only and can query the report view and only the source columns needed by the invoker-secure view.

The privilege template contains no passwords. The report account's read access is tested by selecting the view; attempted writes and runtime DDL should be denied. A DBA-only revoke/restore procedure proves effective loss and recovery of view access. These final-branch probes are documented but were not executed here. Never use MySQL root as the runtime identity or expose passwords in terminal recordings.

## Integration, recovery, and known limits

The `finals` app uses Spring Boot `4.1.1`, Java target 17, same-origin session auth, HttpOnly/SameSite=Lax cookies, and Secure cookies under the production profile. The DB name is required and Hibernate validates schema rather than applying changes. SQL schema ownership and the runtime account are separate.

The release review found that the old Task Tracker repository used an in-memory list, so task data disappeared on restart; it is now mapped to `webdev2_task`. The old Week 16 mysqldump also contained destructive DROP statements and a root view definer; the final package provides a create-only schema plus an invoker-secure view and a reviewed migration.

The final clean package build passed, but live MySQL setup, final app startup, database rollback, privilege denial/revoke/restore, restore to a separate database, and browser UAT remain unverified because no database/application environment variables are available. The final recording must show actual command output and state, not the expected results above. The student's individual explanation and contribution statement must be their own accurate account.
