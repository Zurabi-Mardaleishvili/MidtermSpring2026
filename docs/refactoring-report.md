# Refactoring Report

## Behaviors Characterized
Before refactoring, I characterized the following behaviors:
- Matching by color (e.g., R5 on R2).
- Matching by number (e.g., G5 on R5).
- Matching by action type (e.g., GS on RS).
- Wild and Wild Draw Four behavior (playable on anything, calls a color).
- Action card effects (Skip, Reverse, Draw Two).
- Scoring (Number cards = value, Action = 20, Wild = 50).
- Penalty for illegal moves (draw card and skip turn).
- Drawing from the deck (and reshuffling discard pile).

In a later pass the effect and scoring characterization was strengthened so it
runs the cards *through the engine*, not just the rule layer (see
`CharacterizationTests`):
- Skip, Reverse, Draw Two, and Wild Draw Four are each played through a single
  `GameEngine.playTurn()` and the resulting turn order, direction, victim hand
  size, and called color are asserted.
- Scoring is verified end-to-end: the winner receives the summed point value of
  the other players' hands.
- The invalid-index quirk (out-of-range choice costs a penalty card and the
  turn) is now captured as an explicit test.

## Worst Design Problems Found
1. **Monolithic Design**: Almost all logic was in the `Main.java` file within a few static methods.
2. **Global Mutable State**: Variables like `deck`, `discard`, `hands`, and `currentPlayer` were static globals, making it impossible to test components in isolation.
3. **Primitive Obsession**: Cards were represented solely as Strings ("R5", "W4"), leading to duplicated parsing logic throughout the code.
4. **Mixed Responsibilities**: Game rules, state management, bot strategy, and console I/O were all tangled together in the `playGame` loop.
5. **Logic Duplication**: Legal play checks were duplicated in `isLegal`, `chooseBotCard`, and the main game loop.

## Refactorings Performed
1. **Extracted `Card` class**: Encapsulated card representation and provided methods for `getColor()`, `getRank()`, `getPoints()`, and `isWild()`. Added a polymorphic `getEffect()` method.
2. **Extracted `GameState` class**: Moved all game-related state (deck, players, hands, scores) into a single object.
3. **Extracted `GameRules` class**: Centralized the `isLegal` logic to ensure consistency.
4. **Extracted `ConsoleUI` class**: Moved all terminal output AND input logic (ask card, ask color, ask play drawn) into this class.
5. **Introduced `Player` Interface and Strategy**: Created `HumanPlayer` and `BotPlayer` to encapsulate decision-making logic. The bot's specific play strategy was moved from `Main` to `BotPlayer`.
6. **Introduced `CardEffect` Pattern**: Replaced the complex `if-else` chain for card effects (SKIP, REVERSE, etc.) in the main loop with a polymorphic `CardEffect` interface and implementations.
7. **Extracted `GameEngine` class**: Moved the high-level `playGame` orchestration from `Main` to `GameEngine`, allowing the game to be run independently of the CLI entry point.
8. **Simplified `Main`**: The `Main` class now only handles CLI argument parsing and initial setup, delegating the actual game logic to `GameEngine` and player setup to `GameSetup`.
9. **Extracted `GameSetup` class**: Centralized player registration and validation logic, further decoupling the game startup from the CLI.
10. **Extracted `Scorer` class**: Moved the end-of-round scoring loop out of `GameEngine` into a focused `Scorer.scoreRound(state, winnerIndex)`, so scoring can be read and tested on its own.
11. **Moved effect creation into `CardEffectFactory`**: Replaced `Card.getEffect()` with a `CardEffectFactory` that maps a rank to its `CardEffect`. `Card` no longer depends on `CardEffect`, and adding a card variant means registering one entry instead of editing `Card`.
12. **Reduced mutable state exposure in `GameState`**: Removed the getters that handed out the internal `hands`, `deck`, `discard`, and `scores` collections. Callers now use intent-revealing operations (`drawToHand`, `addToHand`, `addToScore`, `getHand` returns an unmodifiable view, `getScores` returns a copy) and `getPlayerCount`/`getPlayer`/`getPlayerName` instead of `getPlayers()`.
13. **Extracted `GameEngine.playTurn()`**: Split a single turn out of `playGame()`'s loop so one turn (and therefore each action-card effect) can be executed directly in tests without running an entire game.

## Behaviors Intentionally Preserved
- All terminal output formats (when not in quiet mode).
- The "UNO!" shout when a player has one card left.
- The specific bot strategy (prioritizing Draw Two, then Skip, then Number cards, then Wilds).
- The penalty for illegal moves or invalid indices.
- The reshuffling logic when the deck is empty.
- Human input flexibility (index or card code).

## Remaining Risks
- **State Coupling**: The `CardEffect` implementations currently interact directly with `GameState` and `ConsoleUI`; more complex effects might require broader state access.
- **Card parsing**: Card semantics are still derived from string codes via an `if`/`endsWith` chain in `Card`. Adding a new card code means editing that chain (and respecting its ordering), as documented in `docs/extension-readiness.md`.
- **`GameState` setup surface**: `setUpCard` and `addToHand` exist partly to let tests build a known position. They are intentionally simple, but they are mutation points that a future invariant (e.g. validating the top card) would need to guard.
