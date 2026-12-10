# Week 14 Known Defects and Verification Gaps

- Live browser/API persistence has not been exercised in this session because `DB_PASSWORD` is not present in the process environment. Controller unit tests mock repositories; they cannot establish MySQL persistence.
- The member-certification rollback path has not been induced through the running Spring endpoint in this session. The existing INFOMAN1 SQL rollback evidence is a separate manual SQL exercise.
- The application has no authentication or CSRF protection configured here; those concerns are outside this Week 14 slice and require the later session/CSRF work.
- The list view currently loads all records and has no pagination or sorting controls. Those are not needed by the current API endpoints, but may be needed if the dataset grows.

The first two items must be resolved and their evidence added under `docs/week14/evidence/` before treating the full laboratory acceptance criteria as complete.
