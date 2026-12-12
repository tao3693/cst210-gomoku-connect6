package cst210.view;

import cst210.item.Item;
import cst210.logic.GameController;
import cst210.model.Player;
import cst210.model.ScoreBoard;
import cst210.model.Stone;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The parts of the column beside the board that report the game.
 *
 * The top part (this VBox) has a black plate naming the player to move,
 * the turn number, and a note area: while an item is being aimed it shows
 * what to click, otherwise it shows short messages (item used, item
 * received, turn skipped), and when the round is over it shows the Play
 * Again button. The score is a separate node (getScoreBox()) that
 * GameView places at the bottom of the column. GameView calls update()
 * whenever the game changes.
 */
public class InfoPanel extends VBox {

    private static final double ROW_HEIGHT = 60;             // the turn row holds two message lines or Play Again

    private final StoneShape turnStone = new StoneShape(Stone.BLACK, 18);
    private final Label turnLabel = Theme.label("", Theme.headline(36), Theme.WHITE);
    private final Label turnNumber = Theme.label("", Theme.headline(30), Theme.INK);
    private final VBox notes = new VBox(4);                   // hint, messages or Play Again
    private final Button playAgain = Theme.button("Play Again", true);
    private final Label scoreLabel = Theme.label("", Theme.headline(72), Theme.INK);
    private final Label drawsLabel = Theme.label("", Theme.text(14), Theme.GREY);
    private final Label blackStatus = Theme.label("", Theme.strong(14), Theme.COLD);
    private final Label whiteStatus = Theme.label("", Theme.strong(14), Theme.COLD);
    private final VBox scoreBox;

    /** Builds the panel. onPlayAgain runs when Play Again is pressed. */
    public InfoPanel(Runnable onPlayAgain) {
        setSpacing(14);
        setFillWidth(true);

        // The stone sits on a small paper square, so a black stone shows on the black plate.
        StackPane chip = new StackPane(turnStone);
        chip.setMinSize(46, 46);
        chip.setMaxSize(46, 46);
        chip.setStyle("-fx-background-color: " + Theme.PAPER + ";");
        HBox plate = new HBox(16, chip, turnLabel);
        plate.setAlignment(Pos.CENTER_LEFT);
        plate.getStyleClass().add("plate");
        turnLabel.setWrapText(false);

        // One ruled row: the turn number on the left, the note area on the right.
        Label turnTitle = Theme.label("TURN", Theme.strong(14), Theme.GREY);
        HBox turnCell = new HBox(10, turnTitle, turnNumber);
        turnCell.setAlignment(Pos.BASELINE_LEFT);
        turnCell.setMinWidth(104);
        turnCell.setPrefWidth(104);
        notes.setAlignment(Pos.CENTER_LEFT);
        notes.getStyleClass().add("note-cell");
        HBox.setHgrow(notes, Priority.ALWAYS);
        HBox turnRow = new HBox(turnCell, notes);
        turnRow.setAlignment(Pos.CENTER_LEFT);
        turnRow.getStyleClass().add("cells");
        turnRow.setMinHeight(ROW_HEIGHT);
        turnRow.setPrefHeight(ROW_HEIGHT);
        turnRow.setMaxHeight(ROW_HEIGHT);
        playAgain.setStyle("-fx-padding: 10 26 10 26;");    // larger than the style sheet's buttons
        playAgain.setFont(Theme.strong(18));
        playAgain.setOnAction(e -> onPlayAgain.run());

        scoreBox = createScore();
        getChildren().addAll(plate, turnRow);
    }

    /** Returns the score node, which GameView puts at the bottom of the column. */
    public VBox getScoreBox() {
        return scoreBox;
    }

