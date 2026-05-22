# Extension Readiness

## Best Supported Extensions
The design now best supports adding **new card effects**, **smarter bot strategies**, **different user interfaces**, or **custom match configurations**.

## Implementation Details
- **New Card Effects**: We now use the **Command Pattern** for card effects. To add a new effect (like "Draw 10"), you create a new `CardEffect` implementation and update the `Card.getEffect()` factory method. The main game loop remains unchanged.
- **Smarter Bot Strategies**: We use the **Strategy Pattern** for players. To add a smarter bot, you can implement the `Player` interface with a new `SmartBotPlayer` class without touching the game orchestration or human player logic.
- **Different Interfaces**: All UI logic (input and output) is encapsulated in `ConsoleUI`. To replace the CLI with a GUI or a web interface, you could define a `UI` interface and provide a new implementation.
- **Custom Match Configurations**: Player registration and validation are handled by `GameSetup`. This makes it easy to change how players are added (e.g., from a config file or a network socket) without modifying `Main`.

## Remaining Difficulties
The `GameEngine` safety limit is hardcoded; making it configurable would improve flexibility for very long games.
