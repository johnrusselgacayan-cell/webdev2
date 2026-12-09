# INFOMAN1 Week 13 - Checkpoint

## 1. Project Overview

Project: ToolShare Database System

Purpose: Manage members, tools, storage locations, borrowings, and certifications.

Test database: `toolshare_week13_test`

## 2. Execution Order

Run the SQL files in this order from the INFOMAN1 project folder:

1. `schema.sql` - Creates the database and seven tables.
2. `seed.sql` - Inserts fictional sample records.
3. `views.sql` - Creates the borrowing report view.
4. Run verification queries to inspect tables and view results.

PowerShell commands:

    Get-Content -Raw ".\week13\schema.sql" | mysql -u root -p
    Get-Content -Raw ".\week13\seed.sql" | mysql -u root -p
    Get-Content -Raw ".\week13\views.sql" | mysql -u root -p

## 3. Database Environment

Server-reported version: `26.7.0`

Server comment: `MySQL Community Server - GPL`

Operating system: Windows 64-bit

Application database configuration:
- Database URL: `jdbc:mysql://localhost:3306/toolshare_prelim`
- Username variable: configured in application properties
- Password environment variable: `DB_PASSWORD`

No database password is stored in the project source files.

Note: The application currently uses `toolshare_prelim`, while the reproducible Week 13 SQL scripts use `toolshare_week13_test`. These are separate databases.

## 4. WEBDEV2 Application Information

Repository: `webdev2`

Branch: `week13`

Local project path:

`C:\Users\Nitro V15\Documents\webdev2`

Application location: Root Spring Boot project.

The application provides GET endpoints for members, tools, locations, and borrowings.

## 5. Requirements Audit

| Requirement | Status | Reference |
|---|---|---|
| Seven related database tables | Working | `schema.sql` |
| Primary and foreign key constraints | Working | `schema.sql` |
| Fictional sample records | Working | `seed.sql` |
| At least three records per table | Working | Table count verification |
| Join-based SQL view | Working | `views.sql` |
| View reflects base-table updates | Working | View update test |
| Duplicate primary key rejected | Working | MySQL error 1062 |
| Invalid foreign key rejected | Working | MySQL error 1452 |
| Application GET endpoints | Working | WEBDEV2 Week 13 application |
| Application write operations | Not included in this checkpoint | Planned for a later phase |

## 6. Evidence

Database evidence is stored in `week13/evidence/`:

- `schema-inspection.txt` - SHOW CREATE TABLE output for all seven tables.
- `row-counts.txt` - Record count verification for all seven tables.
- `view-results.txt` - Successful SELECT from `v_borrowing_report`.
- `view-update-test.txt` - View reflects a base-table update and restoration.
- `duplicate-key-test.txt` - Duplicate primary key rejected (Error 1062).
- `foreign-key-test.txt` - Invalid foreign key rejected (Error 1452).
- `constraint-tests.sql` - SQL statements used for constraint testing.

Application evidence is stored separately under:

`webdev2\docs\week13\evidence\`

The application GET evidence must be verified separately because the application currently uses `toolshare_prelim`, not `toolshare_week13_test`.
## 7. Known Issues and Limitations

- The original INFOMAN1 working folder is separate from the WEBDEV2 Git repository.
- The Week 13 deliverables are included in the shared WEBDEV2 repository under `infoman1/week13/`.
- The WEBDEV2 repository uses the `week13` branch for this submission.
- The WEBDEV2 application currently uses `toolshare_prelim`, while the reproducible Week 13 SQL scripts use `toolshare_week13_test`.
- The reported database server version is `26.7.0`. Confirm with the instructor whether it satisfies the required MySQL version.
- Application write operations are outside this Week 13 checkpoint.## 8. Change Log

- Created seven related database tables.
- Added primary keys and foreign keys.
- Added a CHECK constraint for borrowing return dates.
- Inserted three fictional records into each table.
- Created `v_borrowing_report`.
- Verified view updates without recreating the view.
- Tested duplicate primary key and invalid foreign key rejection.
