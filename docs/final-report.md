# Final Report — UNO CLI

This report explains what the project does, how it is played, how it is
structured, what is tested, and what limitations remain. It is the narrative
companion to [`docs/rules-supported.md`](rules-supported.md), which is the
authoritative rule-by-rule reference.

## 1. What UNO Rules Are Implemented

All ten rule areas from the feature menu are implemented:

1. **Correct deck composition** — a full 108-card deck (`Deck.standard()`).
2. **Legal play validation** — match by color, number, or action type; wilds
   always legal; illegal plays rejected (`GameRules.isLegal`).
3. **Skip** — next player loses their turn.
4. **Reverse** — flips direction; acts like Skip in a 2-player game.
5. **Draw Two** — next player draws two and loses their turn.
6. **Wild** — player chooses the active color, which drives later legality.
7. **Wild Draw Four** — chooses color, next player draws four and is skipped.
8. **Draw / Pass** — draw one card, optionally play it if legal, otherwise pass.
9. **UNO call & missed-UNO penalty** — one-card state detected, call required,
   two-card penalty if missed.
10. **Round scoring & multi-round target** — winner scores opponents' remaining
    cards; rounds repeat until a target score (default 500); a final winner is
    crowned.

The exact variants (2-player Reverse, no stacking, no Wild Draw Four challenge,
starting-card handling, UNO timing rule) are listed in
[`docs/rules-supported.md`](rules-supported.md).

## 2. How The Game Is Played From The CLI

Build and run (full instructions in [`README.md`](../README.md)):

```bash
mvn package
java -jar target/uno-cli.jar --human --bots 2
```

- Each turn the game prints the up card (and any called color) and your hand,
  labelled by index: `You hand: 0:R5 1:GS 2:W`.
- Enter a **card index** (`0`) or a **card code** (`R5`) to play it, or type
  `draw` to draw a card.
- After a Wild you are asked to call a color (`R/Y/G/B`).
- If a card you choose is not legal, the prompt explains and asks again, so a
  mistyped move never crashes the game or wastes a turn.
- When you are reduced to one card you are asked `Call UNO? y/n`. Forgetting to
  call costs a two-card penalty.
- Play continues round after round; running scores are shown after each round
  until someone reaches the target and is declared the match winner.

Useful flags: `--bots N`, `--target N`, `--games N`, `--quiet`, `--seed N`,
`--no-persist`, `--history`, `--self-test`, `--help`.

A non-interactive demonstration (all bots, reproducible) is:

```bash
java -jar target/uno-cli.jar --bots 3 --seed 3
```

## 3. How The Architecture Separates Game Logic From CLI Interaction

The rules live in plain classes that never read the console, so they can be
tested directly:

| Concern | Class | Notes |
|---------|-------|-------|
| Card identity / values | `Card` | color, rank, number, points |
| Deck contents | `Deck` | the 108-card composition |
| Legality | `GameRules` | pure function, no state |
| Mutable game state | `GameState` | hands, deck, discard, scores, turn order |
| Card effects | `CardEffect` / `CardEffectFactory` | Skip / Reverse / Draw Two / Draw Four |
| One round | `GameEngine` | turn loop, UNO enforcement, win detection |
| Scoring | `Scorer` | sum of opponents' cards |
| Multi-round match | `Tournament` | plays rounds to a target, tracks outcomes |
| Players | `Player`, `HumanPlayer`, `BotPlayer` | decisions behind one interface |
| Console I/O | `ConsoleUI` | the **only** class that prints/reads |

The key seam is the `Player` interface and `ConsoleUI`. `GameEngine` and
`Tournament` ask a `Player` for decisions and hand display text to a
`ConsoleUI`; they never touch `System.in`/`System.out` directly. A `HumanPlayer`
delegates to `ConsoleUI`, while a `BotPlayer` (and the tests' `ScriptedPlayer`)
decide in-process. This is why every rule can be exercised by constructing a
`GameState`, adding cards, and calling `engine.playTurn()` — no console needed.
The CLI is one consumer of the rules, not the home of the rules.

`Main` only parses flags, wires the objects together, and forwards completed
rounds to the optional persistence layer (`GameRecorder`); a database failure is
logged and never interrupts play.

## 4. What Tests Were Added

Tests run with `mvn test` (JUnit 5). The suite is organized by rule area and
shares two small helpers — `ScriptedPlayer` (deterministic decisions) and
`TestSupport` (known 2-/3-player positions and a quiet UI):

- `CardTest` — color/rank/number parsing, wild detection, point values.
- `DeckCompositionTest` — 108 cards and every per-card count.
- `LegalPlayTest` — match by color/number/action, wilds, called color, and
  rejection of illegal plays.
- `ActionCardTest` — Skip, Reverse (3-player **and** 2-player), Draw Two, Wild
  (including that the chosen color drives later legality), and Wild Draw Four,
  each driven through `GameEngine`.
- `DrawPassTest` — drawing then passing, and drawing then playing the drawn card.
- `UnoCallPenaltyTest` — one-card detection, calling UNO (no penalty), and the
  missed-call two-card penalty.
- `ScoringTest` — the scorer in isolation and a full round win through the engine.
- `TournamentTest` — target detection and leader, a real multi-round match that
  plays until the target is reached, and fixed-round counting.
- `EngineRobustnessTest` — out-of-range and illegal choices cost a penalty card
  and the turn instead of crashing.
- `com.midterm.uno.persistence.*` — the pre-existing MyBatis/H2 history tests.

Total: **41 tests, all passing.** No tests are skipped or disabled.

## 5. What Limitations Remain

- **Two-player bot-vs-bot rounds can occasionally cycle.** A per-round safety
  limit ends such a round with no winner; the match continues. Three or more
  players terminate reliably (verified across many seeds). See the limitations
  section of [`docs/rules-supported.md`](rules-supported.md).
- **Bot strategy is intentionally simple** (a fixed card-preference order); it
  is not an optimal opponent.
- **No Wild Draw Four challenge and no draw-card stacking** — both are listed in
  the reference as optional/variant rules.
- **Single shared discard reshuffle** — when the draw pile empties it is
  refilled from the discard pile; if both are empty a Wild is supplied so play
  can always proceed (a rare degenerate case).
- The human interface is text-only and single-machine; there is no networked or
  GUI play.
