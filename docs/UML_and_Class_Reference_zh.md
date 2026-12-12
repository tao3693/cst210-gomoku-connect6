# 五子棋 & 六子棋 — UML 与类说明

对应报告 **3.1 UML Class Diagram** 和 **3.2 Description of Classes, Attributes and Methods**。
英文版：`UML_and_Class_Reference.md`；PNG 导出图：`docs/uml/`（01–09，与本文图的顺序一致）。

**图例**

| 符号 | 含义 | 符号 | 含义 |
|---|---|---|---|
| `+` | public | `<\|--` | 继承（extends） |
| `-` | private | `<\|..` | 实现（implements） |
| `#` | protected | `*--` | 组合（拥有，生命周期相同） |
| `~` | 包内可见（package-private） | `o--` | 聚合（持有） |
| 方法后 `*` / *斜体* | 抽象 | `-->` | 关联（保存引用） |
| 成员后 `$` / 下划线 | 静态 | `..>` | 依赖（使用 / 创建） |

---

## 第一部分 — UML 图

### 1.1 整体架构

#### 1.1.1 包图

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

| 包 | 职责 |
|---|---|
| `app` | 程序入口；持有窗口并切换界面 |
| `model` | 纯数据：棋盘、棋子、坐标、玩家、比分 |
| `mode` | 五子棋与六子棋之间不同的规则 |
| `item` | 道具模式的道具，以及创建道具的工厂 |
| `logic` | 回合流程、道具使用、胜负/平局判定、通知界面 |
| `view` | 所有 JavaFX 界面、绘制、动画和鼠标/键盘输入 |

#### 1.1.2 整体类图

`Stone` 和 `Position` 几乎被所有类使用，图中省略这些连线。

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

### 1.2 `app` 包

**职责**
- 启动 JavaFX，持有唯一的 `Stage`（窗口）。
- 在菜单、规则、游戏三个界面之间切换。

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

### 1.3 `model` 包

**职责**
- 保存棋子位置（`Board`），以及一个点上放的是什么（`Stone`、`Position`）。
- 保存每个玩家的颜色、道具包、冻结状态和已完成回合数（`Player`）。
- 记录多局比分（`ScoreBoard`）。
- 不包含游戏规则，也不使用 JavaFX。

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

### 1.4 `mode` 包

**职责**
- 定义两种玩法的不同之处：名称、棋盘大小、获胜连子数、每回合落子数。
- `GameController` 只依赖 `GameMode`，因此任一模式都可直接替换（多态）。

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

### 1.5 `item` 包

**职责**
- 定义四种道具。每个道具自己决定何时可用（`canUse`）和产生什么效果（`apply`）。
- 需要点击棋盘的道具（Bomb、Swap）还要定义目标数量和哪些目标有效。
- `ItemFactory` 是唯一创建道具的地方（随机发放、菜单和规则页用的完整列表）。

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

### 1.6 `logic` 包

**职责**
- `GameController` 管理一局：轮到谁、还剩几颗子、落子、使用道具、发放道具、冻结跳过、胜负/平局。
- `WinChecker` 查找经过某颗棋子的获胜连线。
- `TurnRecord` 保存一个已完成的回合（作为历史记录，Undo 道具会读取）。
- `GameListener` 是控制器通知界面重绘的回调接口（观察者模式），因此核心层不接触 JavaFX。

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

### 1.7 `view` 包

**职责**
- 用 JavaFX 构建所有界面，并统一使用 `Theme` 中的样式。
- 绘制棋盘和棋子，播放动画和特效。
- 把鼠标点击 / Esc 转为对 `GameController` 的调用；收到 `GameListener` 回调时重绘。
- 保存"正在瞄准道具"这一只属于界面的状态（待用道具和已选目标）。

#### 1.7.1 界面与侧栏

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

#### 1.7.2 棋盘绘制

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

## 第二部分 — 类说明（方法）

