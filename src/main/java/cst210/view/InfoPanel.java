package cst210.view;

import cst210.logic.GameController;
import cst210.model.Player;
import cst210.model.ScoreBoard;
import cst210.model.Stone;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The panel on the right of the game screen. It shows the mode, whose turn
 * it is, the turn number, how many stones are left to place, a hint for the
 * player, each player's status and the score. GameView calls update()
 * whenever the game changes.
 */
public class InfoPanel extends VBox {

    private final Label modeLabel = Theme.label("", 18, Theme.GOLD, true);
    private final Label ruleLabel = Theme.label("", 13, Theme.GREY, false);
    private final StoneShape turnStone = new StoneShape(Stone.BLACK, 24);
    private final Label turnLabel = Theme.label("", 20, Theme.TEXT, true);
    private final Label turnNumberLabel = Theme.label("", 13, Theme.GREY, false);
    private final Label stonesLeftLabel = Theme.label("", 13, Theme.GREY, false);
    private final Label hintLabel = Theme.label("", 13, Theme.HINT, false);
    private final Label blackLabel = Theme.label("", 14, Theme.TEXT, false);
    private final Label whiteLabel = Theme.label("", 14, Theme.TEXT, false);
    private final Label scoreLabel = Theme.label("", 15, Theme.TEXT, true);

    /** Builds the panel. */
    public InfoPanel() {
        setStyle(Theme.CARD);
        setSpacing(10);
        setPadding(new Insets(18));
        setPrefWidth(320);

        VBox turnText = new VBox(2, turnLabel, turnNumberLabel, stonesLeftLabel);
        HBox turnBox = new HBox(14, turnStone, turnText);
        turnBox.setAlignment(Pos.CENTER_LEFT);
        turnBox.setPadding(new Insets(12));
        turnBox.setStyle("-fx-background-color: #1f2933; -fx-background-radius: 10;");
        hintLabel.setMinHeight(40);

        blackLabel.setGraphic(new StoneShape(Stone.BLACK, 8));
        whiteLabel.setGraphic(new StoneShape(Stone.WHITE, 8));
        Label scoreTitle = Theme.label("SCORE", 13, Theme.GREY, true);
        VBox scoreBox = new VBox(4, scoreTitle, scoreLabel);
        scoreBox.setPadding(new Insets(30, 0, 0, 0));

        getChildren().addAll(modeLabel, ruleLabel, turnBox, hintLabel, blackLabel, whiteLabel, scoreBox);
    }

    /** Refreshes every label from the game and the score. */
    public void update(GameController game, ScoreBoard score) {
        String itemText = game.isItemsEnabled() ? "  +  ITEMS" : "";
        modeLabel.setText(game.getMode().getName().toUpperCase() + itemText);
        ruleLabel.setText(game.getMode().getDescription());

        if (game.isGameOver()) {
            Player winner = game.getWinner();
            if (winner == null) {
                turnLabel.setText("Draw!");
            } else {
                turnLabel.setText(winner.getName() + " wins!");
                showTurnStone(winner.getColor());
            }
            turnNumberLabel.setText("Game over after " + game.getTurnNumber() + " turns");
            stonesLeftLabel.setText("");
        } else {
            Player current = game.getCurrentPlayer();
            turnLabel.setText(current.getName() + "'s turn");
            turnNumberLabel.setText("Turn " + game.getTurnNumber());
            stonesLeftLabel.setText("Stones to place: " + game.getStonesLeft());
            showTurnStone(current.getColor());
        }

        blackLabel.setText(statusText(game, game.getBlack()));
        whiteLabel.setText(statusText(game, game.getWhite()));
        scoreLabel.setText(score.toString());
    }

    /** Sets the hint text under the turn box. */
    public void setHint(String text) {
        hintLabel.setText(text);
    }

    /** Builds a player's status line, for example "White   2 items   FROZEN". */
    private String statusText(GameController game, Player player) {
        String text = player.getName();
        if (game.isItemsEnabled()) {
            text += "   " + player.getItems().size() + " item(s)";
        }
        if (player.isFrozen()) {
            text += "   FROZEN";
        }
        return text;
    }

    /** Shows the big stone in the given colour. It fades in when the colour changes. */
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
