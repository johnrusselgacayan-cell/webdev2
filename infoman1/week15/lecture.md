# INFOMAN1 Week 15 — Database Accounts and Least Privilege

## 1. Purpose

Database accounts should receive only the permissions required for their responsibilities. The application must not connect using the MySQL root account.

## 2. Permission Matrix

| Account | Permissions | Responsibility |
|---|---|---|
| root@localhost | Administrative privileges | Database administration and schema maintenance |
| capstone_app@localhost | SELECT, INSERT, UPDATE, DELETE on member and tool; SELECT on approved supporting tables; SELECT and INSERT on membercertification | Application runtime |
| capstone_report@localhost | SELECT on v_borrowing_report only | Read-only reporting |

The runtime account has no global CREATE, ALTER, DROP, or GRANT OPTION privileges.

## 3. Database Identity vs Application User

A database identity determines what operations a database connection can perform. An application user is a person who uses the application.

These are different identities. Application login permissions should not be confused with MySQL account privileges.

## 4. Host Scope

MySQL accounts include both a username and host, such as capstone_app@localhost.

The localhost scope limits the account to local connections. An account with a different host definition, such as %, is a separate MySQL account and may have different access.

## 5. Least Privilege

The application uses capstone_app instead of root. It has only the table permissions needed by the application.

The reporting account can read the approved report view but cannot directly read the member base table or update the view.

Schema changes are reserved for an administrator or designated schema maintainer.

## 6. View Security

The v_borrowing_report view joins borrowing, member, and tool and exposes approved borrowing information.

SHOW CREATE VIEW confirmed:
- SQL SECURITY DEFINER
- Current definer: root@localhost

SQL SECURITY DEFINER executes the view using the privileges of its definer. This allows the reporting account to query approved view data without direct SELECT privileges on the underlying tables.

For production, a dedicated minimally privileged view-definer account is preferable to root.

## 7. Hibernate Schema Validation

The application configuration uses:

spring.jpa.hibernate.ddl-auto=validate

This checks that the database schema matches the application's entity mappings without asking Hibernate to create or modify tables.

The application obtains its database credentials from DB_USERNAME and DB_PASSWORD environment variables.

## 8. Permission Testing and Diagnosis

The runtime account successfully performed permitted CRUD operations. A CREATE TABLE test was denied with ERROR 1142, confirming that the runtime account cannot create schema objects.

The reporting account successfully selected from v_borrowing_report and received six records. Direct SELECT from member and UPDATE on the view were denied with ERROR 1142.

After SELECT permission on the view was revoked, reconnecting and attempting USE toolshare_prelim failed with ERROR 1044. The SELECT permission was restored afterward, and the report query worked again.

A previous application connection issue was resolved by correcting the locally supplied DB_PASSWORD environment variable. The application then started successfully using capstone_app.

## 9. Conclusion

The project separates application runtime, reporting, and database administration responsibilities. Testing confirms that permitted operations work and restricted operations are denied. Credentials are supplied through environment variables rather than committed to the repository.
