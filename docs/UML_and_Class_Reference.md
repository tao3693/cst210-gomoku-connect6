# Gomoku — UML and Class Reference

Maps to report sections **3.1 UML Class Diagram** and **3.2 Description of Classes, Attributes and Methods**.
Chinese version: `UML_and_Class_Reference_zh.md`; PNG exports: `docs/uml/` (01–09, in diagram order).

**Notation**

| Symbol | Meaning | Symbol | Meaning |
|---|---|---|---|
| `+` | public | `<\|--` | inheritance (extends) |
| `-` | private | `<\|..` | realization (implements) |
| `#` | protected | `*--` | composition (owns, same lifetime) |
| `~` | package-private | `o--` | aggregation (holds) |
| `*` after method / *italic* | abstract | `-->` | association (keeps a reference) |
| `$` after member / underlined | static | `..>` | dependency (uses / creates) |

---

## Section 1 — UML Diagrams

### 1.1 Overall architecture

#### 1.1.1 Package diagram

```mermaid
flowchart LR
    subgraph FX["JavaFX layer"]
        app["app<br/>Main"]
        view["view<br/>MenuView · RulesView · GameView<br/>BoardView · EffectLayer · InfoPanel<br/>ItemBar · MoveRecord · StoneShape · Theme<br/>«interface» BoardListener"]
    end
    subgraph CORE["Game core (no JavaFX)"]
        logic["logic<br/>GameController · WinChecker<br/>TurnRecord · «interface» GameListener"]
        item["item<br/>Item · BombItem · UndoItem<br/>FreezeItem · SwapItem · ItemFactory"]
        mode["mode<br/>GameMode · GomokuMode"]
        model["model<br/>Board · Player · Position<br/>ScoreBoard · «enum» Stone"]
    end
    app --> view
    app --> mode
    view --> logic
    view --> item
    view --> mode
    view --> model
    logic --> item
    logic --> mode
    logic --> model
    item --> logic
    item --> model
    model --> item
```

| Package | Responsibility |
|---|---|
| `app` | Program entry point; owns the window and switches screens |
| `model` | Plain game data: board, stones, positions, players, score |
| `mode` | The rule set: name, board size, win length, stones per turn (a new mode is a new subclass) |
| `item` | Power-ups for Item Mode and the factory that creates them |
| `logic` | Turn flow, item use, win/draw detection, notifying the UI |
| `view` | All JavaFX screens, drawing, animation and mouse/keyboard input; style sheet `newsprint.css` |

#### 1.1.2 Overall class diagram

`Stone` and `Position` are used by almost every class; those edges are omitted.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    namespace app {
        class Main
    }
    namespace view {
        class MenuView
        class RulesView
        class GameView
        class InfoPanel
        class ItemBar
        class BoardView
        class EffectLayer
        class MoveRecord
        class StoneShape
        class Theme
        class BoardListener
    }
    namespace logic {
        class GameController
        class GameListener
        class TurnRecord
        class WinChecker
    }
    namespace mode {
        class GameMode
        class GomokuMode
    }
    namespace item {
        class Item
        class BombItem
        class UndoItem
        class FreezeItem
        class SwapItem
        class ItemFactory
    }
    namespace model {
        class Board
        class Player
        class ScoreBoard
        class Position
        class Stone
    }
    <<interface>> BoardListener
    <<interface>> GameListener
    <<abstract>> GameMode
    <<abstract>> Item
    <<enumeration>> Stone

    Main ..> MenuView : creates
    Main ..> RulesView : creates
    Main ..> GameView : creates
    Main ..> Theme : window background
    BoardListener <|.. GameView
    GameListener <|.. GameView
    GameView *-- GameController
    GameView *-- BoardView
    GameView *-- InfoPanel
    GameView *-- ItemBar
    GameView *-- MoveRecord
    GameView *-- ScoreBoard
    ItemBar --> GameView
    BoardView *-- EffectLayer
    BoardView *-- StoneShape
    BoardView --> BoardListener
    BoardView --> MoveRecord : writes moves
    GameController --> GameListener
    GameController *-- Board
    GameController *-- "2" Player
    GameController *-- TurnRecord
    GameController --> GameMode
    GameController ..> WinChecker
    GameController ..> ItemFactory
    GameMode <|-- GomokuMode
    Item <|-- BombItem
    Item <|-- UndoItem
    Item <|-- FreezeItem
    Item <|-- SwapItem
    ItemFactory ..> Item : creates
    Item ..> GameController : uses
    Player o-- Item
    MenuView ..> GameMode
    MenuView ..> BoardView : demo game
```

---

### 1.2 `app` package

**Responsibility**
- Starts JavaFX and holds the single window and Scene.
- Switches between the menu, rules and game screens, keeping the window size.
- Lays each screen out at 1180 x 820 and scales it to fit the window, centred (maximised and full screen show the same layout, larger).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    class Application {
        <<JavaFX>>
    }
    class Main {
        +double WIDTH$
        +double HEIGHT$
        -StackPane host
        -Group frame
        -Scale scale
        +start(Stage stage) void
        +showMenu() void
        +showRules() void
        +startGame(GameMode mode, boolean itemsEnabled) void
        +showScreen(Parent screen) void
        -fit() void
        +main(String[] args) void$
    }
    class MenuView {
        <<view>>
    }
    class RulesView {
        <<view>>
    }
    class GameView {
        <<view>>
    }
    class GameMode {
        <<mode>>
    }
    class Theme {
        <<view>>
    }
    Application <|-- Main
    Main ..> MenuView : creates
    Main ..> RulesView : creates
    Main ..> GameView : creates
    Main ..> GameMode : passes on
    Main ..> Theme : window background
```

---

### 1.3 `model` package

