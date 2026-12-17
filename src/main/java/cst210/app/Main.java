package cst210.app;

import cst210.mode.GameMode;
import cst210.view.GameView;
import cst210.view.MenuView;
import cst210.view.RulesView;
import cst210.view.Theme;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

/**
 * Starts the program and switches between the screens.
 * The program has one window (the Stage) with one Scene. Each screen (menu,
 * rules, game) is laid out at WIDTH x HEIGHT and put in the middle of the
 * window, scaled to fit. So a maximised or full-screen window shows the
 * same screen, only larger, and switching screens keeps the window size.
 */
public class Main extends Application {

    public static final double WIDTH = 1180;
    public static final double HEIGHT = 820;

    private final StackPane host = new StackPane();         // fills the window, centres the screen
    private final Group frame = new Group();                // holds the screen that is shown
    private final Scale scale = new Scale(1, 1, 0, 0);      // fits the screen into the window

    /** Called by JavaFX when the program starts: opens the window on the menu. */
    @Override
    public void start(Stage stage) {
        Theme.apply(host);                                   // newsprint background behind the screen
        host.getChildren().add(frame);
        host.widthProperty().addListener((obs, old, now) -> fit());
        host.heightProperty().addListener((obs, old, now) -> fit());

        stage.setTitle("Gomoku - CST210 Group 13");
        stage.setScene(new Scene(host, WIDTH, HEIGHT));
        stage.setMinWidth(WIDTH * 0.6);
        stage.setMinHeight(HEIGHT * 0.6);
        showMenu();
        stage.show();
    }

    /** Shows the main menu. */
    public void showMenu() {
        showScreen(new MenuView(this));
    }

    /** Shows the rules page. Its Back button returns to the screen that is open now. */
    public void showRules() {
        Parent previous = frame.getChildren().isEmpty() ? null : (Parent) frame.getChildren().get(0);
        showScreen(new RulesView(this, previous));
    }

    /** Starts a game with the mode and Item Mode setting chosen on the menu. */
    public void startGame(GameMode mode, boolean itemsEnabled) {
        GameView game = new GameView(this, mode, itemsEnabled);
        showScreen(game);
        game.requestFocus();                     // so the Esc key reaches the game screen
    }

    /** Puts a screen in the window at its designed size (also used by the rules page's Back button). */
    public void showScreen(Parent screen) {
        if (screen instanceof Region region) {
            region.setMinSize(WIDTH, HEIGHT);
            region.setPrefSize(WIDTH, HEIGHT);
            region.setMaxSize(WIDTH, HEIGHT);
        }
        screen.getTransforms().setAll(scale);
        frame.getChildren().setAll(screen);
        fit();
    }

    /** Scales the screen so it fills as much of the window as it can without changing shape. */
    private void fit() {
        double factor = Math.min(host.getWidth() / WIDTH, host.getHeight() / HEIGHT);
        if (factor > 0) {
            scale.setX(factor);
            scale.setY(factor);
        }
    }

    /** Launches the JavaFX program. */
    public static void main(String[] args) {
        launch(args);
    }
}