访问权限：`public` / `private` / `protected` / `package`（包内可见）。构造函数列在最前。

### 2.1 `app` 包

#### `Main` — 继承 `javafx.application.Application`
程序入口；持有窗口并切换界面。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `start(Stage primaryStage)` *(重写)* | public | `primaryStage`：JavaFX 提供的窗口 | `void` | 设置标题和最小尺寸，显示菜单，打开窗口 |
| `showMenu()` | public | — | `void` | 把新的 `MenuView` 场景放进窗口 |
| `showRules()` | public | — | `void` | 记住当前场景并显示 `RulesView`（Back 返回该场景） |
| `startGame(GameMode mode, boolean itemsEnabled)` | public | `mode`：所选规则；`itemsEnabled`：是否开启道具模式 | `void` | 创建并显示 `GameView`，并让它获得键盘焦点（用于 Esc） |
| `showScene(Scene scene)` | public | `scene`：已存在的场景 | `void` | 把之前的场景放回窗口 |
| `main(String[] args)` | public static | `args`：命令行参数 | `void` | 启动 JavaFX 程序 |

---

### 2.2 `model` 包

#### `Stone` — 枚举
取值：`BLACK`、`WHITE`、`EMPTY`。没有自定义方法（只有自带的 `values()` / `valueOf()`）。

#### `Position`
不可变的棋盘坐标（行、列）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `Position(int row, int col)` | public | `row`、`col`：从 0 开始的下标 | — | 创建坐标点 |
| `getRow()` | public | — | `int` | 行号（0 = 最上面） |
| `getCol()` | public | — | `int` | 列号（0 = 最左边） |
| `toString()` *(重写)* | public | — | `String` | 棋盘标签，如 `"H8"`；跳过字母 I |

#### `Board`
棋子的二维网格；不知道轮到谁，也不判断胜负。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `Board(int size)` | public | `size`：每边线数（15 或 19） | — | 创建空的 `size × size` 棋盘 |
| `place(Position pos, Stone stone)` | public | `pos`：坐标；`stone`：要放的颜色 | `void` | 设置该点并更新棋子计数；棋盘外的点忽略 |
| `remove(Position pos)` | public | `pos`：坐标 | `void` | 清空该点（调用 `place` 放 `EMPTY`） |
| `get(int row, int col)` | public | `row`、`col` | `Stone` | 该点的棋子；棋盘外返回 `EMPTY` |
| `get(Position pos)` | public | `pos` | `Stone` | `get(row, col)` 的重载 |
| `isEmpty(Position pos)` | public | `pos` | `boolean` | 该点没有棋子时为 `true` |
| `isInside(int row, int col)` | public | `row`、`col` | `boolean` | 该点在棋盘内时为 `true` |
| `isFull()` | public | — | `boolean` | 棋盘下满时为 `true`（平局） |
| `count(Stone stone)` | public | `stone`：要统计的颜色 | `int` | 棋盘上该颜色棋子的数量 |
| `getSize()` | public | — | `int` | 每边线数 |

#### `Player`
玩家的颜色、道具包（最多 3 个）、冻结标记和已完成回合数。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `Player(String name, Stone color)` | public | `name`：`"Black"`/`"White"`；`color`：棋子颜色 | — | 创建道具包为空的玩家 |
| `addItem(Item item)` | public | `item`：新道具 | `boolean` | 放入道具包；包满时返回 `false` |
| `removeItem(Item item)` | public | `item`：已用的道具 | `void` | 从道具包中移除 |
| `hasItem(Item item)` | public | `item` | `boolean` | 包里有这个道具对象时为 `true` |
| `getItems()` | public | — | `List<Item>` | 道具包的副本（保护真实列表） |
| `isBagFull()` | public | — | `boolean` | 道具数达到 `MAX_ITEMS` 时为 `true` |
| `isFrozen()` | public | — | `boolean` | 下一回合会被跳过时为 `true` |
| `setFrozen(boolean frozen)` | public | `frozen`：新状态 | `void` | 设置或清除冻结标记 |
| `getTurnsCompleted()` | public | — | `int` | 实际下过的回合数（被跳过的不算） |
| `addCompletedTurn()` | public | — | `void` | 回合结束时回合数加 1 |
| `getName()` | public | — | `String` | 玩家名 |
| `getColor()` | public | — | `Stone` | 棋子颜色 |
| `toString()` *(重写)* | public | — | `String` | 玩家名 |

