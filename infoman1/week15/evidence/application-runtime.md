# Week 15 — Application Runtime Evidence

## Database Connection
- Application: Spring Boot WebDev2
- Database: toolshare_prelim
- Runtime account: capstone_app@localhost
- Hibernate setting: spring.jpa.hibernate.ddl-auto=validate
- Result: Application started successfully on port 8080.

## API Tests

| Operation | Endpoint | Result |
|---|---|---|
| GET | /api/toolshare/members | Successful; 9 records retrieved |
| POST | /api/toolshare/members | Successful; temporary member 9998 created |
| DELETE | /api/toolshare/members/9998 | Successful; no error returned |
| GET verification | /api/toolshare/members | Member 9998 not found |

## Least-Privilege Check
- Runtime account successfully accessed permitted application data.
- Direct CREATE TABLE test as capstone_app was denied.
- Application ran without using the MySQL root account.

## Cleanup
Temporary API test member 9998 was deleted and its absence was verified.
