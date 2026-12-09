package cst210.view;

import cst210.item.Item;
import cst210.logic.GameController;
import cst210.model.Player;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Shows the current player's item bag (three slots) in Item Mode.
 * Clicking an item tells GameView to use it. Items that cannot be used
 * right now are greyed out, and a line of text explains why.
 */
public class ItemBar extends VBox {

    private static final double SLOT_SIZE = 84;

    private final GameView gameView;
    private final Label titleLabel = Theme.label("", 13, Theme.GREY, true);
    private final HBox slots = new HBox(10);
    private final Label infoLabel = Theme.label("", 13, Theme.GREY, false);
    private final Label opponentLabel = Theme.label("", 13, Theme.GREY, false);
    private final Button cancelButton = Theme.button("Cancel item (Esc / right-click)", false);

    /** Builds the bar. Clicks are passed to gameView. */
    public ItemBar(GameView gameView) {
        this.gameView = gameView;
        setStyle(Theme.CARD);
        setSpacing(10);
        setPadding(new Insets(16, 18, 16, 18));
        setPrefWidth(320);

        cancelButton.setOnAction(e -> gameView.cancelItem());
        cancelButton.setVisible(false);
        getChildren().addAll(titleLabel, slots, infoLabel, opponentLabel, cancelButton);
    }

    /**
     * Rebuilds the three slots from the game.
     * pending is the item the player is aiming with, or null.
     */
    public void update(GameController game, Item pending) {
        Player player = game.getCurrentPlayer();
        titleLabel.setText("ITEMS  -  " + player.getName().toUpperCase());

        slots.getChildren().clear();
        List<Item> bag = player.getItems();
        for (int i = 0; i < Player.MAX_ITEMS; i++) {
            if (i < bag.size()) {
                slots.getChildren().add(createItemButton(game, bag.get(i), bag.get(i) == pending));
            } else {
                slots.getChildren().add(createEmptySlot());
            }
        }

        infoLabel.setText(infoText(game, player));
        opponentLabel.setText(opponentText(game.getOpponent()));
        cancelButton.setVisible(pending != null);
    }

    /** Creates the coloured button for one item. A selected item is filled with its colour. */
    private Button createItemButton(GameController game, Item item, boolean selected) {
        Button button = new Button(item.getIcon() + "\n" + item.getName());
        button.setPrefSize(SLOT_SIZE, SLOT_SIZE);
        String background = selected ? item.getColor() : "#1f2933";
        button.setStyle("-fx-background-color: " + background + "; -fx-border-color: " + item.getColor()
                + "; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10;"
                + " -fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-alignment: center;");
        // The selected item stays clickable, so it can be clicked again to cancel.
        button.setDisable(!selected && !game.canUseItem(item));
        button.setOnAction(e -> gameView.itemClicked(item));
        return button;
    }

    /** Creates a dashed empty slot. */
    private Label createEmptySlot() {
        Label empty = new Label();
        empty.setPrefSize(SLOT_SIZE, SLOT_SIZE);
        empty.setStyle("-fx-border-color: #52606d; -fx-border-style: dashed; -fx-border-width: 2;"
                + " -fx-border-radius: 10;");
        return empty;
    }

    /** Explains when the next item arrives, or why the items are greyed out. */
    private String infoText(GameController game, Player player) {
        if (game.isGameOver()) {
            return "Game over.";
        }
        if (game.getStonesPlaced() > 0) {
            return "Items can only be used before placing a stone.";
        }
        if (game.isItemUsedThisTurn()) {
            return "You already used an item this turn.";
        }
        if (player.isBagFull()) {
            return "Bag full (max " + Player.MAX_ITEMS + " items).";
        }
        int turnsLeft = 2 - player.getTurnsCompleted() % 2;
        return "Next item after " + turnsLeft + " more turn(s).";
    }

    /** Lists the opponent's items so the player can plan ahead. */
    private String opponentText(Player opponent) {
        List<Item> bag = opponent.getItems();
        if (bag.isEmpty()) {
            return opponent.getName() + " has no items.";
        }
        String text = opponent.getName() + " has:";
        for (Item item : bag) {
            text += "  " + item.getIcon() + " " + item.getName();
        }
        return text;
    }
}
