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
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The game screen: the board in the middle, the info panel and item bar on
 * the right, and buttons at the top.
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
    private final VBox messageBox = new VBox(8);              // short messages at the top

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
        setStyle(Theme.SCREEN);

        layout.setTop(createTopBar());
        layout.setPadding(new Insets(16, 24, 20, 24));
        messageBox.setAlignment(Pos.TOP_CENTER);
        messageBox.setPadding(new Insets(70, 0, 0, 0));
        messageBox.setMouseTransparent(true);                 // messages must not block clicks
        getChildren().addAll(layout, messageBox);

        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                cancelItem();
            }
        });
        startNewRound();
    }

    /** Creates the top bar: the title on the left and three buttons on the right. */
    private BorderPane createTopBar() {
        String title = mode.getName() + (itemsEnabled ? "  -  Item Mode" : "");
        Button rules = Theme.button("How to Play", false);
        Button restart = Theme.button("Restart", false);
        Button menu = Theme.button("Main Menu", false);
        rules.setOnAction(e -> app.showRules());
        restart.setOnAction(e -> startNewRound());
        menu.setOnAction(e -> app.showMenu());

        BorderPane bar = new BorderPane();
        bar.setLeft(Theme.label(title, 24, Theme.GOLD, true));
        bar.setRight(new HBox(10, rules, restart, menu));
        bar.setPadding(new Insets(0, 0, 14, 0));
        return bar;
    }

    /** Starts a new round with the same settings. The score is kept. */
    private void startNewRound() {
        controller = new GameController(mode, itemsEnabled, this);
        pendingItem = null;
        pendingTargets.clear();

        boardView = new BoardView(mode.getBoardSize(), this);
        layout.setCenter(boardView);

        VBox side = new VBox(14, infoPanel);
        if (itemsEnabled) {
            side.getChildren().add(itemBar);
        }
        side.setPadding(new Insets(0, 0, 0, 20));
        layout.setRight(side);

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
        showMessage(item.getIcon() + "  " + user.getName() + " used " + item.getName() + "!");
        lastTargets = new Position[0];
    }

    /** Tells the players who received which item. */
    @Override
    public void onItemReceived(Player player, Item item) {
        showMessage(player.getName() + " received " + item.getIcon() + " " + item.getName());
    }

    /** Tells the players that a frozen player lost their turn. */
    @Override
    public void onTurnSkipped(Player player) {
        boardView.getEffects().flash("#9fd8ff");
        showMessage(player.getName() + " is frozen and skips a turn");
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

    /** Shows a message at the top of the screen that fades away after a few seconds. */
    private void showMessage(String text) {
        Label message = Theme.label(text, 15, Theme.TEXT, true);
        message.setStyle(message.getStyle() + Theme.TOAST);
        messageBox.getChildren().add(message);

        FadeTransition fadeOut = new FadeTransition(Duration.millis(400), message);
        fadeOut.setToValue(0);
        Timeline life = new Timeline(
                new KeyFrame(Duration.millis(2500), e -> fadeOut.play()),
                new KeyFrame(Duration.millis(2900), e -> messageBox.getChildren().remove(message)));
        life.play();
    }

    /** Shows the result window with the winner, the score and three buttons. */
    private void showResult(Player winner) {
        String title = (winner == null) ? "It's a draw!" : winner.getName() + " wins!";
        Label titleLabel = Theme.label(title, 34, Theme.GOLD, true);
        Label scoreLabel = Theme.label(scoreBoard.toString(), 14, Theme.GREY, false);

        Button again = Theme.button("Play Again", true);
        Button view = Theme.button("View Board", false);
        Button menu = Theme.button("Main Menu", false);
        again.setOnAction(e -> startNewRound());
        view.setOnAction(e -> getChildren().remove(resultScreen));
        menu.setOnAction(e -> app.showMenu());
        HBox buttons = new HBox(12, again, view, menu);
        buttons.setAlignment(Pos.CENTER);

        VBox card = new VBox(16, titleLabel, scoreLabel, buttons);
        card.setAlignment(Pos.CENTER);
        card.setStyle(Theme.RESULT_CARD);
        card.setMaxSize(480, 220);

        resultScreen = new StackPane(card);
        resultScreen.setStyle(Theme.OVERLAY);
        getChildren().add(resultScreen);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), resultScreen);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
}
