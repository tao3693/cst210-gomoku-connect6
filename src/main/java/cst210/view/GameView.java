package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.logic.GameController;
import cst210.logic.GameListener;
import cst210.mode.GameMode;
import cst210.model.Player;
import cst210.model.Position;
import cst210.model.ScoreBoard;
import cst210.model.Stone;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The game screen, laid out like a newspaper game column: a masthead with
 * the buttons at the top, the board diagram on the left, and on the right
 * the info panel, the item bar (Item Mode) and the move record.
 *
 * GameView connects the player and the GameController. As a BoardListener it
 * receives clicks from the board and calls the controller; as a GameListener
 * it is told by the controller when to redraw. It also remembers which item
 * the player is aiming with and which targets have been clicked so far.
 */
public class GameView extends StackPane implements GameListener, BoardListener {

    private final Main app;
    private final GameMode mode;
    private final boolean itemsEnabled;
    private final ScoreBoard scoreBoard = new ScoreBoard();   // kept when "Play Again" is pressed

    private final BorderPane layout = new BorderPane();
    private final InfoPanel infoPanel = new InfoPanel(() -> startNewRound());
    private final ItemBar itemBar = new ItemBar(this);
    private final MoveRecord moveRecord = new MoveRecord();

    private GameController controller;
    private BoardView boardView;

    private Item pendingItem;                                 // item waiting for target clicks
    private final List<Position> pendingTargets = new ArrayList<>();
    private Position[] lastTargets = new Position[0];         // targets of the last item, for its effect

