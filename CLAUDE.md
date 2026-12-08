# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

A Java/Spring Boot Discord bot that tracks how long each Discord user spends in voice channels, scoped per guild. It exposes the same data two ways: Discord slash commands (`/perfil`, `/ranking`) and a REST API (documented via Springdoc/OpenAPI). See `README.md` for the architecture write-up and setup steps, and `NEXT_STEPS.md` (gitignored, local-only) for known limitations and planned work — keep both updated when you make structural changes.

## Commands

Build, run, and test via Maven (wrapper included, no local Maven install needed):

```bash
./mvnw compile                      # compile
./mvnw test                         # run all tests
./mvnw test -Dtest=UserServiceTest  # run a single test class
./mvnw test -Dtest=UserServiceTest#shouldCreateNewUser  # run a single test method
./mvnw spring-boot:run              # run the app locally (needs Postgres + .env, see below)
./mvnw clean package                # build the jar (target/)
```

Docker (app + Postgres 15):

```bash
docker-compose up --build           # runs with SPRING_PROFILES_ACTIVE=prod
```

Local runs require a `.env` (see `.env.example`) with `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS`, `BOT_TOKEN`, and optionally `GUILD_TEST_ID` for scoping slash-command registration to a test guild instead of registering globally.

## Architecture

### Two front doors, one data model

Voice time is captured passively via a JDA event listener and exposed two ways: Discord slash commands and a REST API. Both read from the same `guild_stats`/`users` tables — there's no separate read model.

- **Discord side**: `JDAConfig` builds the JDA client with `GUILD_VOICE_STATES` intent + `VOICE_STATE` cache, registering `ReadyEventListener`, `VoiceEventListener`, `CommandListener`. `ReadyEventListener` registers slash commands to the guild in `discord.guild.test-id` (dev) or globally when that's unset (prod).
- **REST side**: `GuildStatsController` (`/api/v1/guilds/{guildId}/ranking`, paginated) and `UserProfileController` (`/api/v1/users/{userId}/guilds/{guildId}/profile`) read directly from `GuildStatsRepository` rather than going through the service layer used by the Discord path. Each controller implements a corresponding interface in `documentation/` (e.g. `GuildStatsControllerOpenApi`) that carries the Springdoc/OpenAPI annotations — keep endpoint behavior in the controller and API docs in the `documentation` interface, don't mix the two.

### Guild-scoped data model

Discord identity is global; voice time is per-guild:

- `users` — global Discord profile (`user_id`, `username`, `user_picture`).
- `guild_stats` — accumulated `total_time` (seconds) per `(user_id, guild_id)` pair, unique-constrained, indexed on `(guild_id, total_time DESC)` for ranking queries.
- `voice_sessions` — one row per open/closed voice session, `ended_at` is `NULL` while active.

Migrations live in `src/main/resources/db/migration` (Flyway, `V00N__description.sql`). Hibernate DDL auto-generation is disabled (`ddl-auto=none`) — schema changes must go through a new migration, never through entity annotations alone.

### Service layer boundaries

Each service owns exactly one repository — don't reach past a service into another's repository from the Discord-side code path:

- `VoiceSessionService` — join/leave lifecycle for `voice_sessions`. Keeps an in-memory `ConcurrentHashMap` of join instants (session duration is computed from this cache, not re-derived from the DB). Delegates to `UserService` (profile upsert) and `GuildStatsService` (time accumulation) rather than touching their repositories. `syncSessionsWithDiscord(JDA)` runs on startup to reconcile persisted open sessions against who's actually still in voice, restoring or discarding stale rows.
- `UserService` — owns `UserRepository`; creates/updates the global user profile.
- `GuildStatsService` — owns `GuildStatsRepository`; find-or-create + increment per-guild `total_time`.
- `ProfileService` — builds Discord embed responses (`/perfil`, `/ranking`) from `GuildStatsRepository` data via `GuildStatsService`.

The REST controllers bypass this layering and call `GuildStatsRepository` directly (see above) — this is an intentional inconsistency called out in `NEXT_STEPS.md`'s known limitations, not a pattern to copy elsewhere without checking there first.

### Error handling

`GlobalExceptionHandler` (`@RestControllerAdvice`, extends `ResponseEntityExceptionHandler`) is the single place REST error responses are shaped, using RFC 7807 `ProblemDetail` (`spring.mvc.problemdetails.enabled=true`). Add new REST-facing exceptions here rather than handling them ad hoc in controllers. `ResourceNotFoundException` is the existing 404 case; follow its pattern (message-only constructor, mapped to `ProblemDetail` with a `timestamp` property).

### Configuration profiles

`application.properties` holds shared/default config; `application-dev.properties` and `application-prod.properties` override per-profile via `spring.profiles.active` (`SPRING_PROFILES_ACTIVE`, defaults to `dev`). Key difference: `discord.guild.test-id` is set in dev (scopes slash-command registration) and empty in prod (global registration); dev also enables SQL logging.
