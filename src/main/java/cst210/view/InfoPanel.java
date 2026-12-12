package cst210.view;

import cst210.logic.GameController;
import cst210.model.Player;
import cst210.model.ScoreBoard;
import cst210.model.Stone;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/**
 * The top of the column beside the board. A black plate names the player
 * to move; under it two fixed cells show the turn number and the stones
 * left to place, then a hint for the player and the score with each
 * player's status. GameView calls update() whenever the game changes.
 */
public class InfoPanel extends VBox {

    private final StoneShape turnStone = new StoneShape(Stone.BLACK, 18);
    private final Label turnLabel = Theme.label("", Theme.headline(36), Theme.WHITE);
    private final Label turnNumber = Theme.label("", Theme.headline(30), Theme.INK);
    private final Label stonesLeft = Theme.label("", Theme.headline(30), Theme.INK);
    private final Label hintLabel = Theme.label("", Theme.caption(17), Theme.INK);
    private final Label scoreLabel = Theme.label("", Theme.headline(56), Theme.INK);
    private final Label drawsLabel = Theme.label("", Theme.text(14), Theme.GREY);
    private final Label blackStatus = Theme.label("", Theme.strong(14), Theme.GREY);
    private final Label whiteStatus = Theme.label("", Theme.strong(14), Theme.GREY);

    /** Builds the panel. */
    public InfoPanel() {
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

        HBox cells = new HBox(cell("Turn", turnNumber, false), cell("Stones to place", stonesLeft, true));
        cells.getStyleClass().add("cells");
        for (Node node : cells.getChildren()) {
            HBox.setHgrow(node, Priority.ALWAYS);
        }

        hintLabel.setMinHeight(46);
        hintLabel.setLineSpacing(2);

        getChildren().addAll(plate, cells, hintLabel, createScore());
    }

    /** Refreshes every label from the game and the score. */
    public void update(GameController game, ScoreBoard score) {
        if (game.isGameOver()) {
            Player winner = game.getWinner();
            if (winner == null) {
                turnLabel.setText("DRAW!");
            } else {
                turnLabel.setText((winner.getName() + " wins!").toUpperCase());
                showTurnStone(winner.getColor());
            }
            stonesLeft.setText("0");
        } else {
            Player current = game.getCurrentPlayer();
            turnLabel.setText((current.getName() + "'s turn").toUpperCase());
            stonesLeft.setText(String.valueOf(game.getStonesLeft()));
            showTurnStone(current.getColor());
        }
        turnNumber.setText(String.valueOf(game.getTurnNumber()));

        scoreLabel.setText(score.getBlackWins() + " : " + score.getWhiteWins());
        drawsLabel.setText("(draws: " + score.getDraws() + ")");
        showStatus(blackStatus, game, game.getBlack());
        showStatus(whiteStatus, game, game.getWhite());
    }

    /** Sets the hint text under the cells. */
    public void setHint(String text) {
        hintLabel.setText(text);
    }

    /** Creates one fixed cell: a small heading over a large number. */
    private VBox cell(String heading, Label value, boolean divider) {
        Label title = Theme.label(heading.toUpperCase(), Theme.strong(12), Theme.GREY);
        VBox cell = new VBox(0, title, value);
        cell.getStyleClass().add(divider ? "cell-divider" : "cell");
        return cell;
    }

    /** Creates the score: Black on the left, the wins in the middle, White on the right. */
    private VBox createScore() {
        Label heading = Theme.label("SCORE", Theme.headline(20), Theme.INK);
        heading.getStyleClass().add("section-rule");
        heading.setMaxWidth(Double.MAX_VALUE);

        VBox black = side(Stone.BLACK, "Black", blackStatus, Pos.CENTER_LEFT);
        VBox white = side(Stone.WHITE, "White", whiteStatus, Pos.CENTER_RIGHT);
        VBox middle = new VBox(-4, scoreLabel, drawsLabel);
        middle.setAlignment(Pos.CENTER);
        Region left = new Region();
        Region right = new Region();
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox.setHgrow(right, Priority.ALWAYS);
        HBox row = new HBox(black, left, middle, right, white);
        row.setAlignment(Pos.CENTER);
        return new VBox(8, heading, row);
    }

    /** Creates one player's side of the score: stone, name and status. */
    private VBox side(Stone color, String name, Label status, Pos alignment) {
        HBox title = new HBox(8, new StoneShape(color, 9), Theme.label(name, Theme.strong(17), Theme.INK));
        title.setAlignment(alignment);
        status.setWrapText(false);
        VBox side = new VBox(2, title, status);
        side.setAlignment(alignment);
        side.setMinWidth(104);
        return side;
    }

    /** Shows a player's item count and, in blue, FROZEN when they will skip a turn. */
    private void showStatus(Label status, GameController game, Player player) {
        String text = game.isItemsEnabled() ? player.getItems().size() + " item(s)" : "";
        if (player.isFrozen()) {
            text = text.isEmpty() ? "FROZEN" : text + "   FROZEN";
            status.setTextFill(Color.web(Theme.COLD));
        } else {
            status.setTextFill(Color.web(Theme.GREY));
        }
        status.setText(text);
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
