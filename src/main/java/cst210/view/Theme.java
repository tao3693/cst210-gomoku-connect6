package cst210.view;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Colours and styles shared by all screens, so every screen looks the same
 * and a colour only has to be changed in one place. The styles are JavaFX
 * style strings passed to setStyle(). The two static helper methods create
 * the labels and buttons used everywhere.
 */
public class Theme {

    public static final String GOLD = "#f0b429";
    public static final String TEXT = "#f5f7fa";
    public static final String GREY = "#9aa5b1";
    public static final String HINT = "#ffe8a3";

    public static final String SCREEN = "-fx-background-color: #1f2933;";
    public static final String CARD = "-fx-background-color: #2b3a4a; -fx-background-radius: 12;";
    public static final String TOAST = "-fx-background-color: #141a21; -fx-background-radius: 8;"
            + " -fx-padding: 10 20 10 20; -fx-font-size: 15px; -fx-font-weight: bold;";
    public static final String OVERLAY = "-fx-background-color: rgba(10, 14, 18, 0.6);";
    public static final String RESULT_CARD = "-fx-background-color: #263445; -fx-background-radius: 16;"
            + " -fx-border-color: " + GOLD + "; -fx-border-width: 2; -fx-border-radius: 16; -fx-padding: 28;";

    private static final String MAIN_BUTTON = "-fx-background-color: " + GOLD + "; -fx-text-fill: #1f2933;"
            + " -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-radius: 20; -fx-padding: 8 24 8 24;";
    private static final String PLAIN_BUTTON = "-fx-background-color: transparent; -fx-text-fill: " + TEXT + ";"
            + " -fx-border-color: " + GREY + "; -fx-border-radius: 20; -fx-padding: 6 16 6 16;";

    /** Creates a label with the given text size (in pixels) and colour. */
    public static Label label(String text, int size, String color, boolean bold) {
        Label label = new Label(text);
        String weight = bold ? "bold" : "normal";
        label.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: " + color
                + "; -fx-font-weight: " + weight + ";");
        label.setWrapText(true);
        return label;
    }

    /** Creates a button. The main button of a screen is gold; the others are outlined. */
    public static Button button(String text, boolean main) {
        Button button = new Button(text);
        button.setStyle(main ? MAIN_BUTTON : PLAIN_BUTTON);
        button.setMinWidth(100);
        return button;
    }
}