#### `ScoreBoard`
多局的胜场和平局数（使用默认构造函数）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `record(Stone winner)` | public | `winner`：`BLACK`、`WHITE`，平局传 `EMPTY` | `void` | 记录一局结果 |
| `getBlackWins()` | public | — | `int` | 黑方胜局数 |
| `getWhiteWins()` | public | — | `int` | 白方胜局数 |
| `getDraws()` | public | — | `int` | 平局数 |
| `toString()` *(重写)* | public | — | `String` | `"Black x : y White   (draws: z)"` |

---

### 2.3 `mode` 包

#### `GameMode` — 抽象类
公共规则数值，以及每种模式各自实现的抽象规则。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `GameMode(String name, int boardSize, int winLength)` | protected | `name`；`boardSize`：每边线数；`winLength`：获胜连子数 | — | 保存公共数值（由子类调用） |
| `stonesForTurn(int turnNumber)` *(抽象)* | public | `turnNumber`：1 = 黑方第一回合 | `int` | 本回合需要落几颗子 |
| `getDescription()` *(抽象)* | public | — | `String` | 一行规则简介 |
| `getName()` | public | — | `String` | `"Gomoku"` 或 `"Connect6"` |
| `getBoardSize()` | public | — | `int` | 每边线数 |
| `getWinLength()` | public | — | `int` | 获胜所需连子数 |
| `toString()` *(重写)* | public | — | `String` | 模式名 |

#### `GomokuMode` — 继承 `GameMode`

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `GomokuMode()` | public | — | — | 调用 `super("Gomoku", 15, 5)` |
| `stonesForTurn(int turnNumber)` *(重写)* | public | `turnNumber` | `int` | 始终为 `1` |
| `getDescription()` *(重写)* | public | — | `String` | 五子棋规则简介 |

#### `Connect6Mode` — 继承 `GameMode`

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `Connect6Mode()` | public | — | — | 调用 `super("Connect6", 19, 6)` |
| `stonesForTurn(int turnNumber)` *(重写)* | public | `turnNumber` | `int` | 第 1 回合为 `1`，之后为 `2` |
| `getDescription()` *(重写)* | public | — | `String` | 六子棋规则简介 |

---

### 2.4 `item` 包

#### `Item` — 抽象类
所有道具的父类。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `Item(String name, String description)` | protected | `name`；`description`：一句话效果说明 | — | 保存名称和说明（由子类调用） |
| `canUse(GameController game)` *(抽象)* | public | `game`：当前对局 | `boolean` | 道具此刻能产生效果时为 `true` |
| `apply(GameController game, Position[] targets)` *(抽象)* | public | `game`；`targets`：点击的坐标（不需要目标时为空数组） | `boolean` | 执行效果；没有任何改变时返回 `false` |
| `getIcon()` *(抽象)* | public | — | `String` | 按钮上的 Unicode 图标 |
| `getColor()` *(抽象)* | public | — | `String` | 按钮和特效用的十六进制颜色 |
| `getTargetCount()` | public | — | `int` | 需要点击棋盘的次数；默认 `0` |
| `needsTarget()` | public | — | `boolean` | 即 `getTargetCount() > 0` |
| `isValidTarget(GameController game, int step, Position pos)` | public | `game`；`step`：0 = 第一次点击，1 = 第二次；`pos`：点击的坐标 | `boolean` | 校验一次点击；默认 `false` |
| `getTargetHint(int step)` | public | `step` | `String` | 选择目标时显示的提示；默认 `""` |
| `getName()` | public | — | `String` | 道具名 |
| `getDescription()` | public | — | `String` | 效果说明（规则页使用） |
| `toString()` *(重写)* | public | — | `String` | 道具名 |

