# Final Application User Guide

The final application is served from one origin. Sign in at `/login.html` using the assigned fictional account:

- **READER** can view the member, tool, borrowing, and Task Tracker data.
- **MANAGER** can view and make supported changes. The server verifies roles; hiding a button does not grant authorization.

On the ToolShare dashboard, reload to refresh current data. Managers can create a member with a certification in one atomic operation, edit full mutable member fields, and create/edit tools using a storage location loaded from the API. Input validation is shown beside the fields; errors do not claim success. Deleting a member/tool asks for confirmation and is rejected if borrowing history references it.

Borrowing records are read-only to application users. The database report view is installed for read-only SQL/report access; it is not a separate dashboard HTTP route. The Task Tracker is at `/tasks`; managers can use `/tasks/new`. Tasks persist in MySQL and `/api/tasks` supports page, size, allowlisted sort/direction, and optional completed-state filtering.

Error recovery:

- `400`: correct the field/query information and retry.
- `401`: sign in again.
- `403`: the role is insufficient or the CSRF token is invalid.
- `404`: reload because the selected item no longer exists.
- `409`: review duplicate ID or related-record history; no cascade delete occurs.
- Network failure: restore the service connection and retry; submitted input remains available.

Sign out to invalidate the session. Do not share passwords, session cookies, CSRF values, or screenshots containing account details.