**Responsibility**
- Stores where stones are (`Board`) and what a point holds (`Stone`, `Position`).
- Stores each player's colour, item bag, frozen state and turn count (`Player`).
- Keeps the score across rounds (`ScoreBoard`).
- Contains no game rules and no JavaFX.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    class Stone {
        <<enumeration>>
        BLACK
        WHITE
        EMPTY
    }
    class Position {
        -int row
        -int col
        +Position(int row, int col)
        +getRow() int
        +getCol() int
        +toString() String
    }
    class Board {
        -int size
        -Stone[][] grid
        -int stoneCount
        +Board(int size)
        +place(Position pos, Stone stone) void
        +remove(Position pos) void
        +get(int row, int col) Stone
        +get(Position pos) Stone
        +isEmpty(Position pos) boolean
        +isInside(int row, int col) boolean
        +isFull() boolean
        +count(Stone stone) int
        +getSize() int
    }
    class Player {
        +int MAX_ITEMS$
        -String name
        -Stone color
        -List~Item~ items
        -boolean frozen
        -int turnsCompleted
        +Player(String name, Stone color)
        +addItem(Item item) boolean
        +removeItem(Item item) void
        +hasItem(Item item) boolean
        +getItems() List~Item~
        +isBagFull() boolean
        +isFrozen() boolean
        +setFrozen(boolean frozen) void
        +getTurnsCompleted() int
        +addCompletedTurn() void
        +getName() String
        +getColor() Stone
        +toString() String
    }
    class ScoreBoard {
        -int blackWins
        -int whiteWins
        -int draws
        +record(Stone winner) void
        +getBlackWins() int
        +getWhiteWins() int
        +getDraws() int
        +toString() String
    }
    class Item {
        <<item>>
    }
    Board --> Stone : grid
    Board ..> Position : uses
    Player --> Stone : color
    Player "1" o-- "0..3" Item : bag
    ScoreBoard ..> Stone : uses
```

---

### 1.4 `mode` package

**Responsibility**
- Defines the rule values of the game: name, board size, win length, stones per turn.
- `GameController` only depends on `GameMode`, so a new mode only needs a new subclass (polymorphism).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    class GameMode {
        <<abstract>>
        -String name
        -int boardSize
        -int winLength
        #GameMode(String name, int boardSize, int winLength)
        +stonesForTurn(int turnNumber) int*
        +getDescription() String*
        +getName() String
        +getBoardSize() int
        +getWinLength() int
        +toString() String
    }
    class GomokuMode {
        +GomokuMode()
        +stonesForTurn(int turnNumber) int
        +getDescription() String
    }
    GameMode <|-- GomokuMode
    note for GomokuMode "15 x 15, 1 stone per turn, 5 in a row"
```

---

### 1.5 `item` package

**Responsibility**
- Defines the four power-ups. Each item decides when it can be used (`canUse`) and what it does (`apply`).
- Items that need board clicks (Bomb, Swap) also define how many targets and which are valid.
- `ItemFactory` is the only place that creates items (random drop, full list for menus).

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    class Item {
        <<abstract>>
        -String name
        -String description
        #Item(String name, String description)
        +canUse(GameController game) boolean*
        +apply(GameController game, Position[] targets) boolean*
        +getIcon() String*
        +getColor() String*
        +getTargetCount() int
        +needsTarget() boolean
        +isValidTarget(GameController game, int step, Position pos) boolean
        +getTargetHint(int step) String
        +getName() String
        +getDescription() String
        +toString() String
    }
    class BombItem {
        +BombItem()
        +canUse(GameController game) boolean
        +apply(GameController game, Position[] targets) boolean
        +getTargetCount() int
        +isValidTarget(GameController game, int step, Position pos) boolean
        +getTargetHint(int step) String
        +getIcon() String
        +getColor() String
    }
    class UndoItem {
        +UndoItem()
        +canUse(GameController game) boolean
        +apply(GameController game, Position[] targets) boolean
        +getIcon() String
        +getColor() String
    }
    class FreezeItem {
        +FreezeItem()
        +canUse(GameController game) boolean
        +apply(GameController game, Position[] targets) boolean
        +getIcon() String
        +getColor() String
    }
    class SwapItem {
        +SwapItem()
        +canUse(GameController game) boolean
        +apply(GameController game, Position[] targets) boolean
        +getTargetCount() int
        +isValidTarget(GameController game, int step, Position pos) boolean
        +getTargetHint(int step) String
        +getIcon() String
        +getColor() String
    }
    class ItemFactory {
        -Random random$
        +randomItem() Item$
        +allItems() List~Item~$
    }
    class GameController {
        <<logic>>
    }
    class TurnRecord {
        <<logic>>
    }
    Item <|-- BombItem
    Item <|-- UndoItem
    Item <|-- FreezeItem
    Item <|-- SwapItem
    ItemFactory ..> Item : creates
    Item ..> GameController : reads and changes game
    UndoItem ..> TurnRecord : reads last turn
```

---

### 1.6 `logic` package

**Responsibility**
- `GameController` runs one round: whose turn, stones left, placing stones, using items, giving items, freeze skips, win/draw.
- `WinChecker` finds a winning line through a given stone.
- `TurnRecord` stores one finished turn (used as history and by Undo).
- `GameListener` is the callback interface the controller uses to tell the UI to redraw (Observer pattern), so the core never touches JavaFX.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    class GameController {
        +int ITEM_INTERVAL$
        -Board board
        -GameMode mode
        -Player black
        -Player white
        -boolean itemsEnabled
        -GameListener listener
        -List~TurnRecord~ history
        -Player current
        -int turnNumber
        -int stonesLeft
        -int stonesPlaced
        -boolean itemUsedThisTurn
        -TurnRecord currentTurn
        -Position lastPlaced
        -boolean gameOver
        -Player winner
        -List~Position~ winLine
        +GameController(GameMode mode, boolean itemsEnabled, GameListener listener)
        +placeStone(Position pos) boolean
        +useItem(Item item, Position[] targets) boolean
        +canUseItem(Item item) boolean
        +isValidItemTarget(Item item, int step, Position pos) boolean
        +getLastTurn() TurnRecord
        +undoLastTurn() void
        +getBoard() Board
        +getCurrentPlayer() Player
        +getOpponent() Player
        +getBlack() Player
        +getWhite() Player
        +getMode() GameMode
        +getTurnNumber() int
        +getStonesLeft() int
        +getStonesPlaced() int
        +isItemsEnabled() boolean
        +isItemUsedThisTurn() boolean
        +getLastPlaced() Position
        +isGameOver() boolean
        +getWinner() Player
        +getWinLine() List~Position~
        -endTurn() void
        -startNextTurn() void
        -giveItemIfDue(Player player) void
        -checkWinAfterItem(Position[] changed) void
        -finishGame(Player theWinner, List~Position~ line) void
    }
    class GameListener {
        <<interface>>
        +onBoardChanged() void
        +onTurnChanged() void
        +onGameOver(Player winner) void
        +onItemUsed(Player user, Item item) void
        +onItemReceived(Player player, Item item) void
        +onTurnSkipped(Player player) void
    }
    class TurnRecord {
        -Stone color
        -List~Position~ placed
        -boolean skipped
        +TurnRecord(Stone color, boolean skipped)
        ~addPlaced(Position pos) void
        +getColor() Stone
        +getPlaced() List~Position~
        +isSkipped() boolean
    }
    class WinChecker {
        -int[][] DIRECTIONS$
        +isWin(Board board, Position pos, int winLength) boolean$
        +findWinLine(Board board, Position pos, int winLength) List~Position~$
        -collectLine(Board board, Position pos, int rowStep, int colStep, Stone color) List~Position~$
    }
    class Board {
        <<model>>
    }
    class Player {
        <<model>>
    }
    class GameMode {
        <<mode>>
    }
    class ItemFactory {
        <<item>>
    }
    class GameView {
        <<view>>
    }
    GameController "1" *-- "1" Board
    GameController "1" *-- "2" Player
    GameController "1" *-- "*" TurnRecord : history
    GameController --> GameMode : rules
    GameController --> GameListener : notifies
    GameController ..> WinChecker : checks win
    GameController ..> ItemFactory : randomItem()
    GameListener <|.. GameView
```