#### `BombItem` — 继承 `Item`
移除对方一颗棋子（1 个目标）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `BombItem()` | public | — | — | 设置名称和说明 |
| `canUse(GameController game)` *(重写)* | public | `game` | `boolean` | 对方至少有一颗棋子时为 `true` |
| `apply(GameController game, Position[] targets)` *(重写)* | public | `game`；`targets`：恰好 1 颗对方棋子 | `boolean` | 移除该棋子；目标无效时返回 `false` |
| `getTargetCount()` *(重写)* | public | — | `int` | `1` |
| `isValidTarget(GameController game, int step, Position pos)` *(重写)* | public | `game`；`step`；`pos` | `boolean` | `pos` 上是对方棋子时为 `true` |
| `getTargetHint(int step)` *(重写)* | public | `step` | `String` | "Click an opponent stone…" |
| `getIcon()` *(重写)* | public | — | `String` | `"✹"` |
| `getColor()` *(重写)* | public | — | `String` | `"#e74c3c"`（红） |

#### `UndoItem` — 继承 `Item`
撤回对方上一回合放下的所有棋子（无需目标）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `UndoItem()` | public | — | — | 设置名称和说明 |
| `canUse(GameController game)` *(重写)* | public | `game` | `boolean` | 上一回合没有被跳过，且其中至少一颗棋子仍以原颜色留在棋盘上时为 `true` |
| `apply(GameController game, Position[] targets)` *(重写)* | public | `game`；`targets`：空数组 | `boolean` | 调用 `game.undoLastTurn()` |
| `getIcon()` *(重写)* | public | — | `String` | `"↶"` |
| `getColor()` *(重写)* | public | — | `String` | `"#8e44ad"`（紫） |

#### `FreezeItem` — 继承 `Item`
对方跳过下一回合（无需目标）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `FreezeItem()` | public | — | — | 设置名称和说明 |
| `canUse(GameController game)` *(重写)* | public | `game` | `boolean` | 对方尚未被冻结时为 `true` |
| `apply(GameController game, Position[] targets)` *(重写)* | public | `game`；`targets`：空数组 | `boolean` | 把对方设为冻结 |
| `getIcon()` *(重写)* | public | — | `String` | `"❄"` |
| `getColor()` *(重写)* | public | — | `String` | `"#3498db"`（蓝） |

#### `SwapItem` — 继承 `Item`
己方一颗棋子与对方一颗棋子互换（2 个目标）。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `SwapItem()` | public | — | — | 设置名称和说明 |
| `canUse(GameController game)` *(重写)* | public | `game` | `boolean` | 双方都至少有一颗棋子时为 `true` |
| `apply(GameController game, Position[] targets)` *(重写)* | public | `game`；`targets`：[己方棋子, 对方棋子] | `boolean` | 交换两颗棋子的颜色 |
| `getTargetCount()` *(重写)* | public | — | `int` | `2` |
| `isValidTarget(GameController game, int step, Position pos)` *(重写)* | public | `game`；`step`：0 = 己方棋子，1 = 对方棋子；`pos` | `boolean` | 按步骤检查所点棋子的颜色 |
| `getTargetHint(int step)` *(重写)* | public | `step` | `String` | 第一次或第二次点击的提示 |
| `getIcon()` *(重写)* | public | — | `String` | `"⇄"` |
| `getColor()` *(重写)* | public | — | `String` | `"#e67e22"`（橙） |

#### `ItemFactory`
静态工厂；只有这里会创建道具。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `randomItem()` | public static | — | `Item` | 随机生成一个新道具，每种概率 25 % |
| `allItems()` | public static | — | `List<Item>` | 按固定顺序每种各一个（菜单和规则页使用） |

---

### 2.5 `logic` 包

