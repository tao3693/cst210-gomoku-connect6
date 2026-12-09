# Gomoku & Connect6 (JavaFX)

CST210 Object-Oriented Programming Java - Group 13 assignment.

A two-player board game on one computer with two rule sets (Gomoku and
Connect6) and an optional **Item Mode** that adds four power-ups: Bomb, Undo,
Freeze and Swap.

## Requirements

- JDK 21
- Maven (already included in IntelliJ IDEA and Eclipse)
- JavaFX is downloaded by Maven; nothing else needs to be installed.

## How to run

**Command line**: open this folder and run

```
mvn javafx:run
```

**IntelliJ IDEA**: File > Open > choose this folder. In the Maven panel,
double-click `Plugins > javafx > javafx:run`.

**Eclipse**: File > Import > Maven > Existing Maven Projects > choose this
folder. Right-click the project > Run As > Maven build... > Goals: `javafx:run`.

## How to play

| | Gomoku | Connect6 |
|---|---|---|
| Board | 15 x 15 | 19 x 19 |
| Stones per turn | 1 | Black's first turn 1, then 2 |
| Win | 5 or more in a row | 6 or more in a row |

- Choose a mode on the menu, tick **Item Mode** if you want items, and press **Start Game**.
- Black moves first. Click an empty point to place a stone. A faded stone shows
  where it will go, and a red dot marks the newest stone.
- A line can go across, down or diagonally. If the board fills up and nobody has
  a line, the round is a draw.
- **Restart** starts a new round. The score is kept until you go back to the menu.
- **How to Play** opens the rules at any time; **Back** returns to your game.

### Item Mode

After every 2 turns you play, you receive a random item. Your bag holds at most 3.

| Item | Effect | How to use |
|---|---|---|
| Bomb | Remove one opponent stone | Click the item, then an opponent stone |
| Undo | Take back the stones the opponent placed last turn | Click the item |
| Freeze | The opponent skips their next turn | Click the item |
| Swap | Swap one of your stones with an opponent stone | Click the item, then your stone, then an opponent stone |

- Use at most one item per turn, and only **before** placing your first stone.
- Using an item does not count as one of your stones.
- If a Swap completes a line, that player wins at once. If both players get a
  line, the player who used Swap wins.
- Undo is greyed out if the opponent placed nothing last turn (for example, they were frozen).
- Freeze cannot be used on a player who is already frozen.
- While aiming an item, right-click or press **Esc** to cancel.

## Project structure

```
src/main/java/cst210/
  app/    Main                                  starts the program, switches screens
  model/  Stone, Position, Board, Player, ScoreBoard
  mode/   GameMode (abstract), GomokuMode, Connect6Mode
  item/   Item (abstract), BombItem, UndoItem, FreezeItem, SwapItem, ItemFactory
  logic/  GameController, WinChecker, TurnRecord, GameListener (interface)
  view/   MenuView, RulesView, GameView, BoardView, EffectLayer, InfoPanel,
          ItemBar, StoneShape, Theme, BoardListener (interface)
```

The `model`, `mode`, `item` and `logic` packages hold the game rules and do not
use JavaFX. The `view` package only draws the screens and passes clicks to
`GameController`.