---

### 1.7 `view` package

**Responsibility**
- Builds every screen with JavaFX in one shared look (`Theme` colours, fonts and icons; borders and hover states in `newsprint.css`).
- Draws the board as a printed game diagram (numbered stones, red pen marks) and plays the effects.
- Turns mouse clicks / Esc into calls on `GameController`; redraws when `GameListener` callbacks arrive.
- Holds the UI-only state of aiming an item (pending item and chosen targets) and the move record.

#### 1.7.1 Screens and side panels

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    class VBox {
        <<JavaFX>>
    }
    class BorderPane {
        <<JavaFX>>
    }
    class StackPane {
        <<JavaFX>>
    }
    class Pane {
        <<JavaFX>>
    }
    class MenuView {
        -int[][] DEMO_MOVES$
        -int FIRST_LINE$
        -int CELLS_SHOWN$
        -GameMode gomoku
        -CheckBox itemBox
        +MenuView(Main app)
        -createMasthead() VBox
        -createBoardWindow() Pane
        -playDemo(BoardView boardView) void
        -createChoices(Main app) VBox
    }
    class RulesView {
        -double COLUMN_WIDTH$
        +RulesView(Main app, Parent previous)
        -createMasthead(Main app, Parent previous) VBox
        -section(String heading, String text) VBox
        -heading(String text) Label
        -itemSection() VBox
    }
    class GameView {
        -Main app
        -GameMode mode
        -boolean itemsEnabled
        -ScoreBoard scoreBoard
        -BorderPane layout
        -InfoPanel infoPanel
        -ItemBar itemBar
        -MoveRecord moveRecord
        -GameController controller
        -BoardView boardView
        -Item pendingItem
        -List~Position~ pendingTargets
        -Position[] lastTargets
        +GameView(Main app, GameMode mode, boolean itemsEnabled)
        +onCellClicked(Position pos) void
        +onRightClick() void
        +isHoverAllowed(Position pos) boolean
        +itemClicked(Item item) void
        +cancelItem() void
        +onBoardChanged() void
        +onTurnChanged() void
        +onGameOver(Player winner) void
        +onItemUsed(Player user, Item item) void
        +onItemReceived(Player player, Item item) void
        +onTurnSkipped(Player player) void
        -createMasthead() VBox
        -createSideColumn() VBox
        -startNewRound() void
        -chooseTarget(Position pos) void
        -refresh() void
    }
    class InfoPanel {
        -double ROW_HEIGHT$
        -StoneShape turnStone
        -Label turnLabel
        -Label turnNumber
        -VBox notes
        -Button playAgain
        -Label scoreLabel
        -Label drawsLabel
        -Label blackStatus
        -Label whiteStatus
        -VBox scoreBox
        +InfoPanel(Runnable onPlayAgain)
        +getScoreBox() VBox
        +update(GameController game, ScoreBoard score) void
        +setHint(String text) void
        +showMessage(Item item, String text) void
        +showPlayAgain() void
        -createScore() VBox
        -side(Stone color, String name, Label status, Pos alignment) VBox
        -showTurnStone(Stone color) void
    }
    class ItemBar {
        -double TILE_SIZE$
        -GameView gameView
        -Label titleLabel
        -HBox tiles
        -Label infoLabel
        -FlowPane opponentRow
        -Button cancelButton
        +ItemBar(GameView gameView)
        +update(GameController game, Item pending) void
        -createItemButton(GameController game, Item item, boolean selected) Button
        -createEmptySlot() Pane
        -infoText(GameController game, Player player) String
        -showOpponent(Player opponent) void
    }
    class MoveRecord {
        -int COLUMNS$
        -double ROW_HEIGHT$
        -List~StackPane~ entries
        -List~StoneShape~ stones
        +MoveRecord()
        +clear() void
        +add(int number, Stone color, Position pos) void
        +strike(int number) void
        +mark(int number, Stone newColor) void
        #layoutChildren() void
    }
    class Theme {
        +String PAPER$
        +String INK$
        +String GREY$
        +String RULE$
        +String FADED$
        +String RED$
        +String WHITE$
        +String COLD$
        -String STYLESHEET$
        -String HEADLINE$
        -String TEXT$
        -String STRONG$
        -String CAPTION$
        +apply(Parent root) void$
        +headline(double size) Font$
        +text(double size) Font$
        +strong(double size) Font$
        +caption(double size) Font$
        +label(String text, Font font, String color) Label$
        +button(String text, boolean main) Button$
        +icon(String path, double size, String color) Pane$
        -pick(String... names) String$
    }
    class GameListener {
        <<interface>>
    }
    class BoardListener {
        <<interface>>
    }
    class BoardView
    VBox <|-- MenuView
    VBox <|-- InfoPanel
    VBox <|-- ItemBar
    BorderPane <|-- RulesView
    StackPane <|-- GameView
    Pane <|-- MoveRecord
    GameListener <|.. GameView
    BoardListener <|.. GameView
    GameView *-- InfoPanel
    GameView *-- ItemBar
    GameView *-- MoveRecord
    GameView *-- BoardView
    ItemBar --> GameView : itemClicked() / cancelItem()
    MenuView ..> BoardView : demo game
    MenuView ..> Theme
    RulesView ..> Theme
    GameView ..> Theme