#### `GameController`
管理一局游戏；不使用 JavaFX。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `GameController(GameMode mode, boolean itemsEnabled, GameListener listener)` | public | `mode`：规则；`itemsEnabled`：道具模式；`listener`：要通知的界面 | — | 创建棋盘和玩家；黑方从第 1 回合开始 |
| `placeStone(Position pos)` | public | `pos`：点击的坐标 | `boolean` | 落子，然后依次检查胜利 → 棋盘满 → 回合结束；对局已结束、在棋盘外或已有棋子时返回 `false` |
| `useItem(Item item, Position[] targets)` | public | `item`：包里的道具；`targets`：点击的坐标 | `boolean` | 执行道具、从包中移除、通知界面，Swap 后检查胜利；不允许时返回 `false` |
| `canUseItem(Item item)` | public | `item` | `boolean` | 道具模式开启、对局未结束、本回合未用道具且未落子、道具在包中、且 `item.canUse()` 为真 |
| `isValidItemTarget(Item item, int step, Position pos)` | public | `item`；`step`；`pos` | `boolean` | 坐标在棋盘内且 `item.isValidTarget()` 接受 |
| `getLastTurn()` | public | — | `TurnRecord` | 最近一个已完成回合（即对方的），没有则为 `null` |
| `undoLastTurn()` | public | — | `void` | 从历史中移除最近一回合，并移除其中仍为原颜色的棋子 |
| `getBoard()` | public | — | `Board` | 棋盘 |
| `getCurrentPlayer()` | public | — | `Player` | 当前回合的玩家 |
| `getOpponent()` | public | — | `Player` | 等待中的玩家 |
| `getBlack()` / `getWhite()` | public | — | `Player` | 黑方 / 白方玩家 |
| `getMode()` | public | — | `GameMode` | 本局规则 |
| `getTurnNumber()` | public | — | `int` | 当前回合编号（1 = 黑方第一回合） |
| `getStonesLeft()` | public | — | `int` | 本回合还需落几颗子 |
| `getStonesPlaced()` | public | — | `int` | 本回合已落几颗子 |
| `isItemsEnabled()` | public | — | `boolean` | 是否开启道具模式 |
| `isItemUsedThisTurn()` | public | — | `boolean` | 本回合是否已用过道具 |
| `getLastPlaced()` | public | — | `Position` | 最新一颗棋子（仍在棋盘上时），否则 `null` |
| `isGameOver()` | public | — | `boolean` | 分出胜负或平局后为 `true` |
| `getWinner()` | public | — | `Player` | 胜者；进行中或平局为 `null` |
| `getWinLine()` | public | — | `List<Position>` | 获胜连线的副本（无胜者时为空） |
| `endTurn()` | private | — | `void` | 计入回合数、按需发道具、存入历史、换人；下一位被冻结则直接跳过 |
| `startNextTurn()` | private | — | `void` | 切换玩家并重置本回合计数 |
| `giveItemIfDue(Player player)` | private | `player`：刚结束回合的玩家 | `void` | 每完成 2 个回合，在包未满时随机发一个道具 |
| `checkWinAfterItem(Position[] changed)` | private | `changed`：道具改动过的坐标 | `void` | 检查这些坐标是否形成连线；先检查使用道具的一方 |
| `finishGame(Player theWinner, List<Position> line)` | private | `theWinner`：胜者，平局为 `null`；`line`：获胜棋子 | `void` | 设置结束状态并调用 `onGameOver` |

#### `GameListener` — 接口
由 `GameView` 实现；所有方法返回 `void`。

| 方法 | 参数 | 调用时机 |
|---|---|---|
| `onBoardChanged()` | — | 有棋子被放下或移除 |
| `onTurnChanged()` | — | 换人，或本回合剩余落子数变化 |
| `onGameOver(Player winner)` | `winner`：平局为 `null` | 一局结束 |
| `onItemUsed(Player user, Item item)` | `user`；`item` | 道具使用成功 |
| `onItemReceived(Player player, Item item)` | `player`；`item` | 玩家获得新道具 |
| `onTurnSkipped(Player player)` | `player`：被冻结的玩家 | 被冻结玩家的回合被跳过 |

