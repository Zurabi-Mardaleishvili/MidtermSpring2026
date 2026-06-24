# Supported UNO Rules

This document lists which rules from
[`Final_Project_UNO_rules_reference.md`](Final_Project_UNO_rules_reference.md)
are implemented, and records every variant or simplification this project uses.
Each row points at the class that owns the behavior and the test that proves it.

## Summary Table

| Reference rule | Status | Implemented in | Tested in |
|----------------|--------|----------------|-----------|
| Deck composition (108 cards) | ✅ Full | [`Deck.standard()`](../src/main/java/Deck.java) | `DeckCompositionTest` |
| Legal play validation | ✅ Full | [`GameRules.isLegal()`](../src/main/java/GameRules.java) | `LegalPlayTest`, `CardTest` |
| Skip | ✅ Full | [`CardEffect.SKIP`](../src/main/java/CardEffect.java) | `ActionCardTest` |
| Reverse | ✅ Full (2-player = Skip) | [`CardEffect.REVERSE`](../src/main/java/CardEffect.java) | `ActionCardTest` |
| Draw Two | ✅ Full (no stacking) | [`CardEffect.DRAW_TWO`](../src/main/java/CardEffect.java) | `ActionCardTest` |
| Wild | ✅ Full | [`GameEngine.playTurn()`](../src/main/java/GameEngine.java) | `ActionCardTest` |
| Wild Draw Four | ✅ Full (no challenge) | [`CardEffect.DRAW_FOUR`](../src/main/java/CardEffect.java) | `ActionCardTest` |
| Draw / Pass | ✅ Full ("draw one, optionally play") | [`GameEngine.playTurn()`](../src/main/java/GameEngine.java) | `DrawPassTest` |
| UNO call & missed-UNO penalty | ✅ Full | [`GameEngine.handleUnoCall()`](../src/main/java/GameEngine.java) | `UnoCallPenaltyTest` |
| Round scoring | ✅ Full | [`Scorer.scoreRound()`](../src/main/java/Scorer.java) | `ScoringTest` |
| Multi-round to target score | ✅ Full | [`Tournament`](../src/main/java/Tournament.java) | `TournamentTest` |

Card codes used throughout: colors `R Y G B`; numbers `0`–`9`; `S` Skip,
`R` Reverse, `+2` Draw Two; `W` Wild, `W4` Wild Draw Four (for example `R5`,
`GS`, `B+2`, `W`, `W4`).

## Deck Composition

A standard 108-card deck is built by `Deck.standard()`:

- four colors (red, yellow, green, blue)
- one `0` and two each of `1`–`9` per color
- two Skip, two Reverse, two Draw Two per color
- four Wild and four Wild Draw Four

`DeckCompositionTest` asserts the total and every per-card count.

## Legal Play Validation

`GameRules.isLegal(card, upCard, calledColor)` accepts a play when **any** of
these hold:

- the card color matches the active color (the up card's color, or the called
  color after a wild)
- the card number matches the up card number
- the card action type matches the up card action type (Skip on Skip, etc.)
- the card is a Wild or Wild Draw Four (always playable)

Anything else is rejected. Number cards do **not** match action cards.

## Starting Card (variant)

When a round is dealt ([`GameState.resetGame()`](../src/main/java/GameState.java)):

- **If the first up card is a Wild or Wild Draw Four, it is discarded and a new
  starting card is drawn** until a non-wild card appears.
- **If the first up card is an action card (Skip / Reverse / Draw Two), no
  effect is applied.** It only sets the starting color and rank; the first
  player plays on it normally.

This is one of the documented options allowed by the reference.

## Skip

The next player loses their turn (`CardEffect.SKIP` advances the turn twice).

## Reverse (2-player variant)

Reverse flips the play direction. **In a two-player game, Reverse acts like a
Skip** - the direction flips and the turn returns to the player who played it,
so the opponent effectively loses a turn. Both the 3-player and 2-player cases
are covered by `ActionCardTest`.

## Draw Two (no stacking)

The next player draws two cards and loses their turn; play continues with the
following player. **Stacking Draw Two cards is not implemented** - the penalty
is always applied to the immediate next player.

## Wild

The player who plays a Wild chooses the next active color
(`Player.callColor`). That color drives all subsequent legal-play checks until
another color-setting card is played. The next player takes a normal turn.

## Wild Draw Four (no challenge)

The player chooses the next active color, the next player draws four cards and
loses their turn, and play continues with the following player. **The optional
"challenge" rule is not implemented**, and the game does not restrict when a
Wild Draw Four may be played (it is always a legal play).

## Draw / Pass Behavior (variant)

This project uses the **"draw one card, then play it immediately if it is legal,
otherwise pass"** variant:

- On their turn a player with no card they wish to play draws exactly one card.
- If the drawn card is legal, the player **may** play it immediately
  (bots always do; the human is asked `Play drawn card? y/n`).
- Otherwise the turn passes to the next player.

Both branches are covered by `DrawPassTest`.

## UNO Call & Missed-UNO Penalty (timing rule)

- **Detection:** `GameState.isAtUno(index)` is true when a player holds exactly
  one card.
- **Call:** immediately after a play that leaves a player with one card, the
  engine asks that player to call UNO (`Player.callUno`). Bots always call; the
  human is prompted `Call UNO? y/n`.
- **Penalty:** if the player does **not** call UNO at that moment, they are
  caught and **draw two penalty cards** before play continues.

The timing rule is therefore: *the UNO call is required at the instant the
one-card state is created; missing it is penalized right away, before the next
player acts.* `UnoCallPenaltyTest` proves detection, the no-penalty path, and
the 2-card penalty.

## Round End & Scoring

A round ends when a player empties their hand. The round winner receives the
sum of the point values of all cards still held by the other players
(`Scorer.scoreRound`). Card values: number cards = face value; Skip / Reverse /
Draw Two = 20; Wild / Wild Draw Four = 50.

## Multi-Round Game Target

`Tournament` plays rounds until a player reaches the target score (default
`500`, set with `--target N`). The final winner is the highest scorer once the
target is reached. A fixed-length session of exactly `N` rounds is also
available with `--games N`. `TournamentTest` covers target detection, the
leader/winner determination, and round counting.

## Acceptable Simplifications Used

- **Simple bot AI** - bots prefer Draw Two, then Skip, then number cards, then
  wilds, and always call UNO. See [`BotPlayer`](../src/main/java/BotPlayer.java).
- **Text-only CLI** interaction.
- **No Wild Draw Four challenge** and **no draw-card stacking**.
- **Configurable target score** (default 500).
- **Deterministic deck setup for tests** - tests build known positions directly
  on `GameState` rather than shuffling.

## Known Limitations

- **Two-player bot-vs-bot rounds can occasionally cycle.** A per-round safety
  limit (3000 turns in `GameEngine.playGame`) ends such a round with no winner
  and no score; the match then continues. Games with three or more players
  terminate reliably (verified across many seeds). The recommended setups are
  the default three bots, or `--human --bots 2` (three players total).
- When both the draw pile and discard pile are empty, a drawn card falls back to
  a Wild so play can always continue.
