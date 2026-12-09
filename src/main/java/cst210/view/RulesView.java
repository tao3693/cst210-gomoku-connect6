package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * The "How to Play" page. It explains both game modes, the controls and
 * the items. The Back button returns to the screen the page was opened
 * from (the menu or a running game), so a game in progress is not lost.
 */
public class RulesView extends BorderPane {

    /** Builds the page. previous is the screen to return to. */
    public RulesView(Main app, Scene previous) {
        setStyle(Theme.SCREEN);
        setPadding(new Insets(24, 40, 24, 40));
        Button back = Theme.button("Back", true);
        back.setOnAction(e -> app.showScene(previous));
        BorderPane top = new BorderPane();
        top.setLeft(Theme.label("How to Play", 26, Theme.GOLD, true));
        top.setRight(back);
        top.setPadding(new Insets(0, 0, 12, 0));
        setTop(top);

        VBox content = new VBox(16,
                section("Goal",
                        "Black and White take turns placing stones on the points where the lines cross. "
                        + "The first player to make an unbroken line of stones across, down or diagonally wins. "
                        + "A longer line also wins. If the board is full and nobody has a line, the game is a draw."),
                section("Gomoku (Five in a Row)",
                        "- 15 x 15 board\n"
                        + "- Black moves first\n"
                        + "- Each turn you place 1 stone\n"
                        + "- 5 or more in a row wins"),
                section("Connect6 (Six in a Row)",
                        "- 19 x 19 board\n"
                        + "- Black's first turn: 1 stone only\n"
                        + "- After that, each turn you place 2 stones\n"
                        + "- 6 or more in a row wins"),
                section("Controls",
                        "- Left-click an empty point to place a stone. A faded stone shows where it will go.\n"
                        + "- The red dot marks the newest stone.\n"
                        + "- Restart starts a new round. The score is kept until you go back to the menu.\n"
                        + "- When aiming an item: left-click the target. Right-click or press Esc to cancel."),
                itemSection(),
                section("Item rules",
                        "- Turn on Item Mode in the main menu (it is off by default).\n"
                        + "- After every 2 turns you play, you receive a random item.\n"
                        + "- Your bag holds at most " + Player.MAX_ITEMS + " items. When it is full you receive nothing.\n"
                        + "- Use at most 1 item per turn, and only before placing your first stone.\n"
                        + "- Using an item does not count as one of your stones.\n"
                        + "- Each item can be used once.\n"
                        + "- If a Swap completes a line, that player wins at once. If both players get a line, "
                        + "the player who used Swap wins.\n"
                        + "- Undo is greyed out if your opponent placed no stones last turn.\n"
                        + "- Freeze cannot be used on a player who is already frozen."));
        content.setMaxWidth(820);
        HBox centred = new HBox(content);                  // keeps the cards in the middle of the page
        centred.setAlignment(Pos.TOP_CENTER);
        centred.setPadding(new Insets(0, 0, 16, 0));

        ScrollPane scroll = new ScrollPane(centred);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #1f2933; -fx-background-color: #1f2933;");
        setCenter(scroll);
    }

    /** Creates one card with a heading and some text. */
    private VBox section(String heading, String text) {
        VBox card = new VBox(8, Theme.label(heading, 16, Theme.GOLD, true), Theme.label(text, 14, Theme.TEXT, false));
        card.setStyle(Theme.CARD);
        card.setPadding(new Insets(16, 20, 16, 20));
        return card;
    }

    /** Creates the card that lists every item. The list comes from ItemFactory, so new items appear here too. */
    private VBox itemSection() {
        VBox card = new VBox(10, Theme.label("Items (Item Mode)", 16, Theme.GOLD, true));
        for (Item item : ItemFactory.allItems()) {
            Label icon = Theme.label(item.getIcon(), 24, item.getColor(), true);
            icon.setMinWidth(36);
            Label name = Theme.label(item.getName(), 15, Theme.TEXT, true);
            name.setMinWidth(70);
            String text = item.getDescription();
            if (item.needsTarget()) {
                text += "  (" + item.getTargetHint(0) + ")";
            }
            HBox row = new HBox(12, icon, name, Theme.label(text, 14, Theme.TEXT, false));
            row.setAlignment(Pos.CENTER_LEFT);
            card.getChildren().add(row);
        }
        card.setStyle(Theme.CARD);
        card.setPadding(new Insets(16, 20, 16, 20));
        return card;
    }
}
