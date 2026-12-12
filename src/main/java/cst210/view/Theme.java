package cst210.view;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;

import java.util.List;

/**
 * Colours, fonts and small helpers shared by all screens, so every screen
 * looks the same and a colour only has to be changed in one place.
 *
 * The look is a newspaper game column: grey paper, black ink and one red.
 * Borders and hover effects are in the style sheet newsprint.css; fonts are
 * chosen here from the fonts installed on the computer.
 */
public class Theme {

    public static final String PAPER = "#E8E8E4";       // background
    public static final String INK = "#141414";         // text, lines, black stones
    public static final String GREY = "#5E5E5A";        // secondary text
    public static final String RULE = "#8C8C87";        // light lines and empty slots
    public static final String FADED = "#A3A39E";       // text of disabled items
    public static final String RED = "#D4231B";         // last move, targets, win, main action
    public static final String WHITE = "#FBFBF9";       // white stones and item tiles
    public static final String COLD = "#1D6A9E";        // Freeze

    private static final String STYLESHEET = Theme.class.getResource("newsprint.css").toExternalForm();

    // The first font in each list that is installed is used.
    private static final String HEADLINE = pick("Franklin Gothic Demi Cond", "Franklin Gothic Medium Cond",
            "Arial Narrow", "Bahnschrift");
    private static final String TEXT = pick("Franklin Gothic Book", "Segoe UI", "Arial");
    private static final String STRONG = pick("Franklin Gothic Demi", "Franklin Gothic Medium", "Segoe UI Semibold",
            "Arial");
    private static final String CAPTION = pick("Georgia", "Cambria", "Times New Roman");

    /** Adds the style sheet to a screen, so its style classes work. */
    public static void apply(Parent root) {
        root.getStylesheets().add(STYLESHEET);
    }

    /** Condensed headline font, for titles, the turn plate and numbers. */
    public static Font headline(double size) {
        return Font.font(HEADLINE, FontWeight.BOLD, size);
    }

    /** Plain text font. */
    public static Font text(double size) {
        return Font.font(TEXT, FontWeight.NORMAL, size);
    }

    /** Bold text font, for labels and buttons. */
    public static Font strong(double size) {
        return Font.font(STRONG, FontWeight.BOLD, size);
    }

    /** Serif font, for hints and the rules text, like a newspaper caption. */
    public static Font caption(double size) {
        return Font.font(CAPTION, FontWeight.NORMAL, size);
    }

    /** Creates a label with the given font and colour. */
    public static Label label(String text, Font font, String color) {
        Label label = new Label(text);
        label.setFont(font);
        label.setTextFill(Color.web(color));
        label.setWrapText(true);
        return label;
    }

    /** Creates a button. The main button of a screen is solid ink; the others are outlined. */
    public static Button button(String text, boolean main) {
        Button button = new Button(text);
        button.setFont(strong(15));
        button.getStyleClass().add("news-button");
        if (main) {
            button.getStyleClass().add("main");
        }
        return button;
    }

    /**
     * Draws an item icon. path is SVG path data on a 24 x 24 grid (from
     * Item.getIcon()); it is drawn as lines in the given colour and size.
     */
    public static Pane icon(String path, double size, String color) {
        SVGPath shape = new SVGPath();
        shape.setContent(path);
        shape.setFill(Color.TRANSPARENT);
        shape.setStroke(Color.web(color));
        shape.setStrokeWidth(2);
        shape.setStrokeLineCap(StrokeLineCap.ROUND);
        shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
        // Grow the 24 x 24 drawing to the wanted size, measured from the top-left corner.
        shape.getTransforms().add(new Scale(size / 24, size / 24, 0, 0));

        Pane box = new Pane(shape);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setMouseTransparent(true);
        return box;
    }

    /** Returns the first of the given fonts that is installed, or the system font. */
    private static String pick(String... names) {
        List<String> installed = Font.getFamilies();
        for (String name : names) {
            if (installed.contains(name)) {
                return name;
            }
        }
        return Font.getDefault().getFamily();
    }
}
