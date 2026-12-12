# Gomoku & Connect6 — UML and Class Reference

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
        view["view<br/>MenuView · RulesView · GameView<br/>BoardView · EffectLayer · InfoPanel<br/>ItemBar · StoneShape · Theme<br/>«interface» BoardListener"]
    end
    subgraph CORE["Game core (no JavaFX)"]
        logic["logic<br/>GameController · WinChecker<br/>TurnRecord · «interface» GameListener"]
        item["item<br/>Item · BombItem · UndoItem<br/>FreezeItem · SwapItem · ItemFactory"]
        mode["mode<br/>GameMode · GomokuMode · Connect6Mode"]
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
| `mode` | Rule sets that differ between Gomoku and Connect6 |
| `item` | Power-ups for Item Mode and the factory that creates them |
| `logic` | Turn flow, item use, win/draw detection, notifying the UI |
| `view` | All JavaFX screens, drawing, animation and mouse/keyboard input |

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
        class Connect6Mode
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
    BoardListener <|.. GameView
    GameListener <|.. GameView
    GameView *-- GameController
    GameView *-- BoardView
    GameView *-- InfoPanel
    GameView *-- ItemBar
    GameView *-- ScoreBoard
    ItemBar --> GameView
    BoardView *-- EffectLayer
    BoardView *-- StoneShape
    BoardView --> BoardListener
    GameController --> GameListener
    GameController *-- Board
    GameController *-- "2" Player
    GameController *-- TurnRecord
    GameController --> GameMode
    GameController ..> WinChecker
    GameController ..> ItemFactory
    GameMode <|-- GomokuMode
    GameMode <|-- Connect6Mode
    Item <|-- BombItem
    Item <|-- UndoItem
    Item <|-- FreezeItem
    Item <|-- SwapItem
    ItemFactory ..> Item : creates
    Item ..> GameController : uses
    Player o-- Item
    MenuView ..> GameMode