    /** Refreshes the plate, the turn number and the score from the game. */
    public void update(GameController game, ScoreBoard score) {
        if (game.isGameOver()) {
            Player winner = game.getWinner();
            if (winner == null) {
                turnLabel.setText("DRAW!");
            } else {
                turnLabel.setText((winner.getName() + " wins!").toUpperCase());
                showTurnStone(winner.getColor());
            }
        } else {
            Player current = game.getCurrentPlayer();
            turnLabel.setText((current.getName() + "'s turn").toUpperCase());
            showTurnStone(current.getColor());
        }
        turnNumber.setText(String.valueOf(game.getTurnNumber()));

        scoreLabel.setText(score.getBlackWins() + " : " + score.getWhiteWins());
        drawsLabel.setText("(draws: " + score.getDraws() + ")");
        blackStatus.setText(game.getBlack().isFrozen() ? "FROZEN" : "");
        whiteStatus.setText(game.getWhite().isFrozen() ? "FROZEN" : "");
    }

    /** Shows what to click while an item is being aimed. An empty text clears the note area. */
    public void setHint(String text) {
        notes.getChildren().clear();
        if (!text.isEmpty()) {
            notes.getChildren().add(Theme.label(text, Theme.caption(17), Theme.INK));
        }
    }

    /**
     * Shows a short message that fades away after a few seconds. item is drawn
     * as an icon in front of the text (null for no icon). At most two
     * messages are shown; the oldest goes first.
     */
    public void showMessage(Item item, String text) {
        notes.getChildren().removeIf(node -> !(node instanceof HBox));   // a message replaces a hint
        if (notes.getChildren().size() >= 2) {
            notes.getChildren().remove(0);
        }
        HBox message = new HBox(8);
        if (item != null) {
            message.getChildren().add(Theme.icon(item.getIcon(), 18, item.getColor()));
        }
        message.getChildren().add(Theme.label(text, Theme.strong(16), Theme.INK));
        message.setAlignment(Pos.CENTER_LEFT);
        notes.getChildren().add(message);

        message.setOpacity(0);
        Timeline life = new Timeline(
                new KeyFrame(Duration.millis(180), new KeyValue(message.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(2800), new KeyValue(message.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(3200), new KeyValue(message.opacityProperty(), 0)));
        life.setOnFinished(e -> notes.getChildren().remove(message));
        life.play();
    }

    /** Shows the Play Again button in the note area beside the turn number, used when the round is over. */
    public void showPlayAgain() {
        notes.getChildren().setAll(playAgain);
        playAgain.requestFocus();
    }

    /** Creates the score: Black on the left, the wins in the middle, White on the right. */
    private VBox createScore() {
        Label heading = Theme.label("SCORE", Theme.headline(20), Theme.INK);
        heading.getStyleClass().add("section-rule");
        heading.setMaxWidth(Double.MAX_VALUE);

        VBox black = side(Stone.BLACK, "Black", blackStatus, Pos.CENTER_LEFT);
        VBox white = side(Stone.WHITE, "White", whiteStatus, Pos.CENTER_RIGHT);
        VBox middle = new VBox(-6, scoreLabel, drawsLabel);
        middle.setAlignment(Pos.CENTER);
        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox row = new HBox(black, left, middle, right, white);
        row.setAlignment(Pos.CENTER);
        return new VBox(4, heading, row);
    }

    /** Creates one player's side of the score: stone, name and the FROZEN mark. */
    private VBox side(Stone color, String name, Label status, Pos alignment) {
        HBox title = new HBox(8, new StoneShape(color, 9), Theme.label(name, Theme.strong(18), Theme.INK));
        title.setAlignment(alignment);
        status.setWrapText(false);
        VBox side = new VBox(2, title, status);
        side.setAlignment(alignment);
        side.setMinWidth(96);
        return side;
    }

    /** Shows the plate's stone in the given colour. It fades in when the colour changes. */
    private void showTurnStone(Stone color) {
        if (turnStone.getColor() == color) {
            return;
        }
        turnStone.setColor(color);
        FadeTransition fade = new FadeTransition(Duration.millis(300), turnStone);
        fade.setFromValue(0.2);
        fade.setToValue(1);
        fade.play();
    }
}
