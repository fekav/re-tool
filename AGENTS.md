# AGENTS.md

## Project context

- Hobby project under a hard refactoring. Historical commits and client/backward compatibility do not matter: rename, restructure, and replace freely instead of preserving old APIs or layouts.
- Quarkus service on Java 25 with Neo4j. Build and test with `./gradlew test`.
- One bounded context, `io.fekav.req`, split into the ingestion, classification, extraction, and resolution slices over a shared model.

## Agent skills

### Issue tracker

No issue tracker. Do not create GitHub issues, `.scratch/` tickets, or tracker entries. See `docs/agents/issue-tracker.md`.

### Domain docs

Single-context: `GLOSSARY.md` at the repo root plus `docs/adr/`. See `docs/agents/domain.md`.
