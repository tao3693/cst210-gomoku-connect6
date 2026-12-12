package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.logic.GameController;
import cst210.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The "How to Play" page, set like a newspaper article in two columns:
 * the goal, the Gomoku rules and the controls on the left, the items and
 * the item rules on the right. The Back button returns to the screen the
 * page was opened from (the menu or a running game), so a game in progress
 * is not lost.
 */
public class RulesView extends BorderPane {

    private static final double COLUMN_WIDTH = 500;

    /** Builds the page. previous is the screen to return to. */
    public RulesView(Main app, Scene previous) {
        Theme.apply(this);
        setPadding(new Insets(14, 36, 0, 36));
        setTop(createMasthead(app, previous));

        VBox left = new VBox(26,
                section("Goal",
                        "Black and White take turns placing stones on the points where the lines cross. "
                        + "The first player to make an unbroken line of stones across, down or diagonally wins. "
                        + "A longer line also wins. If the board is full and nobody has a line, the game is a draw."),
                section("Gomoku (Five in a Row)",
                        "- 15 x 15 board\n"
                        + "- Black moves first\n"
                        + "- Each turn you place 1 stone\n"
                        + "- 5 or more in a row wins"),
                section("Controls",
                        "- Left-click an empty point to place a stone. A faded stone shows where it will go.\n"
                        + "- The red dot marks the newest stone.\n"
                        + "- Restart starts a new round. The score is kept until you go back to the menu.\n"
                        + "- When aiming an item: left-click the target. Right-click or press Esc to cancel."));
        VBox right = new VBox(26, itemSection(),
                section("Item rules",
                        "- Turn on Item Mode in the main menu (it is off by default).\n"
                        + "- After every " + GameController.ITEM_INTERVAL + " turns you play, you receive a random item.\n"
                        + "- Your bag holds at most " + Player.MAX_ITEMS + " items. When it is full you receive nothing.\n"
                        + "- Use at most 1 item per turn, and only before placing your first stone.\n"
                        + "- Using an item does not count as one of your stones.\n"
                        + "- Each item can be used once.\n"
                        + "- If a Swap completes a line, that player wins at once. If both players get a line, "
                        + "the player who used Swap wins.\n"
                        + "- Undo is greyed out if your opponent placed no stones last turn.\n"
                        + "- Freeze cannot be used on a player who is already frozen."));
        left.setPrefWidth(COLUMN_WIDTH);
        right.setPrefWidth(COLUMN_WIDTH);
        HBox columns = new HBox(48, left, right);
        columns.setPadding(new Insets(4, 0, 32, 0));

        ScrollPane scroll = new ScrollPane(columns);
        scroll.setFitToWidth(true);
        setCenter(scroll);
    }

    /** Creates the masthead: the page title, the Back button, and a thick and a thin rule. */
    private VBox createMasthead(Main app, Scene previous) {
        Button back = Theme.button("Back", true);
        back.setOnAction(e -> app.showScene(previous));
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = new HBox(Theme.label("How to Play", Theme.headline(52), Theme.INK), gap, back);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("masthead");
        Region thinRule = new Region();
        thinRule.getStyleClass().add("thin-rule");
        VBox masthead = new VBox(3, row, thinRule);
        masthead.setPadding(new Insets(0, 0, 18, 0));
        return masthead;
    }

    /** Creates one section: a heading with a rule under it, then the text. */
    private VBox section(String heading, String text) {
        Label body = Theme.label(text, Theme.caption(17), Theme.INK);
        body.setLineSpacing(4);
        return new VBox(10, heading(heading), body);
    }

    /** Creates a section heading with a rule under it. */
    private Label heading(String text) {
        Label heading = Theme.label(text, Theme.headline(24), Theme.INK);
        heading.getStyleClass().add("section-rule");
        heading.setMaxWidth(Double.MAX_VALUE);
        return heading;
    }

    /** Creates the section that lists every item. The list comes from ItemFactory, so new items appear here too. */
    private VBox itemSection() {
        VBox section = new VBox(12, heading("Items (Item Mode)"));
        for (Item item : ItemFactory.allItems()) {
            String text = item.getDescription();
            if (item.needsTarget()) {
                text += "  (" + item.getTargetHint(0) + ")";
            }
            Label name = Theme.label(item.getName(), Theme.strong(17), Theme.INK);
            Label description = Theme.label(text, Theme.caption(16), Theme.INK);
            VBox words = new VBox(1, name, description);
            HBox.setHgrow(words, Priority.ALWAYS);
            Node icon = Theme.icon(item.getIcon(), 30, item.getColor());
            HBox row = new HBox(14, icon, words);
            row.setAlignment(Pos.TOP_LEFT);
            section.getChildren().add(row);
        }
        return section;
    }
}
