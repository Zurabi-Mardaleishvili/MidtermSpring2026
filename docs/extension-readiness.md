# Extension Readiness

## Best Supported Extensions
The design now best supports adding **new card effects / card variants**, **smarter bot strategies**, **different user interfaces**, or **custom match configurations**.

## Implementation Details
- **New Card Effects**: Effects are objects (the `CardEffect` interface) and the mapping from a card to its effect lives in `CardEffectFactory`, not in `Card`. To add a new effect you write one `CardEffect` and register it in one place. The turn loop (`GameEngine.playTurn`) calls `effectFactory.effectFor(card)` and never changes.
- **Smarter Bot Strategies**: We use the **Strategy Pattern** for players. To add a smarter bot, implement the `Player` interface with a new `SmartBotPlayer` class without touching the game orchestration or human player logic.
- **Different Interfaces**: All UI logic (input and output) is encapsulated in `ConsoleUI`. To replace the CLI with a GUI or a web interface, you could define a `UI` interface and provide a new implementation.
- **Custom Match Configurations**: Player registration and validation are handled by `GameSetup`. This makes it easy to change how players are added (e.g., from a config file or a network socket) without modifying `Main`.

## Worked Example: Adding a "Draw Five" Card (`+5`)

Suppose we add a colored action card written as `R+5`, `G+5`, `Y+5`, `B+5` that makes the next player draw five cards and lose their turn. Here are the **exact classes that change** and why:

1. **`Card.java`** - card parsing lives here.
   - `getRank()`: add a branch `if (representation.endsWith("+5")) return "DRAW_FIVE";` **before** the `NUMBER` fallback. Without it, `getNumber()` would try to `parseInt("+5")` and crash.
   - `getPoints()`: include `DRAW_FIVE` in the `20`-point action group (or whatever value the variant should score).
2. **`GameState.java`** - `initializeDeck()` must deal the new physical cards, e.g. add `deck.add(c + "+5")` inside the color loop.
3. **`CardEffect.java`** - add a `DRAW_FIVE` effect. It is nearly identical to `DRAW_TWO`/`DRAW_FOUR`: `nextTurn()`, make the victim draw five via `state.drawToHand(victim)`, announce it, `nextTurn()`.
4. **`CardEffectFactory.java`** - register the mapping: `effectsByRank.put("DRAW_FIVE", CardEffect.DRAW_FIVE);`. This is the single switchboard for "rank -> effect".
5. **`CharacterizationTests.java`** - add a `testDrawFiveThroughEngine()` mirroring `testDrawTwoThroughEngine()` to lock in the new behavior.

What **does not** change: `GameEngine` (it asks the factory for the effect), `GameRules` (matching by color and by action type already compares ranks generically, so `R+5` is legal on `G+5`), `Scorer` (it already sums `Card.getPoints()` for any rank), `ConsoleUI`, `Main`, `GameSetup`, and the `Player` implementations. Updating `BotPlayer` to prioritize the new card is optional polish, not a requirement.

## Remaining Difficulties
- **String parsing still lives in `Card`.** Every new card code requires editing the hand-written `if`/`endsWith` chain in `Card.getRank()` (and remembering the ordering trap above). A more change-resistant design would parse a card once into explicit `color` and `rank` fields, but that was kept out of scope to preserve behavior.
- **The `GameEngine` safety limit (`guard < 3000`) is hardcoded**; making it configurable would help very long games.
- **`CardEffect` implementations interact directly with `GameState` and `ConsoleUI`**, so a radically different effect (e.g. one that inspects the deck) may need a wider state API.
