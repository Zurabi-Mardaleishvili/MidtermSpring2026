# UNO CLI

This is a standalone command-line UNO game, packaged as a standard Maven project.
It supports a fuller set of UNO rules - the action cards (Skip, Reverse, Draw
Two), both wild cards, draw/pass play, the UNO call with a missed-call penalty,
round scoring, and multi-round matches played to a target score.

The code is organized into small domain classes (cards, deck, rules, game state,
engine, players, console UI, scoring, multi-round tournament). Gameplay output
goes to the terminal (stdout) while important game events are logged to a file so
the CLI stays readable for players.

**Rules and design:** see [`docs/rules-supported.md`](docs/rules-supported.md)
for the rule-by-rule support list (and the variants used) and
[`docs/final-report.md`](docs/final-report.md) for the project report.

- **Build tool:** Maven (`pom.xml`)
- **Java:** 17+ (built and tested with JDK 21)
- **Tests:** JUnit 5, run by the build tool
- **Logging:** `java.util.logging` to `uno.log`
- **Persistence:** MyBatis + embedded H2 game-history database (see [`docs/database.md`](docs/database.md))
- **Container:** multi-stage `Dockerfile`

## Project Layout

```
pom.xml                         Maven build configuration
Dockerfile                      Multi-stage build + run image
src/main/java/                  Application source
src/test/java/                  JUnit 5 characterization tests
```

## Commands

All commands run from the repository root in a clean terminal. No manual
classpath setup is required.

### Local Build

```bash
mvn compile
```

### Local Test

```bash
mvn test
```

### Package (create runnable jar)

```bash
mvn package
```

This produces a runnable jar at `target/uno-cli.jar` (also runs the tests).
Use `mvn package -DskipTests` to skip tests.

### Local Run

Run the packaged jar. With no `--games` flag the game plays a full match -
rounds repeat until a player reaches the target score (default 500):

```bash
java -jar target/uno-cli.jar --bots 3 --quiet
```

Play a shorter match to a lower target, or a fixed number of rounds:

```bash
java -jar target/uno-cli.jar --bots 3 --target 200 --quiet
java -jar target/uno-cli.jar --bots 3 --games 5 --quiet
```

Or run directly through Maven without packaging:

```bash
mvn exec:java -Dargs="--bots 3 --target 200 --quiet"
```

Interactive game (you play against bots):

```bash
java -jar target/uno-cli.jar --human --bots 2
```

### Docker Build

```bash
docker build -t uno-cli .
```

### Docker Run

```bash
docker run --rm uno-cli --bots 3 --games 1
```

Interactive game in Docker (note `-it` for keyboard input):

```bash
docker run --rm -it uno-cli --human --bots 2 --games 1
```

## Command-Line Options

| Flag         | Description                                  |
|--------------|----------------------------------------------|
| `--bots N`   | Number of bot players (default 3)            |
| `--target N` | Play rounds until a player reaches N points (default 500) |
| `--games N`  | Instead play exactly N rounds (overrides `--target`) |
| `--human`    | Add a human player (interactive)             |
| `--quiet`    | Suppress per-turn CLI output                 |
| `--seed N`   | Fixed RNG seed for reproducible games        |
| `--no-persist`| Do not save this session to the history database |
| `--history`  | Print game history and statistics, then exit |
| `--self-test`| Run quick built-in sanity checks and exit    |
| `--log-file FILE`| Redirect logs to FILE (default: uno.log)          |
| `--log-level LVL` | Set log level (e.g. FINE, INFO, WARNING)             |
| `--help`     | Print usage                                  |

> **Players:** UNO needs 2–4 players. The recommended setups are the default
> three bots or `--human --bots 2`. Two-player bot-vs-bot rounds can occasionally
> cycle and be ended by a safety limit - see the limitations note in
> [`docs/rules-supported.md`](docs/rules-supported.md).

Card input examples (interactive mode):

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

## Logging

Important game events are logged using `java.util.logging`:

- game start
- player turn
- card played
- card drawn
- invalid input
- round / game end

Logs are written to `uno.log` in the working directory (appended across runs)
so they never interfere with player-facing CLI output. Only game data (player
names, card codes, events) is logged. No machine-specific paths.

Override the defaults with command-line flags:

```bash
java -jar target/uno-cli.jar --log-file mygame.log --log-level FINE
```

Or via system properties (note that some shells may require quoting properties with dots):

```bash
java "-Duno.log.file=mygame.log" "-Duno.log.level=FINE" -jar target/uno-cli.jar
```

## Game History & Statistics

Completed sessions are persisted to an embedded **H2** database via **MyBatis**.
Each session stores its players, per-round winners and points, final per-player
scores, the overall winner, and start/end timestamps. The database is created
automatically at `./data/uno-history.mv.db` on first run — no setup required.

View the recorded history and statistics at any time:

```bash
java -jar target/uno-cli.jar --history
```

This prints three reports: **recent games**, **player win counts**, and
**highest scores**. Add `--no-persist` to any game run to skip saving it.

Full details — schema, configuration, credentials handling, and how to run the
persistence tests — are in [`docs/database.md`](docs/database.md).

## Rules

- [`docs/rules-supported.md`](docs/rules-supported.md) - the authoritative,
  rule-by-rule list of what is supported and which variants are used.
- [`docs/final-report.md`](docs/final-report.md) - project report (rules,
  gameplay, architecture, tests, limitations).
- `docs/rules.html` - earlier visual rules summary from the midterm.

During interactive play you choose a card by index or code, type `draw` to draw,
call a color after a wild, and answer `Call UNO? y/n` when you reach one card
(forgetting costs a two-card penalty).

## Midterm Materials

* `docs/midterm-exam.md`: midterm brief
* `docs/rubric.md`: midterm rubric
* `docs/refactoring-report.md`: refactoring report
* `docs/extension-readiness.md`: extension readiness notes