```

---

### 1.2 `app` package

**Responsibility**
- Starts JavaFX and holds the single `Stage` (window).
- Switches between the menu, rules and game screens.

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
        -Stage stage
        +start(Stage primaryStage) void
        +showMenu() void
        +showRules() void
        +startGame(GameMode mode, boolean itemsEnabled) void
        +showScene(Scene scene) void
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
    Application <|-- Main
    Main ..> MenuView : creates
    Main ..> RulesView : creates
    Main ..> GameView : creates
    Main ..> GameMode : passes on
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
- Defines what differs between the two games: name, board size, win length, stones per turn.
- `GameController` only depends on `GameMode`, so either mode can be plugged in (polymorphism).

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
    class Connect6Mode {
        +Connect6Mode()
        +stonesForTurn(int turnNumber) int
        +getDescription() String
    }
    GameMode <|-- GomokuMode
    GameMode <|-- Connect6Mode
    note for GomokuMode "15 x 15, 1 stone per turn, 5 in a row"
    note for Connect6Mode "19 x 19, first turn 1 stone then 2, 6 in a row"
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
        -int ITEM_INTERVAL$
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
- Builds every screen with JavaFX and applies the shared style (`Theme`).
- Draws the board and stones, plays animations and effects.
- Turns mouse clicks / Esc into calls on `GameController`; redraws when `GameListener` callbacks arrive.
- Holds the UI-only state of aiming an item (pending item and chosen targets).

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
    class MenuView {
        -GameMode gomoku
        -GameMode connect6
        -RadioButton gomokuButton
        -RadioButton connect6Button
        -CheckBox itemBox
        -StoneShape[] waveStones
        -double waveAngle
        +MenuView(Main app)
        -createModeChoice() HBox
        -createModeCard(RadioButton button, GameMode mode) VBox
        -createItemChoice() VBox
        -createWave() HBox
        -moveWave() void
        -selectedMode() GameMode
    }
    class RulesView {
        +RulesView(Main app, Scene previous)
        -section(String heading, String text) VBox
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
        -VBox messageBox
        -GameController controller
        -BoardView boardView
        -StackPane resultScreen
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
        -createTopBar() BorderPane
        -startNewRound() void
        -chooseTarget(Position pos) void
        -refresh() void
        -normalHint() String
        -showMessage(String text) void
        -showResult(Player winner) void
    }
    class InfoPanel {
        -Label modeLabel
        -Label ruleLabel
        -StoneShape turnStone
        -Label turnLabel
        -Label turnNumberLabel
        -Label stonesLeftLabel
        -Label hintLabel
        -Label blackLabel
        -Label whiteLabel
        -Label scoreLabel
        +InfoPanel()
        +update(GameController game, ScoreBoard score) void
        +setHint(String text) void
        -statusText(GameController game, Player player) String
        -showTurnStone(Stone color) void
    }
    class ItemBar {
        -double SLOT_SIZE$
        -GameView gameView
        -Label titleLabel
        -HBox slots
        -Label infoLabel
        -Label opponentLabel
        -Button cancelButton
        +ItemBar(GameView gameView)
        +update(GameController game, Item pending) void
        -createItemButton(GameController game, Item item, boolean selected) Button
        -createEmptySlot() Label
        -infoText(GameController game, Player player) String
        -opponentText(Player opponent) String
    }
    class Theme {
        +String GOLD$
        +String TEXT$
        +String GREY$
        +String HINT$
        +String SCREEN$
        +String CARD$
        +String TOAST$
        +String OVERLAY$
        +String RESULT_CARD$
        -String MAIN_BUTTON$
        -String PLAIN_BUTTON$
        +label(String text, int size, String color, boolean bold) Label$
        +button(String text, boolean main) Button$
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
    GameListener <|.. GameView
    BoardListener <|.. GameView
    GameView *-- InfoPanel
    GameView *-- ItemBar
    GameView *-- BoardView
    ItemBar --> GameView : itemClicked() / cancelItem()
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
        -StoneShape[][] stones
        -Pane stoneLayer
        -Circle lastMoveDot
        -StoneShape ghost
        -Circle targetRing
        -EffectLayer effects
        -boolean targetMode
        -Position hovered
        +BoardView(int size, BoardListener listener)
        +sync(Board board, Position lastPlaced) void
        +setHoverMode(Stone ghostColor, boolean targetMode) void
        +getEffects() EffectLayer
        -drawBoard() void
        -addLabel(String text, double x, double y) void
        -addStone(int row, int col, Stone color) void
        -removeStone(int row, int col) void
        -changeStone(StoneShape stone, Stone newColor) void
        -handleMouseMoved(MouseEvent e) void
        -handleMouseClicked(MouseEvent e) void
        -updateHover() void
        -toPosition(double x, double y) Position
        -xOf(int col) double
        -yOf(int row) double
    }
    class EffectLayer {
        -double cell
        -Rectangle flash
        -List~Circle~ selectionRings
        +EffectLayer(double cell)
        +burst(Position pos, String color) void
        +flash(String color) void
        +cross(Position pos) void
        +showSelection(Position pos) void
        +clearSelection() void
        +showWinLine(List~Position~ line) void
        -xOf(int col) double
        -yOf(int row) double
    }
    class StoneShape {
        -Stone color
        +StoneShape(Stone color, double radius)
        +setColor(Stone color) void
        +getColor() Stone
    }
    class GameView {
        <<view>>
    }
    Pane <|-- BoardView
    Pane <|-- EffectLayer
    Circle <|-- StoneShape
    BoardView *-- EffectLayer
    BoardView *-- StoneShape : stones, ghost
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
| `start(Stage primaryStage)` *(override)* | public | `primaryStage`: window given by JavaFX | `void` | Sets title and minimum size, shows the menu, opens the window |
| `showMenu()` | public | — | `void` | Puts a new `MenuView` scene in the window |
| `showRules()` | public | — | `void` | Remembers the current scene and shows `RulesView` (Back returns to it) |
| `startGame(GameMode mode, boolean itemsEnabled)` | public | `mode`: chosen rule set; `itemsEnabled`: Item Mode on/off | `void` | Creates a `GameView`, shows it, gives it keyboard focus (for Esc) |
| `showScene(Scene scene)` | public | `scene`: an existing scene | `void` | Puts a previously shown scene back in the window |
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
| `Board(int size)` | public | `size`: lines per side (15 or 19) | — | Creates an empty `size × size` board |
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
| `getName()` | public | — | `String` | `"Gomoku"` or `"Connect6"` |
| `getBoardSize()` | public | — | `int` | Lines per side |
| `getWinLength()` | public | — | `int` | Stones in a row needed to win |
| `toString()` *(override)* | public | — | `String` | Mode name |

#### `GomokuMode` — extends `GameMode`

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GomokuMode()` | public | — | — | Calls `super("Gomoku", 15, 5)` |
| `stonesForTurn(int turnNumber)` *(override)* | public | `turnNumber` | `int` | Always `1` |
| `getDescription()` *(override)* | public | — | `String` | Gomoku rule summary |