#### `TurnRecord`
一个已完成的回合：所属颜色、落下的棋子、是否被跳过。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `TurnRecord(Stone color, boolean skipped)` | public | `color`：所属方；`skipped`：被冻结的回合为 `true` | — | 创建空记录 |
| `addPlaced(Position pos)` | package | `pos`：落下的棋子 | `void` | 添加一颗棋子（只有 `GameController` 调用） |
| `getColor()` | public | — | `Stone` | 所属颜色 |
| `getPlaced()` | public | — | `List<Position>` | 落子坐标的副本 |
| `isSkipped()` | public | — | `boolean` | 因 Freeze 被跳过时为 `true` |

#### `WinChecker`
静态工具类；只检查经过指定棋子的连线。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `isWin(Board board, Position pos, int winLength)` | public static | `board`；`pos`：要检查的棋子；`winLength`：5 或 6 | `boolean` | 有获胜连线经过 `pos` 时为 `true`（目前没有被调用） |
| `findWinLine(Board board, Position pos, int winLength)` | public static | 同上 | `List<Position>` | 按顺序返回获胜连线上的棋子，没有则为空列表 |
| `collectLine(Board board, Position pos, int rowStep, int colStep, Stone color)` | private static | `rowStep`、`colStep`：方向；`color`：棋子颜色 | `List<Position>` | 先往回走到连续同色棋子的起点，再向前收集整段 |

---

### 2.6 `view` 包

#### `GameView` — 继承 `StackPane`，实现 `GameListener`、`BoardListener`
游戏界面；把点击传给 `GameController`，收到回调时重绘。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `GameView(Main app, GameMode mode, boolean itemsEnabled)` | public | `app`：用于切换界面；`mode`；`itemsEnabled` | — | 搭建布局，绑定 Esc 取消，开始第一局 |
| `createTopBar()` | private | — | `BorderPane` | 标题加 How to Play / Restart / Main Menu 按钮 |
| `startNewRound()` | private | — | `void` | 新建 `GameController` 和 `BoardView`，重建侧栏；保留比分 |
| `onCellClicked(Position pos)` *(BoardListener)* | public | `pos`：点击的坐标 | `void` | 瞄准道具时选择目标，否则落子；被拒绝时显示红叉 |
| `onRightClick()` *(BoardListener)* | public | — | `void` | 取消瞄准 |
| `isHoverAllowed(Position pos)` *(BoardListener)* | public | `pos` | `boolean` | 只在空点上显示预览；瞄准时只在有效目标上显示 |
| `itemClicked(Item item)` | public | `item`：被点击的道具按钮 | `void` | 无需目标的道具立即使用；Bomb/Swap 进入瞄准；再点一次取消 |
| `cancelItem()` | public | — | `void` | 停止瞄准；道具留在包中 |
| `chooseTarget(Position pos)` | private | `pos` | `void` | 校验并保存目标；选满后使用道具 |
| `onBoardChanged()` *(GameListener)* | public | — | `void` | 调用 `boardView.sync()` |
| `onTurnChanged()` *(GameListener)* | public | — | `void` | 更新提示和侧栏 |
| `onGameOver(Player winner)` *(GameListener)* | public | `winner`：`null` = 平局 | `void` | 记录比分，让获胜连线闪烁，1.1 秒后显示结果 |
| `onItemUsed(Player user, Item item)` *(GameListener)* | public | `user`；`item` | `void` | 播放扩散/闪屏特效并显示消息 |
| `onItemReceived(Player player, Item item)` *(GameListener)* | public | `player`；`item` | `void` | 显示"获得道具"消息 |
| `onTurnSkipped(Player player)` *(GameListener)* | public | `player` | `void` | 蓝色闪屏并显示"被冻结"消息 |
| `refresh()` | private | — | `void` | 更新 `InfoPanel`、`ItemBar` 和悬停模式 |
| `normalHint()` | private | — | `String` | 未瞄准道具时的提示文字 |
| `showMessage(String text)` | private | `text` | `void` | 顶部提示消息，约 2.5 秒后淡出 |
| `showResult(Player winner)` | private | `winner` | `void` | 结果遮罩层，含 Play Again / View Board / Main Menu |

