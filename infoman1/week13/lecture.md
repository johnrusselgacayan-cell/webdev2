# INFOMAN1 Week 13 - ToolShare Database Foundation

## 1. Database Overview

ToolShare is a tool-sharing system that manages members, tools, storage locations, borrowings, and certifications.

The database contains seven related tables:
- `member`
- `tool`
- `storagelocation`
- `borrowing`
- `certification`
- `membercertification`
- `toolcertification`

## 2. Entity Relationship Diagram

```mermaid
erDiagram
    STORAGELOCATION ||--o{ TOOL : stores
    MEMBER ||--o{ BORROWING : makes
    TOOL ||--o{ BORROWING : involved_in
    MEMBER ||--o{ MEMBERCERTIFICATION : earns
    CERTIFICATION ||--o{ MEMBERCERTIFICATION : awarded_as
    TOOL ||--o{ TOOLCERTIFICATION : requires
    CERTIFICATION ||--o{ TOOLCERTIFICATION : applies_to

    STORAGELOCATION {
        varchar location_code PK
        varchar description
    }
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
    BORROWING {
        int member_id PK, FK
        int tool_id PK, FK
        date borrow_date PK
        date return_date NULL
    }
    CERTIFICATION {
        int certification_id PK
        varchar name
    }
    MEMBERCERTIFICATION {
        int member_id PK, FK
        int certification_id PK, FK
        date completion_date
    }
    TOOLCERTIFICATION {
        int tool_id PK, FK
        int certification_id PK, FK
    }


```

## 3. Keys and Relationships

- `member`: Uses `member_id` as its primary key.
- `tool`: Uses `tool_id` as its primary key and `location_code` as a foreign key.
- `storagelocation`: Uses `location_code` as its primary key.
- `borrowing`: Uses a composite primary key consisting of `member_id`, `tool_id`, and `borrow_date`.
- `certification`: Uses `certification_id` as its primary key.
- `membercertification`: Uses `member_id` and `certification_id` as a composite primary key.
- `toolcertification`: Uses `tool_id` and `certification_id` as a composite primary key.

A member can have many borrowings, and a tool can appear in many borrowing records. Members and certifications have a many-to-many relationship through `membercertification`. Tools and certifications also have a many-to-many relationship through `toolcertification`.

All columns are NOT NULL except `borrowing.return_date`, which allows NULL for tools that have not yet been returned.

## 4. Functional Dependency and Normalization

A functional dependency in the member table is:

`member_id -> name, phone, membership_start_date`

This means each member ID identifies one member's name, phone number, and membership start date.

Separating storage locations into their own table prevents repeated location descriptions in tool records. This helps reduce update anomalies and keeps location information consistent.

## 5. Constraints and Data Integrity

The database uses:
- Primary keys to uniquely identify records.
- Foreign keys to maintain valid relationships between tables.
- NOT NULL constraints for required fields.
- A CHECK constraint to ensure a return date is not earlier than the borrowing date.

Verification tests in `toolshare_week13_test`:

- Duplicate member ID test: Rejected with MySQL error 1062.
- Invalid borrowing member foreign key test: Rejected with MySQL error 1452.

## 6. SQL View

The view `v_borrowing_report` combines borrowing, member, tool, and storage location information.

It displays member name, tool name and category, borrowing date, return date, borrowing status, and storage location.

The view uses INNER JOIN operations. Its status is `Currently Borrowed` when the return date is NULL and `Returned` otherwise.

The view was tested by updating a storage location description in the base table. The updated description appeared when querying the view, without recreating it.

## 7. Database Files

- `schema.sql` - Creates the database tables and constraints.
- `seed.sql` - Inserts sample fictional records.
- `views.sql` - Creates the borrowing report view.
- `checkpoint.md` - Documents requirements, execution steps, and evidence.
- `evidence/` - Stores screenshots and test results.

The scripts were tested using the `toolshare_week13_test` database.




