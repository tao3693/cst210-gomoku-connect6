package cst210.view;

import cst210.item.Item;
import cst210.logic.GameController;
import cst210.model.Player;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Shows the current player's item bag (three tiles) in Item Mode.
 * Clicking an item tells GameView to use it. Items that cannot be used
 * right now are drawn faded, and a line of text explains why. The
 * opponent's items are listed underneath.
 */
public class ItemBar extends VBox {

    private static final double TILE_SIZE = 112;

    private final GameView gameView;
    private final Label titleLabel = Theme.label("", Theme.headline(20), Theme.INK);
    private final HBox tiles = new HBox(12);
    private final Label infoLabel = Theme.label("", Theme.text(15), Theme.GREY);
    private final FlowPane opponentRow = new FlowPane(6, 2);
    private final Button cancelButton = Theme.button("Cancel item (Esc / right-click)", false);

    /** Builds the bar. Clicks are passed to gameView. */
    public ItemBar(GameView gameView) {
        this.gameView = gameView;
        setSpacing(10);
        titleLabel.getStyleClass().add("section-rule");
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        opponentRow.setAlignment(Pos.CENTER_LEFT);

        cancelButton.getStyleClass().add("alert");
        cancelButton.setOnAction(e -> gameView.cancelItem());
        getChildren().addAll(titleLabel, tiles, infoLabel, opponentRow, cancelButton);
    }

    /**
     * Rebuilds the three tiles from the game.
     * pending is the item the player is aiming with, or null.
     */
    public void update(GameController game, Item pending) {
        Player player = game.getCurrentPlayer();
        titleLabel.setText("ITEMS – " + player.getName().toUpperCase());

        tiles.getChildren().clear();
        List<Item> bag = player.getItems();
        for (int i = 0; i < Player.MAX_ITEMS; i++) {
            if (i < bag.size()) {
                tiles.getChildren().add(createItemButton(game, bag.get(i), bag.get(i) == pending));
            } else {
                tiles.getChildren().add(createEmptySlot());
            }
        }

        infoLabel.setText(infoText(game, player));
        infoLabel.setManaged(!infoLabel.getText().isEmpty());   // no blank line when there is nothing to say
        showOpponent(game.getOpponent());
        // While an item is being aimed, the cancel button takes the place of the opponent's items.
        boolean aiming = pending != null;
        cancelButton.setVisible(aiming);
        cancelButton.setManaged(aiming);
        opponentRow.setVisible(!aiming);
        opponentRow.setManaged(!aiming);
    }

    /** Creates the tile for one item: its drawn icon over its name. A selected item is filled red. */
    private Button createItemButton(GameController game, Item item, boolean selected) {
        // The selected item stays clickable, so it can be clicked again to cancel.
        boolean usable = selected || game.canUseItem(item);
        String color = selected ? Theme.WHITE : (usable ? item.getColor() : Theme.FADED);
        Label name = Theme.label(item.getName(), Theme.strong(16), selected ? Theme.WHITE
                : (usable ? Theme.INK : Theme.FADED));
        VBox face = new VBox(6, Theme.icon(item.getIcon(), 42, color), name);
        face.setAlignment(Pos.CENTER);

        Button button = new Button();
        button.setGraphic(face);
        button.setPrefSize(TILE_SIZE, TILE_SIZE);
        button.getStyleClass().add("item-tile");
        if (selected) {
            button.getStyleClass().add("selected");
        }
        button.setDisable(!usable);
        button.setOnAction(e -> gameView.itemClicked(item));
        return button;
    }

    /** Creates a dashed empty slot. */
    private Pane createEmptySlot() {
        Pane empty = new Pane();
        empty.setPrefSize(TILE_SIZE, TILE_SIZE);
        empty.setMinSize(TILE_SIZE, TILE_SIZE);
        empty.getStyleClass().add("item-slot-empty");
        return empty;
    }

    /** Explains when the next item arrives, or why the items are faded. */
    private String infoText(GameController game, Player player) {
        if (game.isGameOver()) {
            return "";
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
        int turnsLeft = GameController.ITEM_INTERVAL - player.getTurnsCompleted() % GameController.ITEM_INTERVAL;
        return "Next item after " + turnsLeft + " more turn(s).";
    }

    /** Lists the opponent's items, each with its small icon, so the player can plan ahead. */
    private void showOpponent(Player opponent) {
        opponentRow.getChildren().clear();
        List<Item> bag = opponent.getItems();
        if (bag.isEmpty()) {
            opponentRow.getChildren().add(Theme.label(opponent.getName() + " has no items.", Theme.text(15),
                    Theme.GREY));
            return;
        }
        opponentRow.getChildren().add(Theme.label(opponent.getName() + " has:", Theme.text(15), Theme.GREY));
        for (Item item : bag) {
            HBox entry = new HBox(4, Theme.icon(item.getIcon(), 16, item.getColor()),
                    Theme.label(item.getName(), Theme.strong(15), Theme.INK));
            entry.setAlignment(Pos.CENTER_LEFT);
            opponentRow.getChildren().add(entry);
        }
    }
}
