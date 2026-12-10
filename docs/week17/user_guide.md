# ToolShare User Guide

## Sign in and roles

Open the application origin and sign in at `/login.html` using the fictional account assigned to you. READER accounts can browse; MANAGER accounts can browse and change data. The server enforces roles even if a control is hidden. Sign out with the **Sign out** button; it invalidates the session. Do not save passwords or session cookies in browser storage or share them.

## Dashboard

The dashboard at `/` shows members, tools, borrowing records, and summary counts. **Reload data** refreshes API-backed lists. Lists can be empty in a newly installed database until a DBA loads approved demo data. Text shown from records is rendered as text, not HTML.

### Members

Managers use **Register a member with certification**. Required fields include the member ID, name, phone, membership date, a certification selected from current API data, and completion date. This action sends one request to the atomic registration endpoint; it does not split the operation into independent writes. Managers can edit a member using the complete mutable PUT representation or cancel the edit. A confirmation names the member before deletion. Members with borrowing history cannot be deleted; a conflict leaves the record and history intact.

### Tools

Managers use **Create tool** and select a storage location loaded from the API. Edit submits all mutable tool fields. Deletion requires confirmation and is rejected if borrowing history references the tool. A failed operation leaves the entered values available for correction.

### Borrowing records and Task Tracker

Borrowing records are read-only on the dashboard. The database view `v_borrowing_report` is for read-only SQL reporting and is not exposed as a separate HTTP route. The dashboard's borrowing list is served by `GET /api/toolshare/borrowings`.

The Task Tracker pages are available at `/tasks`; a manager can open `/tasks/new` to create a task. Tasks persist in MySQL and are also available through `/api/tasks`. The API supports a page number, page size, allowlisted sort field/direction, and optional completed-state filter. The stable response contains content and page metadata. Invalid query fields receive `400`.

## Errors and recovery

- `400`: correct the displayed validation messages and resubmit.
- `401`: sign in again; an expired session presents a sign-in link.
- `403`: the current role cannot perform the operation, or the CSRF token is missing/invalid.
- `404`: the selected record no longer exists; reload the list.
- `409`: the change conflicts with duplicate IDs or related history; preserve the record and correct the selection.
- Network failure: check the service connection and retry; the app does not claim success until the API confirms it.

The public health URLs are for operators, not user workflows. `live` checks process response; `ready` checks only a simple database connection.
