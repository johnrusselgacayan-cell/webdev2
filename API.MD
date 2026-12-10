
# Week 11 - Task Tracker REST API

## Base URL
http://localhost:8080/api/tasks

## 1. Get All Tasks
GET /api/tasks

Query Parameters:
- page: Default 0
- size: Default 20, maximum 100
- sort: Default id
- direction: asc or desc
- completed: true or false

Success: 200 OK

## 2. Get Task by ID
GET /api/tasks/{id}

Success: 200 OK
Not Found: 404

## 3. Create Task
POST /api/tasks

Request Body:
{
  "title": "Study Java",
  "description": "Review Java lessons",
  "completed": false
}

Success: 201 Created
Validation Error: 400 Bad Request

## 4. Update Task
PUT /api/tasks/{id}

Request Body:
{
  "title": "Study Spring Boot",
  "description": "Complete Lab 11",
  "completed": true
}

Success: 200 OK
Not Found: 404
Validation Error: 400

## 5. Delete Task
DELETE /api/tasks/{id}

Success: 204 No Content
Not Found: 404

The Task Tracker stores tasks in the MySQL `webdev2_task` table. List requests accept
`page` (zero-based), `size` (clamped to 1–100), `sort` (`id`, `title`, or
`completed`), `direction` (`asc` or `desc`), and optional `completed` (`true` or
`false`). Invalid sort fields or directions return `400`.

The list response is a stable JSON object:

```json
{
  "content": [],
  "number": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

## Error Response
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-08T10:00:00",
  "errors": [
    {
      "field": "title",
      "message": "Title is required"
    }
  ]
}

---

# Week 14 - ToolShare CRUD and Workflow API

Base URL: `http://localhost:8080/api/toolshare`

The ToolShare tables use manually assigned primary keys (the schema has no `AUTO_INCREMENT`). Therefore create requests include `memberId` or `toolId`; the browser does not send IDs that the server generates. The path ID is authoritative for updates and is not included in an update body.

## Members

| Method and path | Request | Success | Errors |
|---|---|---|---|
| `GET /members` | — | `200` JSON array | `500` |
| `GET /members/{id}` | — | `200` member | `404` |
| `POST /members` | `{ "memberId": 901, "name": "A. Member", "phone": "555-0101", "membershipStartDate": "2026-12-10" }` | `201` member JSON | `400` field validation, `409` duplicate ID |
| `PUT /members/{id}` | `{ "name": "A. Member", "phone": "555-0101", "membershipStartDate": "2026-12-10" }` | `200` complete mutable member representation | `400` validation, `404` |
| `DELETE /members/{id}` | — | `204` empty body | `404`, `409` if borrowing history references the member |

## Tools and reference choices

| Method and path | Request | Success | Errors |
|---|---|---|---|
| `GET /tools` | — | `200` JSON array | `500` |
| `GET /tools/{id}` | — | `200` tool | `404` |
| `POST /tools` | `{ "toolId": 901, "name": "Drill", "category": "Power", "purchaseDate": "2026-12-10", "locationCode": "LOCKER-A" }` | `201` tool JSON | `400` validation or unknown location, `409` duplicate ID |
| `PUT /tools/{id}` | `{ "name": "Drill", "category": "Power", "purchaseDate": "2026-12-10", "locationCode": "LOCKER-A" }` | `200` complete mutable tool representation | `400` validation or unknown location, `404` |
| `DELETE /tools/{id}` | — | `204` empty body | `404`, `409` if borrowing history references the tool |
| `GET /locations` | — | `200` JSON array of `{ "locationCode", "description" }` | `500` |
| `GET /certifications` | — | `200` JSON array of `{ "certificationId", "name" }` | `500` |
| `GET /borrowings` | — | `200` JSON array with composite `id` (`memberId`, `toolId`, `borrowDate`) and `returnDate` | `500` |

`PUT` replaces all mutable fields listed for the resource; no `PATCH` endpoint is advertised. The browser builds the whole mutable representation for `PUT`. Relationship IDs are selected from the current API results, stored as the `<select>` value, and submitted as IDs rather than display labels.

## Atomic member-certification workflow

`POST /register-member-certification` is the browser's member-create operation. It inserts the member and certification assignment in a single service-level transaction. It accepts one JSON object:

```json
{
  "memberId": 902,
  "name": "B. Member",
  "phone": "555-0102",
  "membershipStartDate": "2026-12-10",
  "certificationId": 3,
  "completionDate": "2026-12-10"
}
```

Success is `201` with a confirmation message. Bean-validation failures return `400`; a duplicate member or invalid certification foreign key returns `409`. A failure in the second insert must roll back the first insert. To verify that path against MySQL, use a fresh `memberId`, submit an invalid positive certification ID, then query `member` and `membercertification` for that ID; both counts must be zero. Do not retry with a used ID.

## Error contract

Validation uses the Week 11 error envelope:

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-12-10T10:00:00",
  "errors": [
    { "field": "name", "message": "must not be blank" }
  ]
}
```

Other handled errors return `status` and a user-safe `message`; database implementation details and stack traces are not sent to the browser. `204` has no body. See [`postman/collections/WEBDEV2 Week 14 - ToolShare CRUD.postman_collection.json`](postman/collections/WEBDEV2%20Week%2014%20-%20ToolShare%20CRUD.postman_collection.json) for runnable requests and expected status assertions.

---

# Week 15 - Authentication and Authorization

The application uses a same-origin session cookie. Spring Security creates the `HttpOnly` session cookie; it is `SameSite=Lax` and should be configured `Secure` when served over HTTPS. The browser never stores passwords or session IDs in local storage.

| Method and path | Access | Request and response |
|---|---|---|
| `GET /api/auth/csrf` | Public, safe bootstrap | `200` JSON `{ "headerName", "parameterName", "token" }`; `Cache-Control: no-store` |
| `POST /api/auth/login` | Public login filter; CSRF required | Form URL-encoded `username` and `password`, plus the CSRF header returned above; `200` JSON on success, `401` JSON on invalid credentials |
| `GET /api/auth/me` | Authenticated | `200` JSON `{ "username", "roles" }`; no password/hash fields |
| `POST /api/auth/logout` | Authenticated; CSRF required | CSRF header; `204` after session invalidation and cookie deletion |

Protected ToolShare and Task APIs return JSON `401` for anonymous callers. READER and MANAGER can read; only MANAGER can mutate. An authenticated role denial returns JSON `403`. A missing or invalid CSRF token also returns `403`, with a distinct safe message. All state-changing browser requests use the in-memory token and `credentials: "same-origin"`.

The CSRF token is session-bound and is fetched again after login. Logout invalidates the session; the login page requests a fresh token before another login. No CORS configuration is enabled because the UI and API are same-origin.

Configure local fictional accounts through `APP_READER_USERNAME`, `APP_READER_PASSWORD`, `APP_MANAGER_USERNAME`, and `APP_MANAGER_PASSWORD`. Passwords are checked for a 12–72 UTF-8-byte range and encoded with BCrypt before being placed in the in-memory `UserDetailsService`. These are local test accounts, not a persistent production identity store; do not commit or share the environment values.

---

# Week 17 - Release and Health

The vanilla-JS frontend and API are served from the same origin. The browser uses a relative API base (`/api/toolshare`); no `localhost` backend URL or cross-origin credentialed CORS rule is required in a deployment.

| Method and path | Access | Result |
|---|---|---|
| `GET /api/health/live` | Public | `200` JSON `{ "status": "UP" }` when the process responds; no database check |
| `GET /api/health/ready` | Public | `200` JSON `{ "status": "UP" }` after `SELECT 1`; `503` JSON `{ "status": "DOWN" }` if MySQL is unavailable |

The readiness endpoint returns no connection details. It is not proof of CRUD, view permissions, transaction rollback, or correct data. Those require the database/UAT checks in [`docs/week17/uat.md`](docs/week17/uat.md).

`GET /api/tasks` applies database-backed filtering, sorting, and pagination to `webdev2_task`. The response contains the `content` array and stable page metadata described above. Reads require READER or MANAGER; mutations require MANAGER and a session CSRF token. Task create bodies accept title, description, and completion state; the server generates the task ID.

The database view `v_borrowing_report` is installed for read-only SQL reporting and uses `SQL SECURITY INVOKER`. It is not a separate HTTP endpoint; the dashboard's `GET /api/toolshare/borrowings` response is the borrowing-list API.
