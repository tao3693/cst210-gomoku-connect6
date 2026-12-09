package cst210.app;

import cst210.mode.GameMode;
import cst210.view.GameView;
import cst210.view.MenuView;
import cst210.view.RulesView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Starts the program and switches between the screens.
 * The program has one window (the Stage). Each screen (menu, rules, game)
 * is placed in a Scene, and the methods below put the right Scene in the window.
 */
public class Main extends Application {

    public static final double WIDTH = 1180;
    public static final double HEIGHT = 820;

    private Stage stage;

    /** Called by JavaFX when the program starts: opens the window on the menu. */
    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Gomoku & Connect6 - CST210 Group 13");
        stage.setMinWidth(WIDTH);
        stage.setMinHeight(HEIGHT);
        showMenu();
        stage.show();
    }

    /** Shows the main menu. */
    public void showMenu() {
        stage.setScene(new Scene(new MenuView(this), WIDTH, HEIGHT));
    }

    /** Shows the rules page. Its Back button returns to the screen that is open now. */
    public void showRules() {
        Scene previous = stage.getScene();
        stage.setScene(new Scene(new RulesView(this, previous), WIDTH, HEIGHT));
    }

    /** Starts a game with the mode and Item Mode setting chosen on the menu. */
    public void startGame(GameMode mode, boolean itemsEnabled) {
        GameView game = new GameView(this, mode, itemsEnabled);
        stage.setScene(new Scene(game, WIDTH, HEIGHT));
        game.requestFocus();                     // so the Esc key reaches the game screen
    }

    /** Puts an existing scene back in the window (used by the rules page's Back button). */
    public void showScene(Scene scene) {
        stage.setScene(scene);
    }

    /** Launches the JavaFX program. */
    public static void main(String[] args) {
        launch(args);
    }
}
