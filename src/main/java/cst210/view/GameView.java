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
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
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
    private final InfoPanel infoPanel = new InfoPanel();
    private final ItemBar itemBar = new ItemBar(this);
    private final MoveRecord moveRecord = new MoveRecord();
    private final VBox messageBox = new VBox(8);              // short messages under the masthead

    private GameController controller;
    private BoardView boardView;
    private StackPane resultScreen;                           // shown when a round ends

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
        // Messages are centred over the board, just below the masthead.
        messageBox.setAlignment(Pos.TOP_CENTER);
        messageBox.setPadding(new Insets(104, 0, 0, 36));
        messageBox.setMaxWidth(36 + BoardView.PIXELS);
        StackPane.setAlignment(messageBox, Pos.TOP_LEFT);
        messageBox.setMouseTransparent(true);                 // messages must not block clicks
        getChildren().addAll(layout, messageBox);

        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cancelItem();
            }
        });
        startNewRound();
    }

    /**
     * Creates the masthead: the title (and "Item Mode") on the left, three
     * buttons on the right, and a thick and a thin rule underneath.
     */
    private VBox createMasthead() {
        Label title = Theme.label(mode.getName().toUpperCase(), Theme.headline(52), Theme.INK);
        HBox name = new HBox(16, title);
        name.setAlignment(Pos.BASELINE_LEFT);
        if (itemsEnabled) {
            name.getChildren().add(Theme.label("Item Mode", Theme.strong(20), Theme.GREY));
        }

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
        HBox row = new HBox(name, gap, buttons);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("masthead");

        Region thinRule = new Region();
        thinRule.getStyleClass().add("thin-rule");
        VBox masthead = new VBox(3, row, thinRule);
        masthead.setPadding(new Insets(0, 0, 16, 0));
        return masthead;
    }

    /** Creates the column on the right: info panel, item bar (Item Mode only) and move record. */
    private VBox createSideColumn() {
        VBox side = new VBox(16, infoPanel);
        if (itemsEnabled) {
            side.getChildren().add(itemBar);
        }
        Region recordRule = new Region();
        recordRule.getStyleClass().add("thin-rule");
        side.getChildren().addAll(recordRule, moveRecord);
        VBox.setVgrow(moveRecord, Priority.ALWAYS);
        side.setPrefWidth(396);
        side.setMaxWidth(396);
        side.setPadding(new Insets(0, 0, 0, 32));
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

        getChildren().remove(resultScreen);
        refresh();
        infoPanel.setHint("Black moves first. Click the board to place a stone.");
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
        infoPanel.setHint("Item cancelled. Place a stone or choose another item.");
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

    /** Updates the side panel, item bar and hint. */
    @Override
    public void onTurnChanged() {
        if (!controller.isGameOver() && pendingItem == null) {
            infoPanel.setHint(normalHint());
        }
        refresh();
    }

    /** Records the score, makes the winning line flash and shows the result after a short pause. */
    @Override
    public void onGameOver(Player winner) {
        Stone winnerColor = (winner == null) ? Stone.EMPTY : winner.getColor();
        scoreBoard.record(winnerColor);
        pendingItem = null;
        boardView.sync(controller.getBoard(), controller.getLastPlaced());
        boardView.getEffects().showWinLine(controller.getWinLine());
        if (winner == null) {
            infoPanel.setHint("The board is full and nobody made a line.");
        } else {
            infoPanel.setHint(winner.getName() + " made " + controller.getWinLine().size() + " in a row!");
        }
        refresh();

        // Only show the result if Restart was not pressed during the pause.
        GameController finished = controller;
        Timeline pause = new Timeline(new KeyFrame(Duration.millis(1100), e -> {
            if (controller == finished) {
                showResult(winner);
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
        showMessage(item, user.getName() + " used " + item.getName() + "!");
        lastTargets = new Position[0];
    }

    /** Tells the players who received which item. */
    @Override
    public void onItemReceived(Player player, Item item) {
        showMessage(item, player.getName() + " received " + item.getName());
    }

    /** Tells the players that a frozen player lost their turn. */
    @Override
    public void onTurnSkipped(Player player) {
        boardView.getEffects().flash(Theme.COLD);
        showMessage(null, player.getName() + " is frozen and skips a turn");
    }

    // Helper methods

    /** Updates the side panel, the item bar and the mouse preview. */
    private void refresh() {
        infoPanel.update(controller, scoreBoard);
        itemBar.update(controller, pendingItem);
        Stone ghostColor = controller.getCurrentPlayer().getColor();
        boardView.setHoverMode(ghostColor, pendingItem != null);
    }

    /** Returns the hint shown when the player is not aiming an item. */
    private String normalHint() {
        Player player = controller.getCurrentPlayer();
        String stones = controller.getStonesLeft() == 1 ? "a stone" : controller.getStonesLeft() + " stones";
        if (controller.getStonesPlaced() > 0) {
            return player.getName() + ": place your next stone.";
        }
        if (controller.isItemUsedThisTurn()) {
            return "Item used. " + player.getName() + ": now place " + stones + ".";
        }
        String hint = player.getName() + ": click the board to place " + stones + ".";
        for (Item item : player.getItems()) {
            if (controller.canUseItem(item)) {
                return hint + " You may use an item first.";
            }
        }
        return hint;
    }

    /**
     * Shows a message under the masthead that fades away after a few seconds.
     * item is drawn as an icon in front of the text (null for no icon).
     */
    private void showMessage(Item item, String text) {
        HBox message = new HBox(10);
        if (item != null) {
            message.getChildren().add(Theme.icon(item.getIcon(), 22, Theme.WHITE));
        }
        message.getChildren().add(Theme.label(text, Theme.headline(20), Theme.WHITE));
        message.setAlignment(Pos.CENTER_LEFT);
        message.getStyleClass().add("toast");
        message.setMaxWidth(Region.USE_PREF_SIZE);
        messageBox.getChildren().add(message);

        // Slide down a little while appearing, stay, then fade out and disappear.
        message.setOpacity(0);
        message.setTranslateY(-8);
        Timeline life = new Timeline(
                new KeyFrame(Duration.millis(180),
                        new KeyValue(message.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(message.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(2500), new KeyValue(message.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(2900), new KeyValue(message.opacityProperty(), 0)));
        life.setOnFinished(e -> messageBox.getChildren().remove(message));
        life.play();
    }

    /** Shows the result window: the winner as a headline, the score and three buttons. */
    private void showResult(Player winner) {
        String title = (winner == null) ? "It's a draw!" : winner.getName() + " wins!";
        Label titleLabel = Theme.label(title.toUpperCase(), Theme.headline(72), Theme.INK);
        Region rule = new Region();
        rule.getStyleClass().add("thin-rule");
        Label scoreLabel = Theme.label(scoreBoard.toString(), Theme.caption(18), Theme.INK);

        Button again = Theme.button("Play Again", true);
        Button view = Theme.button("View Board", false);
        Button menu = Theme.button("Main Menu", false);
        again.setOnAction(e -> startNewRound());
        view.setOnAction(e -> getChildren().remove(resultScreen));
        menu.setOnAction(e -> app.showMenu());
        HBox buttons = new HBox(12, again, view, menu);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(14, titleLabel, rule, scoreLabel, buttons);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("result-card");
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        VBox.setMargin(buttons, new Insets(8, 0, 0, 0));

        resultScreen = new StackPane(card);
        resultScreen.getStyleClass().add("overlay");
        getChildren().add(resultScreen);
        again.requestFocus();

        // The overlay fades in while the card rises into place.
        resultScreen.setOpacity(0);
        card.setTranslateY(14);
        Timeline enter = new Timeline(new KeyFrame(Duration.millis(320),
                new KeyValue(resultScreen.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(card.translateYProperty(), 0, Interpolator.SPLINE(0.16, 1, 0.3, 1))));
        enter.play();
    }
}
