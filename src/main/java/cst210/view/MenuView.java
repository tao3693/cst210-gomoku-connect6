package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.mode.GameMode;
import cst210.mode.GomokuMode;
import cst210.model.Stone;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The main menu. It shows the Gomoku rules, lets the players switch Item
 * Mode on or off with a check box, and starts the game.
 * A row of stones bounces at the top of the screen as a small animation.
 */
public class MenuView extends VBox {

    private final GameMode gomoku = new GomokuMode();
    private final CheckBox itemBox = new CheckBox("Item Mode");
    private final StoneShape[] waveStones = new StoneShape[6];
    private double waveAngle;                              // moves the bouncing stones

    /** Builds the menu. app is used to start the game or open the rules. */
    public MenuView(Main app) {
        setStyle(Theme.SCREEN);
        setAlignment(Pos.CENTER);
        setSpacing(22);
        setPadding(new Insets(30));

        Label title = Theme.label("GOMOKU", 46, Theme.GOLD, true);
        Label subtitle = Theme.label("Line up your stones before your opponent does - now with power-ups",
                15, Theme.GREY, false);

        Button start = Theme.button("Start Game", true);
        Button rules = Theme.button("How to Play", false);
        Button exit = Theme.button("Exit", false);
        start.setOnAction(e -> app.startGame(gomoku, itemBox.isSelected()));
        rules.setOnAction(e -> app.showRules());
        exit.setOnAction(e -> System.exit(0));
        HBox buttons = new HBox(14, start, rules, exit);
        buttons.setAlignment(Pos.CENTER);

        Label credit = Theme.label("CST210 Object-Oriented Programming  -  Group 13", 13, Theme.GREY, false);
        getChildren().addAll(createWave(), title, subtitle, createModeCard(gomoku), createItemChoice(), buttons, credit);
    }

    /** Creates a card with the mode's name and rule summary. */
    private VBox createModeCard(GameMode mode) {
        Label name = Theme.label(mode.getName(), 22, Theme.TEXT, true);
        Label description = Theme.label(mode.getDescription(), 13, Theme.GREY, false);

        // A row of stones shows how many in a row are needed to win.
        HBox row = new HBox(3);
        row.setAlignment(Pos.CENTER);
        for (int i = 0; i < mode.getWinLength(); i++) {
            row.getChildren().add(new StoneShape(Stone.BLACK, 9));
        }

        VBox card = new VBox(10, name, row, description);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(18));
        card.setPrefWidth(260);
        card.setStyle(Theme.CARD);
        return card;
    }

    /** Creates the Item Mode check box with a list of the four items. */
    private VBox createItemChoice() {
        itemBox.setStyle("-fx-text-fill: " + Theme.TEXT + "; -fx-font-size: 16px; -fx-font-weight: bold;");
        String itemList = "";
        for (Item item : ItemFactory.allItems()) {
            itemList += item.getIcon() + " " + item.getName() + "     ";
        }
        Label explain = Theme.label("Every 2 turns you receive a random power-up:", 13, Theme.GREY, false);
        Label items = Theme.label(itemList, 13, Theme.GREY, false);

        VBox box = new VBox(6, itemBox, explain, items);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /**
     * Creates six stones that bounce up and down one after another.
     * A Timeline calls moveWave() every 30 ms, like the bouncing ball example.
     */
    private HBox createWave() {
        HBox wave = new HBox(8);
        wave.setAlignment(Pos.CENTER);
        wave.setMinHeight(50);
        for (int i = 0; i < waveStones.length; i++) {
            Stone color = (i % 2 == 0) ? Stone.BLACK : Stone.WHITE;
            waveStones[i] = new StoneShape(color, 14);
            wave.getChildren().add(waveStones[i]);
        }
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis(30), e -> moveWave()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
        return wave;
    }

    /** Moves every wave stone a little; each stone is a bit behind the one before. */
    private void moveWave() {
        waveAngle += 0.1;
        for (int i = 0; i < waveStones.length; i++) {
            double height = Math.abs(Math.sin(waveAngle - i * 0.5)) * 14;
            waveStones[i].setTranslateY(-height);
        }
    }

}
