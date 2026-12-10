# Week 14 — Full Browser CRUD and Business Workflow

## Form-to-database data flow

The static ToolShare page loads member, tool, borrowing, storage-location, and certification data from `/api/toolshare`. It does not treat a JavaScript array or browser storage as the source of truth. Member and tool cards are rendered from successful API reads. The location selector is populated by `GET /locations`; the member registration selector is populated by `GET /certifications`. Each option keeps the related ID in its `value`; its human-readable code/name is only display text.

The MySQL schema does not declare `AUTO_INCREMENT` for `member.member_id` or `tool.tool_id`. Those IDs are consequently entered for create operations and included in those request DTOs. They are omitted from update bodies: the URL path ID selects the persisted resource, while the body contains every mutable field.

Create and edit use the same resource forms with explicit modes. The selected ID is held in JavaScript state, existing values are loaded from the selected API record, and the ID control is disabled during edit. Cancel resets the form mode without sending a request. Submission prevents the browser's default navigation, checks required values, builds a deliberate payload, disables the form during the pending request, and restores the original control state in `finally`. A failed request keeps the submitted values available for correction or retry.

## HTTP methods and response handling

`POST` creates a resource and returns `201`. `PUT` replaces the complete mutable representation: member `name`, `phone`, and `membershipStartDate`; tool `name`, `category`, `purchaseDate`, and `locationCode`. The ID is immutable and supplied in the path for `PUT`. There is no `PATCH` endpoint, so the client does not send partial representations as if they were complete updates.

The shared request helper branches on status and content type: a `204` returns `null`, JSON responses are parsed as JSON, and other bodies are read as text. It throws an error carrying the response status and structured details for non-2xx responses. Field errors from the Week 11 error envelope are assigned to their matching controls; all messages use `textContent`, never server-provided HTML. A network failure has no HTTP status and produces a retry-oriented message. Reload data provides a recovery action when the backend returns.

The browser uses the confirmed response before showing success and reloads the affected list after mutations. It prevents duplicate form submission while a request is pending. Delete asks for confirmation naming the selected record, uses `DELETE`, and handles the empty `204` response without attempting JSON parsing.

## Validation and integrity

Native browser constraints and client checks help users catch blank or malformed values early, but they are not authoritative. Spring request DTOs use Bean Validation for required fields, positive manually assigned IDs, and database column lengths. Controllers validate that a selected location exists. The database remains the final authority through `NOT NULL`, primary-key, foreign-key, and other schema constraints; `DataIntegrityViolationException` is returned as a safe `409` conflict. Error responses do not disclose SQL details or stack traces.

Member and tool deletion are restricted when borrowing history references the record. The API returns `409` with a helpful message rather than cascading deletion and destroying business history. A concurrent delete is still protected by the database foreign key; that integrity failure is also mapped to `409`.

## Transaction boundary

The browser creates a member through one request to `POST /register-member-certification`; it never performs separate member and certification writes. `MemberCertificationService.registerMemberWithCertification` is the transaction boundary. It inserts the member and then the member-certification row using one Spring-managed transaction. The current schema uses InnoDB for both tables. An exception from the second write propagates out of the service so the transaction manager rolls the first write back. The certification ID is selected from current server data, while the server validates it again against the database foreign key.

The previous INFOMAN1 SQL transaction exercise and evidence are cross-referenced in [`../../infoman1/week14/lecture.md`](../../infoman1/week14/lecture.md). That SQL evidence demonstrates database commit/rollback behavior, but it is not evidence that the new browser/API endpoint was exercised; the endpoint-specific live verification is still pending as recorded in the checkpoint.

## Test interpretation

The controller tests exercise the resource decisions and their response codes with mocked repositories; they are not MySQL integration tests. The Node tests exercise empty `204`, structured error handling, and safe network-failure messaging in the browser request helper. Together they verify the designed method/status/error behavior, not a persisted browser CRUD session. See [`checkpoint.md`](checkpoint.md) and [`evidence/verification.md`](evidence/verification.md) for what was and was not run.
