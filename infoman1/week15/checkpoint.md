# INFOMAN1 Week 15 — Checkpoint

## 1. Database Information

- Database: toolshare_prelim
- Database server: Local MySQL Community Server
- Runtime account: capstone_app@localhost
- Reporting account: capstone_report@localhost
- Administrative account: root@localhost

## 2. Application Configuration

- Application: WEBDEV2 Spring Boot application
- Repository: webdev2
- Branch: week15
- Configuration file: src/main/resources/application.properties
- Database username variable: DB_USERNAME
- Database password variable: DB_PASSWORD
- Hibernate setting: spring.jpa.hibernate.ddl-auto=validate
- Application URL: http://localhost:8080

Passwords are entered locally through environment variables and are not stored in this checkpoint.

## 3. Schema and Migration Ownership

Schema creation, alteration, and maintenance belong to the database administrator or designated schema maintainer.

The application runtime account is not responsible for schema changes. Hibernate uses validate mode and does not create or alter database objects.

## 4. Previous SQL Dependencies

The Week 15 work continues the ToolShare database foundation from Week 13 and Week 14.

Tables used:
- member
- tool
- borrowing
- storagelocation
- certification
- membercertification
- toolcertification

Reporting view:
- v_borrowing_report

## 5. Evidence Checklist

- [x] Database grants for runtime and reporting accounts
- [x] Runtime application startup using capstone_app
- [x] Successful application GET, POST, and DELETE tests
- [x] Runtime CREATE TABLE permission denied
- [x] Reporting view SELECT successful
- [x] Reporting base-table SELECT denied
- [x] Reporting view UPDATE denied
- [x] Reporting SELECT revoke and restoration tested
- [x] View security definition inspected
- [ ] Final repository review and Git submission

## 6. Final Status

The application runs using a dedicated least-privilege database account. Reporting uses a separate read-only account. Administrative privileges remain separate from application runtime access.