```

#### 1.7.2 Board drawing

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
    class Pane {
        <<JavaFX>>
    }
    class Circle {
        <<JavaFX>>
    }
    class BoardListener {
        <<interface>>
        +onCellClicked(Position pos) void
        +onRightClick() void
        +isHoverAllowed(Position pos) boolean
    }
    class BoardView {
        +double PIXELS$
        -int size
        -double cell
        -BoardListener listener
        -MoveRecord record
        -StoneShape[][] stones
        -Text[][] numbers
        -int[][] moveOf
        -Pane stoneLayer
        -StoneShape ghost
        -Circle targetRing
        -EffectLayer effects
        -int moveCount
        -Position lastShown
        -boolean targetMode
        -Position hovered
        +BoardView(int size, BoardListener listener, MoveRecord record)
        +sync(Board board, Position lastPlaced) void
        +setHoverMode(Stone ghostColor, boolean targetMode) void
        +getEffects() EffectLayer
        -drawBoard() void
        -addLabel(String text, double x, double y) void
        -addStone(int row, int col, Stone color) void
        -removeStone(int row, int col) void
        -changeStone(int row, int col, Stone newColor) void
        -paintNumber(Text number, Stone stoneColor) void
        -fade(Node node, double from, double to, int millis, boolean remove) void
        -handleMouseMoved(MouseEvent e) void
        -handleMouseClicked(MouseEvent e) void
        -updateHover() void
        -samePoint(Position a, Position b) boolean
        -toPosition(double x, double y) Position
        -xOf(int col) double
        -yOf(int row) double
    }
    class EffectLayer {
        -Interpolator EASE_OUT$
        -double cell
        -Rectangle flash
        -Node[][] strikes
        -List~Node~ selectionMarks
        -Node lastMoveMark
        +EffectLayer(double cell, int size)
        +markLastMove(Position pos) void
        +strike(int row, int col) void
        +clearStrike(int row, int col) void
        +burst(Position pos, String color) void
        +flash(String color) void
        +cross(Position pos) void
        +showSelection(Position pos) void
        +clearSelection() void
        +showWinLine(List~Position~ line) void
        -penLoop(double cx, double cy, double rx, double ry, double angle, double roundness, long seed) Path
        -penStroke(double x1, double y1, double x2, double y2) Path
        -smoothPath(double[] xs, double[] ys) Path
        -drawOn(Path path, int millis) void
        -pathLength(Path path) double
        -seedOf(Position pos) long
        -xOf(int col) double
        -yOf(int row) double
    }
    class StoneShape {
        -Stone color
        +StoneShape(Stone color, double radius)
        +setColor(Stone color) void
        +getColor() Stone
    }
    class MoveRecord {
        <<view>>
    }
    class GameView {
        <<view>>
    }
    Pane <|-- BoardView
    Pane <|-- EffectLayer
    Circle <|-- StoneShape
    BoardView *-- EffectLayer
    BoardView *-- StoneShape : stones, ghost
    BoardView --> MoveRecord : add / strike / mark
    BoardView --> BoardListener : reports clicks
    BoardListener <|.. GameView
```

---


## Section 2 — Class Reference (methods)

Access: `public` / `private` / `protected` / `package` (package-private). Constructors are listed first.

### 2.1 `app` package