#### `Connect6Mode` — extends `GameMode`

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Connect6Mode()` | public | — | — | Calls `super("Connect6", 19, 6)` |
| `stonesForTurn(int turnNumber)` *(override)* | public | `turnNumber` | `int` | `1` on turn 1, otherwise `2` |
| `getDescription()` *(override)* | public | — | `String` | Connect6 rule summary |

---

### 2.4 `item` package

#### `Item` — abstract
Base class of all power-ups.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `Item(String name, String description)` | protected | `name`; `description`: one-sentence effect | — | Stores name and description (called by subclasses) |
| `canUse(GameController game)` *(abstract)* | public | `game`: current round | `boolean` | `true` if the item would have an effect now |
| `apply(GameController game, Position[] targets)` *(abstract)* | public | `game`; `targets`: clicked points (empty if none needed) | `boolean` | Performs the effect; `false` if nothing changed |
| `getIcon()` *(abstract)* | public | — | `String` | Unicode symbol for the button |
| `getColor()` *(abstract)* | public | — | `String` | Hex colour for button and effects |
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
| `getIcon()` *(override)* | public | — | `String` | `"✹"` |
| `getColor()` *(override)* | public | — | `String` | `"#e74c3c"` (red) |

#### `UndoItem` — extends `Item`
Takes back all stones from the opponent's last turn (no target).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `UndoItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if the last turn was not skipped and at least one of its stones is still on the board in its owner's colour |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: empty | `boolean` | Calls `game.undoLastTurn()` |
| `getIcon()` *(override)* | public | — | `String` | `"↶"` |
| `getColor()` *(override)* | public | — | `String` | `"#8e44ad"` (purple) |

#### `FreezeItem` — extends `Item`
Opponent skips their next turn (no target).

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `FreezeItem()` | public | — | — | Sets name/description |
| `canUse(GameController game)` *(override)* | public | `game` | `boolean` | `true` if the opponent is not already frozen |
| `apply(GameController game, Position[] targets)` *(override)* | public | `game`; `targets`: empty | `boolean` | Sets the opponent's frozen flag |
| `getIcon()` *(override)* | public | — | `String` | `"❄"` |
| `getColor()` *(override)* | public | — | `String` | `"#3498db"` (blue) |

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
| `getIcon()` *(override)* | public | — | `String` | `"⇄"` |
| `getColor()` *(override)* | public | — | `String` | `"#e67e22"` (orange) |

#### `ItemFactory`
Static factory; the only place items are created.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `randomItem()` | public static | — | `Item` | New random item, each type 25 % |
| `allItems()` | public static | — | `List<Item>` | One of each item in fixed order (menu and rules page) |

---

### 2.5 `logic` package

#### `GameController`
Runs one round; no JavaFX.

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
| `giveItemIfDue(Player player)` | private | `player`: player who just finished | `void` | Every 2nd completed turn gives a random item if the bag has space |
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
| `isWin(Board board, Position pos, int winLength)` | public static | `board`; `pos`: stone to check; `winLength`: 5 or 6 | `boolean` | `true` if a winning line passes through `pos` (currently not called) |
| `findWinLine(Board board, Position pos, int winLength)` | public static | same as above | `List<Position>` | Stones of the winning line in order, or empty list |
| `collectLine(Board board, Position pos, int rowStep, int colStep, Stone color)` | private static | `rowStep`, `colStep`: direction; `color`: stone colour | `List<Position>` | Walks back to the start of the run, then forward collecting same-coloured stones |

---

### 2.6 `view` package

