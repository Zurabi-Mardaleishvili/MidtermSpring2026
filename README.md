# Midterm UNO CLI

This is a standalone CLI UNO-like game, packaged as a standard Maven project.

The code is organized into small domain classes (cards, rules, game state, engine,
players, console UI, scoring). Gameplay output goes to the terminal (stdout) while
important game events are logged to a file so the CLI stays readable for players.

- **Build tool:** Maven (`pom.xml`)
- **Java:** 17+ (built and tested with JDK 21)
- **Tests:** JUnit 5, run by the build tool
- **Logging:** `java.util.logging` to `uno.log`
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

Run the packaged jar:

```bash
java -jar target/uno-cli.jar --bots 3 --games 5 --quiet
```

Or run directly through Maven without packaging:

```bash
mvn exec:java -Dexec.args="--bots 3 --games 5 --quiet"
```

Interactive game (you play against bots):

```bash
java -jar target/uno-cli.jar --human --bots 2 --games 1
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
| `--bots N`   | Number of bot players                        |
| `--games N`  | Number of games to play                      |
| `--human`    | Add a human player (interactive)             |
| `--quiet`    | Suppress per-turn CLI output                 |
| `--seed N`   | Fixed RNG seed for reproducible games        |
| `--self-test`| Run quick built-in sanity checks and exit    |
| `--help`     | Print usage                                  |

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

Override the defaults with system properties:

```bash
java -Duno.log.file=mygame.log -Duno.log.level=FINE -jar target/uno-cli.jar
```

## Rules

See `docs/rules.html` for the implemented game rules.

## Midterm Materials

* `docs/midterm-exam.md`: midterm brief
* `docs/rubric.md`: midterm rubric
* `docs/refactoring-report.md`: refactoring report
* `docs/extension-readiness.md`: extension readiness notes
