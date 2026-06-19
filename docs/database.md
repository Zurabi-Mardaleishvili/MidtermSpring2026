# Database & Persistence (Assignment 5)

This document describes how UNO game history is persisted and queried.

## Summary

| Concern              | Choice                                                           |
|----------------------|------------------------------------------------------------------|
| Database             | **H2** - embedded, file-based for the app, in-memory for tests   |
| Persistence framework| **MyBatis 3.5.16** (SQL mapper with DAO-style mapper interfaces) |
| Schema setup         | `src/main/resources/db/schema.sql`, run automatically on startup |
| Configuration        | `src/main/resources/db/database.properties`, fully overridable   |
| Credentials          | Not in source - resolved from system properties / env at runtime |

MyBatis is one of the persistence frameworks explicitly allowed by the
assignment. SQL lives entirely in the mapper XML files; game logic never
contains raw SQL.

## Why H2 + MyBatis

- **H2** needs zero installation. In file mode it creates `./data/uno-history.mv.db`
  on first run; in memory mode it gives every test a private, throwaway database.
  The schema uses only portable SQL, so the same setup works on
  SQLite/PostgreSQL/MySQL by changing the connection settings (see below).
- **MyBatis** keeps SQL in versioned mapper files and exposes typed mapper/DAO
  interfaces. The repository orchestrates mappers inside transactions, so the
  rest of the codebase depends only on `GameHistoryRepository` and plain model
  objects — never on SQL, JDBC, or sessions.

## Schema

Defined in [`src/main/resources/db/schema.sql`](../src/main/resources/db/schema.sql).
Four tables model the required entities and relationships:

```
players (id, name UNIQUE, created_at)
   ▲                ▲
   │ winner         │ player
   │                │
games (id, started_at, ended_at, total_rounds, seed, winner_player_id -> players)
   ▲
   │ game
   ├── rounds (id, game_id -> games, round_number, winner_player_id -> players, points)
   └── scores (id, game_id -> games, player_id -> players, total_score, is_winner)
```

- **players**: one row per unique name. The same `Bot1`/`You` across many
  games maps to one player so statistics accumulate over time.
- **games**: one completed CLI session: start/end **timestamps**, number of
  rounds played, RNG seed, and the overall **winner** (highest total score).
- **rounds**: each round that ended with a winner, plus the points scored.
- **scores**: each player's final per-game score, with the winner flagged.

Foreign keys enforce the relationships; `rounds`/`scores` cascade-delete with
their game. The script is idempotent (`CREATE TABLE IF NOT EXISTS`), so it runs
safely on every startup. no manual migration step is required.

## Configuration & credentials

Defaults live in
[`src/main/resources/db/database.properties`](../src/main/resources/db/database.properties)
and are **non-secret** (H2's built-in `sa` account with an empty password on a
local file). No real credentials are committed.

Every value can be overridden at runtime **without editing source**, in this
priority order (highest first):

1. system properties: `-Duno.db.url`, `-Duno.db.user`, `-Duno.db.password`, `-Duno.db.driver`
2. environment variables: `UNO_DB_URL`, `UNO_DB_USER`, `UNO_DB_PASSWORD`, `UNO_DB_DRIVER`
3. the defaults in `database.properties`

Example: point the game at PostgreSQL with credentials supplied by the
environment (never hard-coded):

```bash
export UNO_DB_DRIVER=org.postgresql.Driver
export UNO_DB_URL="jdbc:postgresql://localhost:5432/uno"
export UNO_DB_USER="$PG_USER"
export UNO_DB_PASSWORD="$PG_PASSWORD"
java -jar target/uno-cli.jar --bots 3 --games 1
```

(Using a non-H2 database also requires that JDBC driver on the classpath.)

## Persisting game results

Persistence happens automatically. After a session finishes, the game is saved
with its players, per-round winners/points, final per-player scores, the overall
winner, and start/end timestamps:

```bash
java -jar target/uno-cli.jar --bots 3 --games 5
# ... -> "Saved to history as game #7 (run with --history to view statistics)."
```

Disable saving for a throwaway run:

```bash
java -jar target/uno-cli.jar --bots 3 --games 1 --no-persist
```

Internally the flow is: `GameEngine.playGame()` returns each round's outcome ->
`GameRecorder` collects rounds and computes the winner -> `GameHistoryRepository`
writes the whole game graph in one transaction via the MyBatis mappers.

## Viewing history & statistics (report mode)

Run with `--history` (alias `--stats`) to print all three reports and exit:

```bash
java -jar target/uno-cli.jar --history
```

Example output:

```
=== Recent Games (latest 10) ===
  #2  2026-06-19 20:46  rounds=1  winner=Bot1
       scores: Bot1 65*, Bot2 0
  #1  2026-06-19 20:45  rounds=1  winner=Bot2
       scores: Bot2 77*, Bot1 0, Bot3 0

=== Player Win Counts ===
  Bot1         wins=1  games=2
  Bot2         wins=1  games=2
  Bot3         wins=0  games=1

=== Highest Scores (top 10) ===
  Bot2         77  (game #1, 2026-06-19 20:45)
  Bot1         65  (game #2, 2026-06-19 20:46)
```

The three required reports map to mapper queries:

| Report           | Mapper query                                  |
|------------------|-----------------------------------------------|
| Recent games     | `GameMapper.findRecentGames`                  |
| Player win count | `StatsMapper.winCountsByPlayer`               |
| Highest scores   | `StatsMapper.highestScores`                   |

## Running the persistence tests

```bash
mvn test
```

The persistence tests live in
[`src/test/java/com/midterm/uno/persistence`](../src/test/java/com/midterm/uno/persistence):

- `GameHistoryRepositoryTest`: saves a full game graph and verifies the rounds,
  scores, winner flag, and all three report queries.
- `PlayerMapperTest`: exercises the DAO directly: insert, generated keys,
  lookup, and the unique-name constraint behind "find or create".

Each test runs against its **own isolated in-memory H2 database**
(`jdbc:h2:mem:uno_test_<uuid>`), created and torn down per test. The tests
exercise the real schema, mappers, and SQL, and depend on **no** developer
machine state or pre-existing database.

## Where things live

```
src/main/resources/db/schema.sql             schema / setup script
src/main/resources/db/database.properties    non-secret default connection settings
src/main/resources/mybatis-config.xml        MyBatis configuration
src/main/resources/mappers/*.xml             SQL mapper definitions
src/main/java/com/midterm/uno/persistence/   model, mappers, repository, recorder, reporter
src/test/java/com/midterm/uno/persistence/   persistence tests (isolated H2)
```