#### `BoardView` — 继承 `Pane`
绘制棋盘，带动画地同步棋子，上报鼠标输入。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `BoardView(int size, BoardListener listener)` | public | `size`：15/19；`listener`：接收点击 | — | 计算格距，画棋盘，创建覆盖层，绑定鼠标事件 |
| `sync(Board board, Position lastPlaced)` | public | `board`：真实棋盘；`lastPlaced`：标红点的棋子（或 `null`） | `void` | 按差异播放动画：新子淡入，移除的淡出，变色的闪烁 |
| `setHoverMode(Stone ghostColor, boolean targetMode)` | public | `ghostColor`：预览颜色；`targetMode`：是否在瞄准道具 | `void` | 在半透明预览棋子和红色目标圈之间切换 |
| `getEffects()` | public | — | `EffectLayer` | 特效覆盖层 |
| `drawBoard()` | private | — | `void` | 木纹底色、网格、坐标、星位 |
| `addLabel(String text, double x, double y)` | private | `text`；`x`、`y`：中心像素 | `void` | 添加一个坐标标签 |
| `addStone(int row, int col, Stone color)` | private | `row`、`col`；`color` | `void` | 添加棋子，200 ms 淡入 |
| `removeStone(int row, int col)` | private | `row`、`col` | `void` | 300 ms 淡出后移除节点 |
| `changeStone(StoneShape stone, Stone newColor)` | private | `stone`；`newColor` | `void` | 闪烁并改色（Swap） |
| `handleMouseMoved(MouseEvent e)` | private | `e`：鼠标事件 | `void` | 更新悬停的坐标 |
| `handleMouseClicked(MouseEvent e)` | private | `e` | `void` | 左键 → `onCellClicked`；右键 → `onRightClick` |
| `updateHover()` | private | — | `void` | 允许时显示/移动预览棋子或目标圈 |
| `toPosition(double x, double y)` | private | `x`、`y`：像素 | `Position` | 最近的棋盘坐标；棋盘外返回 `null` |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | 网格线的像素坐标 |

#### `EffectLayer` — 继承 `Pane`
用于短暂视觉特效的透明覆盖层。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `EffectLayer(double cell)` | public | `cell`：格距 | — | 创建覆盖层和全盘闪屏矩形 |
| `burst(Position pos, String color)` | public | `pos`；`color`：十六进制颜色 | `void` | 扩散并淡出的圆环（Bomb、Swap） |
| `flash(String color)` | public | `color`：十六进制颜色 | `void` | 全盘颜色闪烁（Undo、Freeze、跳过回合） |
| `cross(Position pos)` | public | `pos` | `void` | 非法点击时显示淡出的红叉 |
| `showSelection(Position pos)` | public | `pos` | `void` | 在已选目标上画橙色圆环 |
| `clearSelection()` | public | — | `void` | 移除所有目标圆环 |
| `showWinLine(List<Position> line)` | public | `line`：获胜棋子 | `void` | 金色连线和圆环，持续闪烁 |
| `xOf(int col)` / `yOf(int row)` | private | `col` / `row` | `double` | 像素坐标（与 `BoardView` 公式相同） |

