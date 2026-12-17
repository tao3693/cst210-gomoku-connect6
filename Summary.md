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
          MoveRecord, StoneShape, Theme, BoardListener — JavaFX screens and drawing
src/main/resources/cst210/view/newsprint.css — style sheet for the view
```
- `model`/`mode`/`item`/`logic` contain no JavaFX; `view` talks to the core through `GameController` and the `GameListener` / `BoardListener` callbacks.
- Look: newspaper game column (grey paper, black ink, one red; Franklin Gothic / Georgia system fonts). Colours and fonts in `Theme`, borders and hover states in `newsprint.css`.
- Full UML and per-method reference: `docs/UML_and_Class_Reference.md` (Chinese: `docs/UML_and_Class_Reference_zh.md`); PNG diagrams in `docs/uml/`.

## Update log
- 2026-12-12: Added `docs/UML_and_Class_Reference.md` (Section 1: overall/package UML diagrams in Mermaid with responsibilities; Section 2: per-class method tables with parameters and outputs). Added this Summary.md.
- 2026-12-12: Exported the 9 UML diagrams as PNG (2x, white background) to `docs/uml/01–09_*.png`. Added Chinese version `docs/UML_and_Class_Reference_zh.md` (same diagrams). English doc now links both.
- 2026-12-12: Fixed: pressing Restart within 1.1 s after a round ended still showed the old round's result window. `GameView.onGameOver` now only shows the result if the round has not been replaced.
- 2026-12-12: Removed Connect6. `Connect6Mode.java` moved to the Recycle Bin; menu mode choice and rules section removed; comments, README, pom name and window title now say Gomoku only. `GameMode` stays abstract so new modes can still be added.
- 2026-12-12: UI redesign (newspaper game column). Board drawn as a printed diagram: flat stones with move numbers, heavy frame, red pen loop on the newest stone, item targets and the winning five (drawn once, no endless blinking), red cross left where a stone was removed. Game screen: masthead with double rule; right column with turn plate, turn/stone cells, hint, score, item tiles with drawn icons, and new `MoveRecord` move list. Menu: front-page layout with a replayed demo game (finite animation). Rules page: two-column article. Added `newsprint.css`; `Theme` now holds colours, font choice and an icon helper. Item icons are now SVG path data (`Item.getIcon()`), item colours changed to the new palette; `GameController.ITEM_INTERVAL` made public so the view no longer hard-codes 2.
- 2026-12-12: Review fixes and trimming. Removed the result window (the right column shows "BLACK WINS!" and a red Play Again button; the circled five stays visible; the Restart guard is kept). Item messages moved from over the board into a note area in the right column. Removed unneeded text: menu subtitle, course line, repeated "Gomoku" heading, rule summary and explain line; game "Item Mode" tag, always-1 "Stones to place" cell, per-player item counts, normal-turn hints and "Game over." line; target hints in the rules item list. Score is now at the bottom at 72px. Primary buttons are spot red. Bomb icon drawn in ink. Move record marks swapped stones (new colour, red outline). Column rule between board and side column; framed board on the menu; rules columns use the full width; grey font smoothing. Applied reviewed wording: "red circle" (rules page, README) and the Undo description.
- 2026-12-12: Design review round 2. The note area moved into the ruled turn row beside the turn number (fixed 60px), so the move record shows 5 rows; empty info lines no longer leave a gap. Menu buttons line up with the board's bottom edge; larger item legend.
- 2026-12-12: Docs synced with the new code. `docs/UML_and_Class_Reference.md` and `_zh.md`: Connect6 removed, `view` responsibility, diagrams 1.7.1/1.7.2 and the 2.6 method tables rewritten (Theme, BoardView, EffectLayer, MoveRecord, InfoPanel, ItemBar, GameView, MenuView, RulesView, StoneShape). All 9 PNGs in `docs/uml/` re-exported.
- 2026-12-12: Fixed maximised / full-screen windows. `Main` now keeps one Scene and swaps the screen inside it, so switching screens no longer shrinks the window. Each screen is laid out at 1180 x 820 and scaled to fit the window, centred, so a maximised window shows the same layout larger instead of leaving it in the top-left corner. `RulesView`'s Back button returns to the previous screen (`Parent`) instead of a Scene. Docs and PNGs 03/08 updated.
- 2026-12-12: Docs: added the `Main ..> Theme` dependency (Main styles the window background) to the overall class diagram and the app package diagram; PNGs 02/03 re-exported.