#### `Main` — extends `javafx.application.Application`
Entry point; owns the window and swaps screens.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `start(Stage stage)` *(override)* | public | `stage`: window given by JavaFX | `void` | Creates the one Scene (paper background, screen centred), sets title and minimum size, shows the menu, opens the window |
| `showMenu()` | public | — | `void` | Shows a new `MenuView` |
| `showRules()` | public | — | `void` | Remembers the current screen and shows `RulesView` (Back returns to it) |
| `startGame(GameMode mode, boolean itemsEnabled)` | public | `mode`: chosen rule set; `itemsEnabled`: Item Mode on/off | `void` | Creates a `GameView`, shows it, gives it keyboard focus (for Esc) |
| `showScreen(Parent screen)` | public | `screen`: a menu, rules or game screen | `void` | Puts the screen in the window at 1180 x 820 and scales it to fit (also used by the rules page's Back button) |
| `fit()` | private | — | `void` | Scale factor = the smaller of window width / 1180 and window height / 820; runs when the window is resized |
| `main(String[] args)` | public static | `args`: command-line arguments | `void` | Launches the JavaFX application |

---

### 2.2 `model` package

#### `Stone` — enum
Values: `BLACK`, `WHITE`, `EMPTY`. No custom methods (only the built-in `values()` / `valueOf()`).

#### `Position`
Immutable board point (row, column).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Position(int row, int col)` | public | `row`, `col`: 0-based indices | — | Creates the point |
| `getRow()` | public | — | `int` | Row index (0 = top) |
| `getCol()` | public | — | `int` | Column index (0 = left) |
| `toString()` *(override)* | public | — | `String` | Board label such as `"H8"`; letter I is skipped |

#### `Board`
2D grid of stones; knows nothing about turns or winners.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Board(int size)` | public | `size`: lines per side (15) | — | Creates an empty `size × size` board |
| `place(Position pos, Stone stone)` | public | `pos`: point; `stone`: colour to put | `void` | Sets the point and updates the stone count; ignores points outside the board |
| `remove(Position pos)` | public | `pos`: point | `void` | Clears the point (calls `place` with `EMPTY`) |
| `get(int row, int col)` | public | `row`, `col` | `Stone` | Stone at the point; `EMPTY` if outside |
| `get(Position pos)` | public | `pos` | `Stone` | Overload of `get(row, col)` |
| `isEmpty(Position pos)` | public | `pos` | `boolean` | `true` if no stone on the point |
| `isInside(int row, int col)` | public | `row`, `col` | `boolean` | `true` if the point is on the board |
| `isFull()` | public | — | `boolean` | `true` if every point is filled (draw) |
| `count(Stone stone)` | public | `stone`: colour to count | `int` | Number of stones of that colour on the board |
| `getSize()` | public | — | `int` | Lines per side |

#### `Player`
A player's colour, item bag (max 3), frozen flag and completed-turn count.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Player(String name, Stone color)` | public | `name`: `"Black"`/`"White"`; `color`: stone colour | — | Creates a player with an empty bag |
| `addItem(Item item)` | public | `item`: new item | `boolean` | Adds to the bag; `false` if the bag is full |
| `removeItem(Item item)` | public | `item`: used item | `void` | Removes the item from the bag |
| `hasItem(Item item)` | public | `item` | `boolean` | `true` if this exact item is in the bag |
| `getItems()` | public | — | `List<Item>` | Copy of the bag (protects the real list) |
| `isBagFull()` | public | — | `boolean` | `true` if the bag holds `MAX_ITEMS` |
| `isFrozen()` | public | — | `boolean` | `true` if the next turn will be skipped |
| `setFrozen(boolean frozen)` | public | `frozen`: new state | `void` | Sets or clears the frozen flag |
| `getTurnsCompleted()` | public | — | `int` | Turns actually played (skips not counted) |
| `addCompletedTurn()` | public | — | `void` | Increments the turn count at the end of a turn |
| `getName()` | public | — | `String` | Player name |
| `getColor()` | public | — | `Stone` | Stone colour |
| `toString()` *(override)* | public | — | `String` | Player name |

#### `ScoreBoard`
Wins and draws across rounds (default constructor).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `record(Stone winner)` | public | `winner`: `BLACK`, `WHITE`, or `EMPTY` for a draw | `void` | Adds one finished round to the totals |
| `getBlackWins()` | public | — | `int` | Rounds won by Black |
| `getWhiteWins()` | public | — | `int` | Rounds won by White |
| `getDraws()` | public | — | `int` | Drawn rounds |
| `toString()` *(override)* | public | — | `String` | `"Black x : y White   (draws: z)"` |

---

### 2.3 `mode` package

#### `GameMode` — abstract
Common rule values plus the abstract per-mode rules.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GameMode(String name, int boardSize, int winLength)` | protected | `name`; `boardSize`: lines per side; `winLength`: stones in a row to win | — | Stores the common values (called by subclasses) |
| `stonesForTurn(int turnNumber)` *(abstract)* | public | `turnNumber`: 1 = Black's first turn | `int` | Stones the player must place this turn |
| `getDescription()` *(abstract)* | public | — | `String` | One-line rule summary |
| `getName()` | public | — | `String` | `"Gomoku"` |
| `getBoardSize()` | public | — | `int` | Lines per side |
| `getWinLength()` | public | — | `int` | Stones in a row needed to win |
| `toString()` *(override)* | public | — | `String` | Mode name |

#### `GomokuMode` — extends `GameMode`

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GomokuMode()` | public | — | — | Calls `super("Gomoku", 15, 5)` |
| `stonesForTurn(int turnNumber)` *(override)* | public | `turnNumber` | `int` | Always `1` |
| `getDescription()` *(override)* | public | — | `String` | Gomoku rule summary |

---

### 2.4 `item` package

#### `Item` — abstract
Base class of all power-ups.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Item(String name, String description)` | protected | `name`; `description`: one-sentence effect | — | Stores name and description (called by subclasses) |
| `canUse(GameController game)` *(abstract)* | public | `game`: current round | `boolean` | `true` if the item would have an effect now |
| `apply(GameController game, Position[] targets)` *(abstract)* | public | `game`; `targets`: clicked points (empty if none needed) | `boolean` | Performs the effect; `false` if nothing changed |
| `getIcon()` *(abstract)* | public | — | `String` | Icon as SVG path data on a 24 × 24 grid; the view draws it as lines (`Theme.icon`) |
| `getColor()` *(abstract)* | public | — | `String` | Hex colour for the icon and effects |
| `getTargetCount()` | public | — | `int` | Board clicks needed; default `0` |
| `needsTarget()` | public | — | `boolean` | `getTargetCount() > 0` |
| `isValidTarget(GameController game, int step, Position pos)` | public | `game`; `step`: 0 = first click, 1 = second; `pos`: clicked point | `boolean` | Validates one click; default `false` |
| `getTargetHint(int step)` | public | `step` | `String` | Instruction shown while choosing a target; default `""` |
| `getName()` | public | — | `String` | Item name |
| `getDescription()` | public | — | `String` | Effect description (rules page) |
| `toString()` *(override)* | public | — | `String` | Item name |

#### `BombItem` — extends `Item`
Removes one opponent stone (1 target).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `BombItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if the opponent has at least one stone |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: exactly 1 opponent stone | `boolean` | Removes that stone; `false` if the target is invalid |
| `getTargetCount()` *(override)* | public | — | `int` | `1` |
| `isValidTarget(GameController game, int step, Position pos)` *(override)* | public | `game`; `step`; `pos` | `boolean` | `true` if `pos` holds an opponent stone |
| `getTargetHint(int step)` *(override)* | public | `step` | `String` | "Click an opponent stone…" |
| `getIcon()` *(override)* | public | — | `String` | Path of a jagged blast star |
| `getColor()` *(override)* | public | — | `String` | `"#D4231B"` (spot red) |

#### `UndoItem` — extends `Item`
Takes back the stone the opponent placed in their last turn (no target).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `UndoItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if the last turn was not skipped and at least one of its stones is still on the board in its owner's colour |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: empty | `boolean` | Calls `game.undoLastTurn()` |
| `getIcon()` *(override)* | public | — | `String` | Path of an arrow turning back |
| `getColor()` *(override)* | public | — | `String` | `"#141414"` (ink black) |

#### `FreezeItem` — extends `Item`
Opponent skips their next turn (no target).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `FreezeItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if the opponent is not already frozen |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: empty | `boolean` | Sets the opponent's frozen flag |
| `getIcon()` *(override)* | public | — | `String` | Path of a snowflake |
| `getColor()` *(override)* | public | — | `String` | `"#1D6A9E"` (cold blue) |

#### `SwapItem` — extends `Item`
Swaps one own stone with one opponent stone (2 targets).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `SwapItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if both players have at least one stone |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: [own stone, opponent stone] | `boolean` | Exchanges the two stones' colours |
| `getTargetCount()` *(override)* | public | — | `int` | `2` |
| `isValidTarget(GameController game, int step, Position pos)` *(override)* | public | `game`; `step`: 0 = own stone, 1 = opponent stone; `pos` | `boolean` | Checks the clicked stone's colour for that step |
| `getTargetHint(int step)` *(override)* | public | `step` | `String` | Hint for the first or second click |
| `getIcon()` *(override)* | public | — | `String` | Path of two arrows pointing opposite ways |
| `getColor()` *(override)* | public | — | `String` | `"#141414"` (ink black) |

#### `ItemFactory`
Static factory; the only place items are created.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `randomItem()` | public static | — | `Item` | New random item, each type 25 % |
| `allItems()` | public static | — | `List<Item>` | One of each item in fixed order (menu and rules page) |

---

### 2.5 `logic` package

#### `GameController`
Runs one round; no JavaFX. Constant `ITEM_INTERVAL = 2` (public static): completed turns between two items; also read by `ItemBar`, `MenuView` and `RulesView`.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GameController(GameMode mode, boolean itemsEnabled, GameListener listener)` | public | `mode`: rules; `itemsEnabled`: Item Mode; `listener`: UI to notify | — | Creates the board and players; Black starts turn 1 |
| `placeStone(Position pos)` | public | `pos`: clicked point | `boolean` | Places a stone, then checks win → full board → end of turn; `false` if game over, outside or occupied |
| `useItem(Item item, Position[] targets)` | public | `item`: item from the bag; `targets`: clicked points | `boolean` | Applies the item, removes it from the bag, notifies the UI, checks for a win after Swap; `false` if not allowed |
| `canUseItem(Item item)` | public | `item` | `boolean` | Item Mode on, game not over, no item used and no stone placed this turn, item in bag, `item.canUse()` |
| `isValidItemTarget(Item item, int step, Position pos)` | public | `item`; `step`; `pos` | `boolean` | Point is on the board and `item.isValidTarget()` accepts it |
| `getLastTurn()` | public | — | `TurnRecord` | Newest finished turn (the opponent's), or `null` |
| `undoLastTurn()` | public | — | `void` | Removes the newest turn from history and its stones that still have the owner's colour |
| `getBoard()` | public | — | `Board` | The board |
| `getCurrentPlayer()` | public | — | `Player` | Player whose turn it is |
| `getOpponent()` | public | — | `Player` | The waiting player |
| `getBlack()` / `getWhite()` | public | — | `Player` | The Black / White player |
| `getMode()` | public | — | `GameMode` | Rules of this round |
| `getTurnNumber()` | public | — | `int` | Current turn number (1 = Black's first) |
| `getStonesLeft()` | public | — | `int` | Stones still to place this turn |
| `getStonesPlaced()` | public | — | `int` | Stones already placed this turn |
| `isItemsEnabled()` | public | — | `boolean` | Item Mode on/off |
| `isItemUsedThisTurn()` | public | — | `boolean` | Whether an item was used this turn |
| `getLastPlaced()` | public | — | `Position` | Newest stone if still on the board, else `null` |
| `isGameOver()` | public | — | `boolean` | `true` after a win or draw |
| `getWinner()` | public | — | `Player` | Winner, or `null` (playing / draw) |
| `getWinLine()` | public | — | `List<Position>` | Copy of the winning line (empty if none) |
| `endTurn()` | private | — | `void` | Counts the turn, gives an item if due, saves history, passes the turn; skips the next player if frozen |
| `startNextTurn()` | private | — | `void` | Switches player and resets per-turn counters |
| `giveItemIfDue(Player player)` | private | `player`: player who just finished | `void` | Every `ITEM_INTERVAL` completed turns gives a random item if the bag has space |
| `checkWinAfterItem(Position[] changed)` | private | `changed`: points the item changed | `void` | Checks those points for a line; item user is checked first |
| `finishGame(Player theWinner, List<Position> line)` | private | `theWinner`: winner or `null` for draw; `line`: winning stones | `void` | Sets game-over state and calls `onGameOver` |

#### `GameListener` — interface
Implemented by `GameView`; all methods return `void`.

| Method | Parameters | Called when |
|---|---|---|
| `onBoardChanged()` | — | Stones were added or removed |
| `onTurnChanged()` | — | Turn passed, or stones left in this turn changed |
| `onGameOver(Player winner)` | `winner`: `null` for a draw | Round ended |
| `onItemUsed(Player user, Item item)` | `user`; `item` | An item was used successfully |
| `onItemReceived(Player player, Item item)` | `player`; `item` | A player received a new item |
| `onTurnSkipped(Player player)` | `player`: frozen player | A frozen player's turn was skipped |

#### `TurnRecord`
One finished turn: owner colour, stones placed, skipped flag.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `TurnRecord(Stone color, boolean skipped)` | public | `color`: owner; `skipped`: `true` for a frozen turn | — | Creates an empty record |
| `addPlaced(Position pos)` | package | `pos`: placed stone | `void` | Adds a stone (only `GameController` calls it) |
| `getColor()` | public | — | `Stone` | Owner colour |
| `getPlaced()` | public | — | `List<Position>` | Copy of placed positions |
| `isSkipped()` | public | — | `boolean` | `true` if the turn was skipped by Freeze |

#### `WinChecker`
Static utility; only checks lines through the given stone.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `isWin(Board board, Position pos, int winLength)` | public static | `board`; `pos`: stone to check; `winLength`: 5 for Gomoku | `boolean` | `true` if a winning line passes through `pos` (currently not called) |
| `findWinLine(Board board, Position pos, int winLength)` | public static | same as above | `List<Position>` | Stones of the winning line in order, or empty list |
| `collectLine(Board board, Position pos, int rowStep, int colStep, Stone color)` | private static | `rowStep`, `colStep`: direction; `color`: stone colour | `List<Position>` | Walks back to the start of the run, then forward collecting same-coloured stones |

---

### 2.6 `view` package

#### `GameView` — extends `StackPane`, implements `GameListener`, `BoardListener`
Game screen; connects clicks to `GameController` and redraws on callbacks.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GameView(Main app, GameMode mode, boolean itemsEnabled)` | public | `app`: for screen switching; `mode`; `itemsEnabled` | — | Builds the masthead and side column, binds Esc to cancel, starts the first round |
| `createMasthead()` | private | — | `VBox` | Title, How to Play / Restart / Main Menu buttons, thick and thin rule |
| `createSideColumn()` | private | — | `VBox` | Column beside the board: `InfoPanel`, `ItemBar` (Item Mode only), `MoveRecord`, score |
| `startNewRound()` | private | — | `void` | New `GameController` and `BoardView`, empty move record; score kept |
| `onCellClicked(Position pos)` *(BoardListener)* | public | `pos`: clicked point | `void` | Chooses an item target if aiming, otherwise places a stone; red cross if refused |
| `onRightClick()` *(BoardListener)* | public | — | `void` | Cancels aiming |
| `isHoverAllowed(Position pos)` *(BoardListener)* | public | `pos` | `boolean` | Preview only on empty points, or on valid targets while aiming |
| `itemClicked(Item item)` | public | `item`: clicked item tile | `void` | Uses no-target items at once; starts aiming for Bomb/Swap; clicking again cancels |
| `cancelItem()` | public | — | `void` | Stops aiming; item stays in the bag |
| `chooseTarget(Position pos)` | private | `pos` | `void` | Validates and stores a target; uses the item when all targets are chosen |
| `onBoardChanged()` *(GameListener)* | public | — | `void` | Calls `boardView.sync()` |
| `onTurnChanged()` *(GameListener)* | public | — | `void` | Updates the side column |
| `onGameOver(Player winner)` *(GameListener)* | public | `winner`: `null` = draw | `void` | Records score, circles the winning line, shows Play Again after 0.9 s (only if Restart was not pressed) |
| `onItemUsed(Player user, Item item)` *(GameListener)* | public | `user`; `item` | `void` | Plays burst/flash effect and a message in the side column |
| `onItemReceived(Player player, Item item)` *(GameListener)* | public | `player`; `item` | `void` | Shows "received" message |
| `onTurnSkipped(Player player)` *(GameListener)* | public | `player` | `void` | Blue flash and "frozen" message |
| `refresh()` | private | — | `void` | Updates `InfoPanel`, `ItemBar` and hover mode |

#### `BoardView` — extends `Pane`
Draws the board as a printed game diagram, syncs stones with animation, reports mouse input.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `BoardView(int size, BoardListener listener, MoveRecord record)` | public | `size`: 15; `listener`: receives clicks; `record`: move list to write to | — | Computes cell size, draws board, creates overlays, binds mouse events |
| `sync(Board board, Position lastPlaced)` | public | `board`: real board; `lastPlaced`: stone for the red pen loop (or `null`) | `void` | Animates differences: fade in new, fade out removed, blink changed colour; moves the last-move loop |
| `setHoverMode(Stone ghostColor, boolean targetMode)` | public | `ghostColor`: preview colour; `targetMode`: aiming an item | `void` | Switches between ghost stone and dashed red target ring |
| `getEffects()` | public | — | `EffectLayer` | The effect overlay |
| `drawBoard()` | private | — | `void` | Grid, heavy frame, coordinates, star points |
| `addLabel(String text, double x, double y)` | private | `text`; `x`, `y`: centre in pixels | `void` | Adds one coordinate label |
| `addStone(int row, int col, Stone color)` | private | `row`, `col`; `color` | `void` | Adds a stone with the next move number (200 ms fade-in), clears a strike there, writes the move in the record |
| `removeStone(int row, int col)` | private | `row`, `col` | `void` | 300 ms fade-out, strikes the move in the record, leaves a red cross |
| `changeStone(int row, int col, Stone newColor)` | private | `row`, `col`; `newColor` | `void` | Blinks and recolours stone and number (Swap); marks the move in the record |
| `paintNumber(Text number, Stone stoneColor)` | private | `number`; `stoneColor` | `void` | White number on a black stone, black on a white stone |
| `fade(Node node, double from, double to, int millis, boolean remove)` | private | `node`; opacities; duration; `remove`: delete afterwards | `void` | Runs one fade |
| `handleMouseMoved(MouseEvent e)` | private | `e`: mouse event | `void` | Updates the hovered point |
| `handleMouseClicked(MouseEvent e)` | private | `e` | `void` | Left click → `onCellClicked`; right click → `onRightClick` |
| `updateHover()` | private | — | `void` | Shows/moves ghost or target ring if allowed |
| `samePoint(Position a, Position b)` | private | `a`, `b` (may be `null`) | `boolean` | `true` if both are `null` or the same point |
| `toPosition(double x, double y)` | private | `x`, `y`: pixels | `Position` | Nearest board point, or `null` if outside |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | Pixel coordinate of a grid line |

#### `EffectLayer` — extends `Pane`
Transparent overlay for red pen marks and short effects. Pen marks draw themselves once.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `EffectLayer(double cell, int size)` | public | `cell`: grid spacing; `size`: lines per side | — | Creates the layer, the flash rectangle and the strike grid |
| `markLastMove(Position pos)` | public | `pos`: newest stone, or `null` | `void` | Red pen loop around the newest stone (replaces the old one) |
| `strike(int row, int col)` | public | `row`, `col` | `void` | Red cross left where a stone was removed (Bomb, Undo) |
| `clearStrike(int row, int col)` | public | `row`, `col` | `void` | Removes that cross when a stone is placed there |
| `burst(Position pos, String color)` | public | `pos`; `color`: hex | `void` | Expanding, fading ring (Bomb, Swap) |
| `flash(String color)` | public | `color`: hex | `void` | Whole-board colour flash (Undo, Freeze, skip) |
| `cross(Position pos)` | public | `pos` | `void` | Fading red X for an illegal click |
| `showSelection(Position pos)` | public | `pos` | `void` | Red pen loop on a chosen target |
| `clearSelection()` | public | — | `void` | Removes all target loops |
| `showWinLine(List<Position> line)` | public | `line`: winning stones | `void` | One long red pen loop around the winning line (drawn once) |
| `penLoop(double cx, double cy, double rx, double ry, double angle, double roundness, long seed)` | private | centre; half width/height; turn; shape; wobble seed | `Path` | Hand-drawn loop that overshoots its start |
| `penStroke(double x1, double y1, double x2, double y2)` | private | start and end | `Path` | One slightly curved pen stroke |
| `smoothPath(double[] xs, double[] ys)` | private | point coordinates | `Path` | Smooth red curve through the points (Catmull-Rom → Bézier) |
| `drawOn(Path path, int millis)` | private | `path`; duration | `void` | Animates the stroke drawing itself (dash offset) |
| `pathLength(Path path)` | private | `path` | `double` | Approximate length of the path |
| `seedOf(Position pos)` | private | `pos` | `long` | Wobble seed for a point |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | Pixel coordinate (same formula as `BoardView`) |

#### `InfoPanel` — extends `VBox`
Top of the side column (turn plate; one ruled row with the turn number and the note area) plus the score node.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `InfoPanel(Runnable onPlayAgain)` | public | `onPlayAgain`: runs when Play Again is pressed | — | Builds plate, the fixed-height turn row (turn number + note area) and score |
| `getScoreBox()` | public | — | `VBox` | Score node, placed by `GameView` at the bottom of the column |
| `update(GameController game, ScoreBoard score)` | public | `game`; `score` | `void` | Refreshes plate (turn or winner), turn number, score and FROZEN marks |
| `setHint(String text)` | public | `text`: target instruction, `""` to clear | `void` | Shows what to click while aiming an item |
| `showMessage(Item item, String text)` | public | `item`: icon or `null`; `text` | `void` | Short message that fades after ~3 s (max two shown) |
| `showPlayAgain()` | public | — | `void` | Shows the Play Again button in the note area beside the turn number |
| `createScore()` | private | — | `VBox` | "SCORE" heading, Black side, wins, White side |
| `side(Stone color, String name, Label status, Pos alignment)` | private | stone colour; name; status label; alignment | `VBox` | One player's side of the score |
| `showTurnStone(Stone color)` | private | `color` | `void` | Recolours the plate's stone with a fade |

#### `ItemBar` — extends `VBox`
Current player's three item tiles (Item Mode).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `ItemBar(GameView gameView)` | public | `gameView`: receives item clicks | — | Builds heading, tiles, info line, opponent row, cancel button |
| `update(GameController game, Item pending)` | public | `game`; `pending`: item being aimed or `null` | `void` | Rebuilds tiles, fades unusable items, hides an empty info line, swaps opponent row and cancel button while aiming |
| `createItemButton(GameController game, Item item, boolean selected)` | private | `game`; `item`; `selected` | `Button` | Tile with drawn icon and name; red when selected |
| `createEmptySlot()` | private | — | `Pane` | Dashed empty slot |
| `infoText(GameController game, Player player)` | private | `game`; `player` | `String` | Why items are disabled, or turns until the next item (uses `ITEM_INTERVAL`) |
| `showOpponent(Player opponent)` | private | `opponent` | `void` | Lists the opponent's items with small icons |

#### `MoveRecord` — extends `Pane`
Move list beside the board: number, stone, point (e.g. `23 ● H8`).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `MoveRecord()` | public | — | — | Creates an empty record |
| `clear()` | public | — | `void` | Removes every move (new round) |
| `add(int number, Stone color, Position pos)` | public | move number; colour; point | `void` | Appends a move |
| `strike(int number)` | public | `number`: from 1 | `void` | Strikes a removed move through in red |
| `mark(int number, Stone newColor)` | public | `number`; `newColor` | `void` | Swapped move: new colour and red outline |
| `layoutChildren()` *(override)* | protected | — | `void` | Places the newest moves four to a row; hides older ones that do not fit |

#### `MenuView` — extends `VBox`
Main menu as a newspaper front page.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `MenuView(Main app)` | public | `app`: to start the game or open rules | — | Builds masthead, board window and choices |
| `createMasthead()` | private | — | `VBox` | "GOMOKU" title with thick and thin rule |
| `createBoardWindow()` | private | — | `Pane` | Framed window onto a real `BoardView` (same spacing as the game) |
| `playDemo(BoardView boardView)` | private | `boardView` | `void` | One-off `Timeline`: nine numbered stones, then Black's five circled |
| `createChoices(Main app)` | private | `app` | `VBox` | Item Mode check box with the four items; Start Game / How to Play / Exit lined up with the board's bottom edge |

#### `RulesView` — extends `BorderPane`
How to Play page in two columns.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `RulesView(Main app, Parent previous)` | public | `app`; `previous`: screen to return to | — | Builds masthead and the two scrollable columns |
| `createMasthead(Main app, Parent previous)` | private | `app`; `previous` | `VBox` | Page title, Back button, thick and thin rule |
| `section(String heading, String text)` | private | `heading`; `text` | `VBox` | One section: ruled heading and text |
| `heading(String text)` | private | `text` | `Label` | Section heading with a rule under it |
| `itemSection()` | private | — | `VBox` | Lists every item from `ItemFactory.allItems()` with its drawn icon |

#### `StoneShape` — extends `Circle`
Flat stone graphic used on board, panels and menu.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `StoneShape(Stone color, double radius)` | public | `color`; `radius`: pixels | — | Creates a coloured circle |
| `setColor(Stone color)` | public | `color` | `void` | Ink fill for black, paper-white fill for white, ink outline |
| `getColor()` | public | — | `Stone` | Colour currently shown |

#### `Theme`
Shared colours, font choice and static helpers. Font fields hold the first installed font of each list.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `apply(Parent root)` | public static | `root`: a screen | `void` | Adds `newsprint.css` to the screen |
| `headline(double size)` | public static | `size`: px | `Font` | Condensed headline font (Franklin Gothic Demi Cond, or a fallback) |
| `text(double size)` | public static | `size` | `Font` | Plain text font |
| `strong(double size)` | public static | `size` | `Font` | Bold text font for labels and buttons |
| `caption(double size)` | public static | `size` | `Font` | Serif font (Georgia) for hints and rules text |
| `label(String text, Font font, String color)` | public static | `text`; `font`; `color`: hex | `Label` | Wrapping label |
| `button(String text, boolean main)` | public static | `text`; `main`: red main button or outlined | `Button` | Styled button |
| `icon(String path, double size, String color)` | public static | `path`: `Item.getIcon()`; `size`: px; `color`: hex | `Pane` | Draws an item icon as lines |
| `pick(String... names)` | private static | font names in order of preference | `String` | First installed font, else the system font |

#### `BoardListener` — interface
Implemented by `GameView`.

| Method | Parameters | Output | Called when |
|---|---|---|---|
| `onCellClicked(Position pos)` | `pos`: clicked point | `void` | Left click on the board |
| `onRightClick()` | — | `void` | Right click on the board |
| `isHoverAllowed(Position pos)` | `pos`: hovered point | `boolean` | Mouse moves; decides whether to show the preview |