#### `GameView` — extends `StackPane`, implements `GameListener`, `BoardListener`
Game screen; connects clicks to `GameController` and redraws on callbacks.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `GameView(Main app, GameMode mode, boolean itemsEnabled)` | public | `app`: for screen switching; `mode`; `itemsEnabled` | — | Builds the layout, binds Esc to cancel, starts the first round |
| `createTopBar()` | private | — | `BorderPane` | Title plus How to Play / Restart / Main Menu buttons |
| `startNewRound()` | private | — | `void` | New `GameController` and `BoardView`, side panels rebuilt; score kept |
| `onCellClicked(Position pos)` *(BoardListener)* | public | `pos`: clicked point | `void` | Chooses an item target if aiming, otherwise places a stone; red cross if refused |
| `onRightClick()` *(BoardListener)* | public | — | `void` | Cancels aiming |
| `isHoverAllowed(Position pos)` *(BoardListener)* | public | `pos` | `boolean` | Preview only on empty points, or on valid targets while aiming |
| `itemClicked(Item item)` | public | `item`: clicked item button | `void` | Uses no-target items at once; starts aiming for Bomb/Swap; clicking again cancels |
| `cancelItem()` | public | — | `void` | Stops aiming; item stays in the bag |
| `chooseTarget(Position pos)` | private | `pos` | `void` | Validates and stores a target; uses the item when all targets are chosen |
| `onBoardChanged()` *(GameListener)* | public | — | `void` | Calls `boardView.sync()` |
| `onTurnChanged()` *(GameListener)* | public | — | `void` | Updates hint and side panels |
| `onGameOver(Player winner)` *(GameListener)* | public | `winner`: `null` = draw | `void` | Records score, flashes winning line, shows result after 1.1 s |
| `onItemUsed(Player user, Item item)` *(GameListener)* | public | `user`; `item` | `void` | Plays burst/flash effect and a message |
| `onItemReceived(Player player, Item item)` *(GameListener)* | public | `player`; `item` | `void` | Shows "received" message |
| `onTurnSkipped(Player player)` *(GameListener)* | public | `player` | `void` | Blue flash and "frozen" message |
| `refresh()` | private | — | `void` | Updates `InfoPanel`, `ItemBar` and hover mode |
| `normalHint()` | private | — | `String` | Hint text when not aiming an item |
| `showMessage(String text)` | private | `text` | `void` | Toast message that fades after ~2.5 s |
| `showResult(Player winner)` | private | `winner` | `void` | Result overlay with Play Again / View Board / Main Menu |

#### `BoardView` — extends `Pane`
Draws the board, syncs stones with animation, reports mouse input.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `BoardView(int size, BoardListener listener)` | public | `size`: 15/19; `listener`: receives clicks | — | Computes cell size, draws board, creates overlays, binds mouse events |
| `sync(Board board, Position lastPlaced)` | public | `board`: real board; `lastPlaced`: stone for the red dot (or `null`) | `void` | Animates differences: fade in new, fade out removed, blink changed colour |
| `setHoverMode(Stone ghostColor, boolean targetMode)` | public | `ghostColor`: preview colour; `targetMode`: aiming an item | `void` | Switches between ghost stone and red target ring |
| `getEffects()` | public | — | `EffectLayer` | The effect overlay |
| `drawBoard()` | private | — | `void` | Wood background, grid, coordinates, star points |
| `addLabel(String text, double x, double y)` | private | `text`; `x`, `y`: centre in pixels | `void` | Adds one coordinate label |
| `addStone(int row, int col, Stone color)` | private | `row`, `col`; `color` | `void` | Adds a stone with 200 ms fade-in |
| `removeStone(int row, int col)` | private | `row`, `col` | `void` | 300 ms fade-out, then removes the node |
| `changeStone(StoneShape stone, Stone newColor)` | private | `stone`; `newColor` | `void` | Blinks and recolours (Swap) |
| `handleMouseMoved(MouseEvent e)` | private | `e`: mouse event | `void` | Updates the hovered point |
| `handleMouseClicked(MouseEvent e)` | private | `e` | `void` | Left click → `onCellClicked`; right click → `onRightClick` |
| `updateHover()` | private | — | `void` | Shows/moves ghost or target ring if allowed |
| `toPosition(double x, double y)` | private | `x`, `y`: pixels | `Position` | Nearest board point, or `null` if outside |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | Pixel coordinate of a grid line |

