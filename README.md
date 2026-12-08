# Discord Voice Tracker Bot

A Discord bot built in Java/Spring Boot that tracks how long each Discord user spends in voice channels, scoped per guild. Voice time is captured passively via a Discord event listener and exposed two ways: Discord slash commands and a REST API documented with OpenAPI/Swagger.

## Tech Stack

- **Language:** Java 21 (Maven)
- **Framework:** Spring Boot 4.0.5
- **Discord Library:** [JDA](https://github.com/discord-jda/JDA) 6.4.1
- **Database:** PostgreSQL 15
- **Persistence:** Spring Data JPA / Hibernate
- **Migrations:** Flyway
- **API Docs:** Springdoc OpenAPI / Swagger UI
- **Infrastructure:** Docker & Docker Compose (multi-stage build)
- **Testing:** JUnit 5, Mockito, AssertJ, Spring Boot Test

## Architecture

Voice time is captured passively via a JDA event listener and exposed through two front doors that read from the same data model — there's no separate read model:

- **Discord side:** slash commands `/perfil` (your own accumulated voice time in the current guild) and `/ranking` (top members by voice time in the current guild).
- **REST side:** paginated guild ranking and per-user profile endpoints, documented via Swagger UI.

### Guild-scoped data model

Discord identity is global; voice time is tracked per guild:

- `users` — global Discord profile (`user_id`, `username`, `user_picture`).
- `guild_stats` — accumulated `total_time` (seconds) per `(user_id, guild_id)` pair.
- `voice_sessions` — one row per open/closed voice session, used to compute session duration.

Schema changes are managed exclusively through Flyway migrations (`src/main/resources/db/migration`) — Hibernate DDL auto-generation is disabled.

### Service layer

- `VoiceSessionService` — join/leave lifecycle for voice sessions; reconciles persisted open sessions against live Discord state on startup.
- `UserService` — creates/updates the global user profile.
- `GuildStatsService` — find-or-create + increment per-guild accumulated time.
- `ProfileService` — builds Discord embed responses for `/perfil` and `/ranking`.

### Error handling

REST error responses follow [RFC 7807](https://www.rfc-editor.org/rfc/rfc7807) `ProblemDetail`, shaped by a single global exception handler.

## Getting Started

### Prerequisites

- JDK 21
- Docker Desktop (for PostgreSQL)
- A Discord bot token ([Discord Developer Portal](https://discord.com/developers/applications))

### 1. Configure environment variables

Copy `.env.example` to `.env` and fill in your values:

```
DB_HOST=localhost
DB_PORT=5432
DB_NAME=voice_tracker_db
DB_USER=admin
DB_PASS=your_password
BOT_TOKEN=your_discord_bot_token
GUILD_TEST_ID=your_test_guild_id   # scopes slash-command registration to one guild in dev
```

> The app always connects to Postgres on port `5432` regardless of `DB_PORT` (used only for the Docker host port mapping), so keep `DB_PORT=5432` for local runs against the Docker container.

### 2. Start PostgreSQL

```bash
docker-compose up -d db
```

### 3. Run the application

```bash
./mvnw spring-boot:run
```

Flyway runs the migrations automatically on startup. The bot should come online in your configured test guild, with `/perfil` and `/ranking` registered there.

### 4. Explore the API

With the app running, open the Swagger UI to browse and try the REST endpoints:

```
http://localhost:8080/swagger-ui/index.html
```

### Running everything in Docker

```bash
docker-compose up --build
```

This builds the app image and runs both containers with `SPRING_PROFILES_ACTIVE=prod` (global slash-command registration).

## Commands

```bash
./mvnw compile                      # compile
./mvnw test                         # run all tests
./mvnw test -Dtest=UserServiceTest  # run a single test class
./mvnw spring-boot:run              # run the app locally
./mvnw clean package                # build the jar (target/)
```

## Test Coverage

Unit tests cover `UserService`, `GuildStatsService`, and `VoiceSessionService` (join/leave lifecycle, stale session handling, guild-scoped accumulation), plus a Spring Boot context smoke test.
