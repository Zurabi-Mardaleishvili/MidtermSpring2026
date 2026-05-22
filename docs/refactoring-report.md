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

## Behaviors Intentionally Preserved
- All terminal output formats (when not in quiet mode).
- The "UNO!" shout when a player has one card left.
- The specific bot strategy (prioritizing Draw Two, then Skip, then Number cards, then Wilds).
- The penalty for illegal moves or invalid indices.
- The reshuffling logic when the deck is empty.
- Human input flexibility (index or card code).

## Remaining Risks
- **State Coupling**: The `CardEffect` implementations currently interact directly with `GameState` and `ConsoleUI`; more complex effects might require broader state access.