#### `EffectLayer` — extends `Pane`
Transparent overlay for short visual effects.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `EffectLayer(double cell)` | public | `cell`: grid spacing | — | Creates the layer and the full-board flash rectangle |
| `burst(Position pos, String color)` | public | `pos`; `color`: hex | `void` | Expanding, fading ring (Bomb, Swap) |
| `flash(String color)` | public | `color`: hex | `void` | Whole-board colour flash (Undo, Freeze, skip) |
| `cross(Position pos)` | public | `pos` | `void` | Fading red X for an illegal click |
| `showSelection(Position pos)` | public | `pos` | `void` | Orange ring on a chosen target |
| `clearSelection()` | public | — | `void` | Removes all target rings |
| `showWinLine(List<Position> line)` | public | `line`: winning stones | `void` | Gold line and rings, blinking forever |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | Pixel coordinate (same formula as `BoardView`) |

#### `InfoPanel` — extends `VBox`
Right-side status panel.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `InfoPanel()` | public | — | — | Builds labels, turn box and score box |
| `update(GameController game, ScoreBoard score)` | public | `game`; `score` | `void` | Refreshes mode, turn, stones left, player status, score |
| `setHint(String text)` | public | `text` | `void` | Sets the hint line |
| `statusText(GameController game, Player player)` | private | `game`; `player` | `String` | e.g. `"White   2 item(s)   FROZEN"` |
| `showTurnStone(Stone color)` | private | `color` | `void` | Recolours the big turn stone with a fade |

#### `ItemBar` — extends `VBox`
Current player's three item slots.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `ItemBar(GameView gameView)` | public | `gameView`: receives item clicks | — | Builds title, slots, info lines, cancel button |
| `update(GameController game, Item pending)` | public | `game`; `pending`: item being aimed or `null` | `void` | Rebuilds slots, greys out unusable items, updates info text |
| `createItemButton(GameController game, Item item, boolean selected)` | private | `game`; `item`; `selected` | `Button` | Coloured item button |
| `createEmptySlot()` | private | — | `Label` | Dashed empty slot |
| `infoText(GameController game, Player player)` | private | `game`; `player` | `String` | Why items are disabled, or turns until next item |
| `opponentText(Player opponent)` | private | `opponent` | `String` | Lists the opponent's items |

#### `MenuView` — extends `VBox`
Main menu: mode choice, Item Mode, start.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `MenuView(Main app)` | public | `app`: to start the game or open rules | — | Builds title, choices and buttons |
| `createModeChoice()` | private | — | `HBox` | Two radio-button mode cards (one selectable) |
| `createModeCard(RadioButton button, GameMode mode)` | private | `button`; `mode` | `VBox` | Card with radio button, win-length stones, description |
| `createItemChoice()` | private | — | `VBox` | Item Mode check box and item list |
| `createWave()` | private | — | `HBox` | Six stones animated by a 30 ms `Timeline` |
| `moveWave()` | private | — | `void` | Moves each wave stone along a sine curve |
| `selectedMode()` | private | — | `GameMode` | Mode of the selected radio button |

#### `RulesView` — extends `BorderPane`
How to Play page.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `RulesView(Main app, Scene previous)` | public | `app`; `previous`: scene to return to | — | Builds scrollable rule cards and Back button |
| `section(String heading, String text)` | private | `heading`; `text` | `VBox` | One rule card |
| `itemSection()` | private | — | `VBox` | Card listing every item from `ItemFactory.allItems()` |

#### `StoneShape` — extends `Circle`
Stone graphic used on board, panels and menu.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `StoneShape(Stone color, double radius)` | public | `color`; `radius`: pixels | — | Creates a coloured circle |
| `setColor(Stone color)` | public | `color` | `void` | Sets fill/stroke for black or white |
| `getColor()` | public | — | `Stone` | Colour currently shown |

#### `Theme`
Shared colours/styles and static widget helpers.

| Method | Access | Parameters | Output | Purpose |
|---|---|---|---|---|
| `label(String text, int size, String color, boolean bold)` | public static | `text`; `size`: px; `color`: hex; `bold` | `Label` | Styled, wrapping label |
| `button(String text, boolean main)` | public static | `text`; `main`: gold main button or outlined | `Button` | Styled button |

#### `BoardListener` — interface
Implemented by `GameView`.

| Method | Parameters | Output | Called when |
|---|---|---|---|
| `onCellClicked(Position pos)` | `pos`: clicked point | `void` | Left click on the board |
| `onRightClick()` | — | `void` | Right click on the board |
| `isHoverAllowed(Position pos)` | `pos`: hovered point | `boolean` | Mouse moves; decides whether to show the preview |