#### `InfoPanel` — 继承 `VBox`
右侧状态面板。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `InfoPanel()` | public | — | — | 创建各标签、回合框和比分框 |
| `update(GameController game, ScoreBoard score)` | public | `game`；`score` | `void` | 刷新模式、回合、剩余落子、玩家状态和比分 |
| `setHint(String text)` | public | `text` | `void` | 设置提示行 |
| `statusText(GameController game, Player player)` | private | `game`；`player` | `String` | 例如 `"White   2 item(s)   FROZEN"` |
| `showTurnStone(Stone color)` | private | `color` | `void` | 带淡入效果地给回合大棋子换色 |

#### `ItemBar` — 继承 `VBox`
当前玩家的三个道具格。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `ItemBar(GameView gameView)` | public | `gameView`：接收道具点击 | — | 创建标题、道具格、说明行、取消按钮 |
| `update(GameController game, Item pending)` | public | `game`；`pending`：正在瞄准的道具或 `null` | `void` | 重建道具格，置灰不可用的道具，更新说明 |
| `createItemButton(GameController game, Item item, boolean selected)` | private | `game`；`item`；`selected` | `Button` | 带颜色的道具按钮 |
| `createEmptySlot()` | private | — | `Label` | 虚线空格 |
| `infoText(GameController game, Player player)` | private | `game`；`player` | `String` | 道具为何不可用，或距下一个道具还有几回合 |
| `opponentText(Player opponent)` | private | `opponent` | `String` | 列出对方的道具 |

#### `MenuView` — 继承 `VBox`
主菜单：选择模式、道具模式、开始游戏。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `MenuView(Main app)` | public | `app`：用于开始游戏或打开规则页 | — | 创建标题、选项和按钮 |
| `createModeChoice()` | private | — | `HBox` | 两张单选模式卡片（只能选一个） |
| `createModeCard(RadioButton button, GameMode mode)` | private | `button`；`mode` | `VBox` | 含单选按钮、连子示意和规则简介的卡片 |
| `createItemChoice()` | private | — | `VBox` | 道具模式复选框和道具列表 |
| `createWave()` | private | — | `HBox` | 由 30 ms `Timeline` 驱动的六颗跳动棋子 |
| `moveWave()` | private | — | `void` | 按正弦曲线移动每颗跳动棋子 |
| `selectedMode()` | private | — | `GameMode` | 当前选中的模式 |

#### `RulesView` — 继承 `BorderPane`
How to Play 规则页。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `RulesView(Main app, Scene previous)` | public | `app`；`previous`：要返回的场景 | — | 创建可滚动的规则卡片和 Back 按钮 |
| `section(String heading, String text)` | private | `heading`；`text` | `VBox` | 一张规则卡片 |
| `itemSection()` | private | — | `VBox` | 列出 `ItemFactory.allItems()` 中每个道具的卡片 |

#### `StoneShape` — 继承 `Circle`
棋子图形，用于棋盘、侧栏和菜单。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `StoneShape(Stone color, double radius)` | public | `color`；`radius`：像素 | — | 创建带颜色的圆 |
| `setColor(Stone color)` | public | `color` | `void` | 设置黑子或白子的填充和描边 |
| `getColor()` | public | — | `Stone` | 当前显示的颜色 |

#### `Theme`
公共颜色/样式和静态控件辅助方法。

| 方法 | 访问 | 参数 | 返回 | 作用 |
|---|---|---|---|---|
| `label(String text, int size, String color, boolean bold)` | public static | `text`；`size`：像素；`color`：十六进制；`bold` | `Label` | 带样式、自动换行的标签 |
| `button(String text, boolean main)` | public static | `text`；`main`：金色主按钮或描边按钮 | `Button` | 带样式的按钮 |

#### `BoardListener` — 接口
由 `GameView` 实现。

| 方法 | 参数 | 返回 | 调用时机 |
|---|---|---|---|
| `onCellClicked(Position pos)` | `pos`：点击的坐标 | `void` | 左键点击棋盘 |
| `onRightClick()` | — | `void` | 右键点击棋盘 |
| `isHoverAllowed(Position pos)` | `pos`：悬停的坐标 | `boolean` | 鼠标移动时，决定是否显示预览 |
