# Week 14 Checkpoint

## Delivered

- Browser create, read, update, and delete forms/actions for members and tools.
- Relationship options are fetched from the API; Tool location and workflow certification IDs are kept separately from labels.
- Successful creates and updates reload their persisted list; deletes require confirmation and reload state.
- Pending form submissions are guarded against duplicates. Failed values stay in the form. Field errors, `204`, `400`, `404`, `409`, and network recovery are handled safely.
- Member registration in the browser calls the single atomic member-plus-certification endpoint.
- Spring request DTOs apply Bean Validation; referenced records cannot be deleted; failures return a safe error envelope.
- API contract and Postman request collection added.

## Executed verification

The controller tests use mocked repositories, so the listed response codes are actual controller results but do not claim a live HTTP/MySQL round trip. Request-helper tests run the browser script in a small Node VM with a stubbed DOM and fetch.

| Case | Executed result | Observable outcome |
|---|---|---|
| Member create | `201` | Controller saved and returned the member representation |
| Invalid member fields | Bean Validation violations for ID, name, phone, and start date | Invalid request fields are rejected before persistence |
| Duplicate member ID | `409` | No save attempted |
| Member full `PUT` update | `200` | Mutable values updated; ID remains path-owned |
| Update missing member | `404` | No save attempted |
| Delete member with borrowing history | `409` | No delete attempted |
| Delete unreferenced member | `204` | Delete called; no response body expected |
| Tool create with existing location | `201` | Controller saved and returned the tool representation |
| Tool with unknown location | `400` | No save attempted |
| Duplicate tool ID | `409` | No save attempted |
| Tool full `PUT` update | `200` | Mutable values including location updated |
| Update missing tool | `404` | No save attempted |
| Delete unreferenced tool | `204` | Delete called; no response body expected |
| Delete tool with borrowing history | `409` | No delete attempted |
| Atomic member-certification controller success | `201` | One service method call carries both record writes |
| Atomic workflow persistence failure | Exception propagated and mapped to `409` | Controller does not convert the failure to success |
| Successful empty `204` response helper | `null` body | JSON parser was not called |
| Structured API `409` helper response | `409` preserved | Conflict message and details remain available |
| Network failure helper path | No status | Shows connection/retry guidance, not server HTML |

Automated results: `ToolShareControllerTest` and `MemberCertificationControllerTest` — 18 passed, 0 failed; `request.test.cjs` — 3 passed, 0 failed. Java packaging with tests skipped, JavaScript syntax check, and `git diff --check` also passed. Exact commands and the live-test limitation are recorded in [`evidence/verification.md`](evidence/verification.md).

## Not yet executed — live application evidence

The application targets local MySQL database `toolshare_prelim` and reads `DB_PASSWORD` from the process environment. MySQL accepted a TCP connection during this session, but `DB_PASSWORD` was not configured. Therefore the application could not be authenticated and I did not claim browser DevTools requests, persisted CRUD, or endpoint-triggered rollback as executed. Do not treat the mocked controller test or prior INFOMAN1 SQL output as proof of those live cases.

After configuring the password locally (do not commit or paste it into source), start the app and run the Week 14 Postman collection. In DevTools Network, record actual POST/PUT/DELETE methods, request bodies, and response codes. Reload after create/update/delete to verify persistence. For transaction rollback, use a fresh `rollbackMemberId`, submit an invalid certification ID, confirm `409`, then query both tables and record that both counts are zero. Capture the UI outcome and database query result in `evidence/` before submission.

The linked Final Project Handbook redirects to the Moodle login page in this environment, so its private contents were unavailable for inspection.

## Cross-reference

INFOMAN1 Week 14 transaction rationale and earlier SQL evidence: [`../../infoman1/week14/`](../../infoman1/week14/). That evidence is related context, not a substitute for the live endpoint/database verification above.
