# Testing on Boot 4 (extracts)

TDD rules: skill `tdd`. Levels and thresholds: ADR 0010. Naming: `bonnes-pratiques`.

## Choosing the level
Choose by risk, not by a fixed percentage. Use real PostgreSQL/Redis for concurrency, serialization and
transaction semantics: mocks cannot establish them.

## Security regression matrix
For protected reads and writes, cover anonymous requests, expired sessions, missing authority, wrong owner
and the allowed caller. Exercise the real SecurityFilterChain. For denied writes, assert unchanged persisted
state and no external effect. Keep CSRF enabled and test missing/invalid tokens. Never disable filters to get green.
Assert that errors and logs contain no user text.

## Testcontainers 2
- Artifact `org.testcontainers:testcontainers-postgresql` (every module was renamed), plus `spring-boot-testcontainers`.
- Import `org.testcontainers.postgresql.PostgreSQLContainer` (non-generic); the `containers` package is deprecated.
- Share containers as `@Bean @ServiceConnection` in a `@TestConfiguration`. Use the image versions of ADR 0006.

## Gotchas
- `@MockBean` is removed: use `@MockitoBean` / `@MockitoSpyBean`.
- Prefer `RestTestClient` with `@AutoConfigureRestTestClient` over `TestRestTemplate`.
- `@WebMvcTest` writes need `.with(csrf())`; `@WithMockUser` only authenticates, and does not authenticate a real
  HTTP request to a random-port server.
- `@DataJpaTest`: real database, never H2 (`@AutoConfigureTestDatabase(replace = NONE)`).
- Do not use `@SpringBootTest` for everything.
- Check persisted state, ownership and failure effects, not only the response status.
