# Summary

## Project
CST210 Group 13 JavaFX assignment: two-player Gomoku (15×15, 5 in a row) with an optional Item Mode (Bomb, Undo, Freeze, Swap). JDK 21 + Maven, run with `mvn javafx:run`.

## Architecture
```
src/main/java/cst210/
  app/    Main — entry point, window and screen switching
  model/  Stone, Position, Board, Player, ScoreBoard — game data
  mode/   GameMode (abstract), GomokuMode — rule set
  item/   Item (abstract), BombItem, UndoItem, FreezeItem, SwapItem, ItemFactory — power-ups
  logic/  GameController, WinChecker, TurnRecord, GameListener — turn flow and win check
  view/   MenuView, RulesView, GameView, BoardView, EffectLayer, InfoPanel, ItemBar,
          StoneShape, Theme, BoardListener — JavaFX screens and drawing
```
- `model`/`mode`/`item`/`logic` contain no JavaFX; `view` talks to the core through `GameController` and the `GameListener` / `BoardListener` callbacks.
- Full UML and per-method reference: `docs/UML_and_Class_Reference.md` (Chinese: `docs/UML_and_Class_Reference_zh.md`); PNG diagrams in `docs/uml/`.

## Update log
- 2026-12-12: Added `docs/UML_and_Class_Reference.md` (Section 1: overall/package UML diagrams in Mermaid with responsibilities; Section 2: per-class method tables with parameters and outputs). Added this Summary.md.
- 2026-12-12: Exported the 9 UML diagrams as PNG (2x, white background) to `docs/uml/01–09_*.png`. Added Chinese version `docs/UML_and_Class_Reference_zh.md` (same diagrams). English doc now links both.
- 2026-12-12: Fixed: pressing Restart within 1.1 s after a round ended still showed the old round's result window. `GameView.onGameOver` now only shows the result if the round has not been replaced.
- 2026-12-12: Removed Connect6. `Connect6Mode.java` moved to the Recycle Bin; menu mode choice and rules section removed; comments, README, pom name and window title now say Gomoku only. `GameMode` stays abstract so new modes can still be added.
