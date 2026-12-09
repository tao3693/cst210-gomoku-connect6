package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.mode.Connect6Mode;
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
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The main menu. The players choose Gomoku or Connect6 with two radio
 * buttons, switch Item Mode on or off with a check box, and press Start.
 * A row of stones bounces at the top of the screen as a small animation.
 */
public class MenuView extends VBox {

    private final GameMode gomoku = new GomokuMode();
    private final GameMode connect6 = new Connect6Mode();
    private final RadioButton gomokuButton = new RadioButton(gomoku.getName());
    private final RadioButton connect6Button = new RadioButton(connect6.getName());
    private final CheckBox itemBox = new CheckBox("Item Mode");
    private final StoneShape[] waveStones = new StoneShape[6];
    private double waveAngle;                              // moves the bouncing stones

    /** Builds the menu. app is used to start the game or open the rules. */
    public MenuView(Main app) {
        setStyle(Theme.SCREEN);
        setAlignment(Pos.CENTER);
        setSpacing(22);
        setPadding(new Insets(30));

        Label title = Theme.label("GOMOKU  &  CONNECT6", 46, Theme.GOLD, true);
        Label subtitle = Theme.label("Line up your stones before your opponent does - now with power-ups",
                15, Theme.GREY, false);

        Button start = Theme.button("Start Game", true);
        Button rules = Theme.button("How to Play", false);
        Button exit = Theme.button("Exit", false);
        start.setOnAction(e -> app.startGame(selectedMode(), itemBox.isSelected()));
        rules.setOnAction(e -> app.showRules());
        exit.setOnAction(e -> System.exit(0));
        HBox buttons = new HBox(14, start, rules, exit);
        buttons.setAlignment(Pos.CENTER);

        Label credit = Theme.label("CST210 Object-Oriented Programming  -  Group 13", 13, Theme.GREY, false);
        getChildren().addAll(createWave(), title, subtitle, createModeChoice(), createItemChoice(), buttons, credit);
    }

    /** Creates the two radio buttons for the game mode. Only one can be selected. */
    private HBox createModeChoice() {
        ToggleGroup group = new ToggleGroup();
        gomokuButton.setToggleGroup(group);
        connect6Button.setToggleGroup(group);
        gomokuButton.setSelected(true);

        HBox box = new HBox(20, createModeCard(gomokuButton, gomoku), createModeCard(connect6Button, connect6));
        box.setAlignment(Pos.CENTER);
        return box;
    }

    /** Creates a card with a radio button and the mode's rule summary. */
    private VBox createModeCard(RadioButton button, GameMode mode) {
        button.setStyle("-fx-text-fill: " + Theme.TEXT + "; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label description = Theme.label(mode.getDescription(), 13, Theme.GREY, false);

        // A row of stones shows how many in a row are needed to win.
        HBox row = new HBox(3);
        row.setAlignment(Pos.CENTER);
        for (int i = 0; i < mode.getWinLength(); i++) {
            row.getChildren().add(new StoneShape(Stone.BLACK, 9));
        }

        VBox card = new VBox(10, button, row, description);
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

    /** Returns the mode whose radio button is selected. */
    private GameMode selectedMode() {
        if (connect6Button.isSelected()) {
            return connect6;
        }
        return gomoku;
    }
}
