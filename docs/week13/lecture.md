
# Week 13 — Connect the Vanilla JavaScript Frontend

## 1. Project Overview

ToolShare is a community tool borrowing system. The frontend uses HTML, CSS, and Vanilla JavaScript. The backend uses Spring Boot REST APIs connected to a MySQL database.

## 2. Technology Stack

- Java 17
- Spring Boot 4.1.1
- Maven 3.9.16
- MySQL
- Spring Data JPA
- HTML5
- CSS3
- Vanilla JavaScript

## 3. API Contract

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/toolshare/members | Retrieve all members |
| GET | /api/toolshare/members/{id} | Retrieve one member |
| GET | /api/toolshare/tools | Retrieve all tools |
| GET | /api/toolshare/tools/{id} | Retrieve one tool |
| GET | /api/toolshare/locations | Retrieve storage locations |
| GET | /api/toolshare/borrowings | Retrieve borrowing records |

## 4. Architecture and Data Flow

1. The browser loads index.html.
2. CSS styles the dashboard.
3. JavaScript uses fetch() to request API data.
4. Spring Boot REST controllers receive the requests.
5. Spring Data JPA retrieves records from MySQL.
6. The API returns JSON responses.
7. JavaScript displays the records using DOM elements and textContent.

## 5. Same-Origin and CORS

The frontend and backend are served from http://localhost:8080. They use the same origin, so browser CORS permission is not required for these frontend requests.

The existing WebConfig.java contains a separate CORS configuration for API requests from http://localhost:3000.

## 6. Security and Rendering

The frontend uses document.createElement() and textContent to display database values. It does not use innerHTML to render API data.

## 7. Error and Loading States

The frontend displays loading messages while retrieving data. It also handles failed requests, empty lists, and missing member or tool records.

## 8. Testing Results

The browser Network panel showed successful HTTP 200 responses for:

- Members API
- Tools API
- Borrowings API

The dashboard displayed 6 members, 8 tools, and 6 borrowing records. Member and tool detail buttons also worked.

## 9. Evidence

See the screenshots in the evidence folder:

- network-api-success.png
- dashboard-overview.png

## 10. Environment

- Operating System: Windows 11
- Java Runtime: Java 24.0.2
- Maven: 3.9.16
- Database: toolshare_prelim
- Application URL: http://localhost:8080/
