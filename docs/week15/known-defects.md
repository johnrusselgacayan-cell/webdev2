# Week 15 Known Defects and Verification Gaps

- Local browser/API requests were not exercised against MySQL because `DB_USERNAME` and `DB_PASSWORD` were unavailable. MockMvc tests verify the security filter chain and mock repository calls; they do not prove row-level database state. Accordingly, the full Maven suite's `Webdev2ApplicationTests.contextLoads` errors while trying to connect using the unresolved `${DB_USERNAME}` placeholder; the other 28 tests pass when that database-dependent context test is excluded.
- Reader/manager accounts use `InMemoryUserDetailsManager` for the local test-account requirement. They are BCrypt-protected but are recreated from environment variables at startup and are not a persistent production identity store.
- The session store is the default servlet `HttpSession`; a multi-instance deployment would need shared session storage and an appropriate HTTPS cookie policy.
- The Moodle Final Project Handbook redirects to the login page, so its private content was not accessible for review.

No public registration, cross-origin CORS policy, or object ownership model was added: the current ToolShare records are shared community resources, and the UI/API remain same-origin.
