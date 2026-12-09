
# Week 13 — Frontend Integration Checkpoint

## 1. Completed Features

- [x] Created the ToolShare dashboard using HTML and CSS.
- [x] Connected Vanilla JavaScript to Spring Boot REST APIs.
- [x] Retrieved members from MySQL.
- [x] Retrieved tools from MySQL.
- [x] Retrieved borrowing records from MySQL.
- [x] Displayed member details.
- [x] Displayed tool details.
- [x] Added loading and error messages.
- [x] Added empty-list handling.
- [x] Used textContent for safe DOM rendering.

## 2. Feature Test Map

| Feature | Test | Result |
|---|---|---|
| Member list | GET /members | Passed |
| Tool list | GET /tools | Passed |
| Borrowing list | GET /borrowings | Passed |
| Member details | Click View Details | Passed |
| Tool details | Click View Details | Passed |
| API communication | Browser Network panel | Passed |
| Dashboard counts | Check displayed totals | Passed |

## 3. Actual Browser Findings

The Network panel showed HTTP 200 for the member, tool, and borrowing requests.

The browser also requested favicon.ico and received HTTP 500 because a favicon resource was not provided. This did not affect the dashboard or API functionality.

## 4. Known Limitations

- The dashboard currently supports viewing records only.
- Member and tool records cannot yet be edited or deleted through the frontend.
- A custom favicon has not been added.

## 5. INFOMAN1 Database Connection

The application uses the existing toolshare_prelim database. The database tables are accessed through Spring Data JPA repositories.

No existing database records or table structures were intentionally changed.

## 6. Final Status

The Vanilla JavaScript frontend successfully communicates with the Spring Boot backend and retrieves actual MySQL records.