    /** Creates the game screen and starts the first round. */
    public GameView(Main app, GameMode mode, boolean itemsEnabled) {
        this.app = app;
        this.mode = mode;
        this.itemsEnabled = itemsEnabled;
        Theme.apply(this);

        layout.setTop(createMasthead());
        layout.setRight(createSideColumn());
        layout.setPadding(new Insets(14, 36, 16, 36));
        getChildren().add(layout);

        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cancelItem();
            }
        });
        startNewRound();
    }

    /**
     * Creates the masthead: the title on the left, three buttons on the
     * right, and a thick and a thin rule underneath.
     */
    private VBox createMasthead() {
        Label title = Theme.label(mode.getName().toUpperCase(), Theme.headline(52), Theme.INK);

        Button rules = Theme.button("How to Play", false);
        Button restart = Theme.button("Restart", false);
        Button menu = Theme.button("Main Menu", false);
        rules.setOnAction(e -> app.showRules());
        restart.setOnAction(e -> startNewRound());
        menu.setOnAction(e -> app.showMenu());
        HBox buttons = new HBox(10, rules, restart, menu);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(title, gap, buttons);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("masthead");

        Region thinRule = new Region();
        thinRule.getStyleClass().add("thin-rule");
        VBox masthead = new VBox(3, row, thinRule);
        masthead.setPadding(new Insets(0, 0, 16, 0));
        return masthead;
    }

    /**
     * Creates the column on the right, separated from the board by a rule:
     * info panel, item bar (Item Mode only), move record and score.
     */
    private VBox createSideColumn() {
        VBox side = new VBox(16, infoPanel);
        if (itemsEnabled) {
            side.getChildren().add(itemBar);
        }
        Region recordRule = new Region();
        recordRule.getStyleClass().add("thin-rule");
        side.getChildren().addAll(recordRule, moveRecord, infoPanel.getScoreBox());
        VBox.setVgrow(moveRecord, Priority.ALWAYS);
        side.setPrefWidth(400);
        side.setMaxWidth(400);
        side.getStyleClass().add("column-rule");
        BorderPane.setMargin(side, new Insets(0, 0, 0, 12));
        return side;
    }

    /** Starts a new round with the same settings. The score is kept. */
    private void startNewRound() {
        controller = new GameController(mode, itemsEnabled, this);
        pendingItem = null;
        pendingTargets.clear();

        moveRecord.clear();
        boardView = new BoardView(mode.getBoardSize(), this, moveRecord);
        layout.setCenter(boardView);
        BorderPane.setAlignment(boardView, Pos.TOP_LEFT);

        refresh();
        infoPanel.setHint("");
    }

    // BoardListener methods (called by BoardView)

    /** A board point was clicked: choose an item target, or place a stone. */
    @Override
    public void onCellClicked(Position pos) {
        if (controller.isGameOver()) {
            return;
        }
        if (pendingItem != null) {
            chooseTarget(pos);
        } else if (!controller.placeStone(pos)) {
            boardView.getEffects().cross(pos);                // the point is already taken
        }
    }

    /** Right click cancels the item being aimed. */
    @Override
    public void onRightClick() {
        cancelItem();
    }

    /** The preview is shown on empty points, or on valid targets while aiming an item. */
    @Override
    public boolean isHoverAllowed(Position pos) {
        if (controller.isGameOver()) {
            return false;
        }
        if (pendingItem != null) {
            return controller.isValidItemTarget(pendingItem, pendingTargets.size(), pos);
        }
        return controller.getBoard().isEmpty(pos);
    }

    // Item handling (called by ItemBar)

    /**
     * An item button was clicked. Items without targets are used at once.
     * For Bomb and Swap the player now clicks targets on the board.
     * Clicking the item being aimed again cancels it.
     */
    public void itemClicked(Item item) {
        if (item == pendingItem) {
            cancelItem();
            return;
        }
        if (!controller.canUseItem(item)) {
            return;
        }
        if (item.needsTarget()) {
            pendingItem = item;
            pendingTargets.clear();
            boardView.getEffects().clearSelection();
            infoPanel.setHint(item.getTargetHint(0));
            refresh();
        } else {
            lastTargets = new Position[0];
            controller.useItem(item, lastTargets);
        }
    }

    /** Stops aiming the current item. The item stays in the bag. */
    public void cancelItem() {
        if (pendingItem == null) {
            return;
        }
        pendingItem = null;
        pendingTargets.clear();
        boardView.getEffects().clearSelection();
        infoPanel.setHint("");
        refresh();
    }

    /** Adds a clicked point to the item's targets, and uses the item when all are chosen. */
    private void chooseTarget(Position pos) {
        int step = pendingTargets.size();
        if (!controller.isValidItemTarget(pendingItem, step, pos)) {
            boardView.getEffects().cross(pos);
            return;
        }
        pendingTargets.add(pos);
        boardView.getEffects().showSelection(pos);
        if (pendingTargets.size() < pendingItem.getTargetCount()) {
            infoPanel.setHint(pendingItem.getTargetHint(pendingTargets.size()));   // Swap: second click
            refresh();
            return;
        }

        // All targets chosen: copy them into an array and use the item.
        lastTargets = new Position[pendingTargets.size()];
        for (int i = 0; i < lastTargets.length; i++) {
            lastTargets[i] = pendingTargets.get(i);
        }
        Item item = pendingItem;
        pendingItem = null;
        pendingTargets.clear();
        boardView.getEffects().clearSelection();
        controller.useItem(item, lastTargets);
    }

    // GameListener methods (called by GameController)

    /** Redraws the stones. */
    @Override
    public void onBoardChanged() {
        boardView.sync(controller.getBoard(), controller.getLastPlaced());
    }

    /** Updates the side panel and the item bar. */
    @Override
    public void onTurnChanged() {
        refresh();
    }

    /** Records the score, circles the winning line and shows Play Again after a short pause. */
    @Override
    public void onGameOver(Player winner) {
        Stone winnerColor = (winner == null) ? Stone.EMPTY : winner.getColor();
        scoreBoard.record(winnerColor);
        pendingItem = null;
        boardView.sync(controller.getBoard(), controller.getLastPlaced());
        boardView.getEffects().showWinLine(controller.getWinLine());
        infoPanel.setHint("");
        refresh();

        // Only show the result if Restart was not pressed during the pause.
        GameController finished = controller;
        Timeline pause = new Timeline(new KeyFrame(Duration.millis(900), e -> {
            if (controller == finished) {
                infoPanel.showPlayAgain();
            }
        }));
        pause.play();
    }

    /** Plays the item's effect and shows a message. */
    @Override
    public void onItemUsed(Player user, Item item) {
        for (Position pos : lastTargets) {
            boardView.getEffects().burst(pos, item.getColor());
        }
        if (!item.needsTarget()) {
            boardView.getEffects().flash(item.getColor());
        }
        infoPanel.showMessage(item, user.getName() + " used " + item.getName() + "!");
        lastTargets = new Position[0];
    }

    /** Tells the players who received which item. */
    @Override
    public void onItemReceived(Player player, Item item) {
        infoPanel.showMessage(item, player.getName() + " received " + item.getName());
    }

    /** Tells the players that a frozen player lost their turn. */
    @Override
    public void onTurnSkipped(Player player) {
        boardView.getEffects().flash(Theme.COLD);
        infoPanel.showMessage(null, player.getName() + " is frozen and skips a turn");
    }

    // Helper methods

    /** Updates the side panel, the item bar and the mouse preview. */
    private void refresh() {
        infoPanel.update(controller, scoreBoard);
        itemBar.update(controller, pendingItem);
        Stone ghostColor = controller.getCurrentPlayer().getColor();
        boardView.setHoverMode(ghostColor, pendingItem != null);
    }
}
