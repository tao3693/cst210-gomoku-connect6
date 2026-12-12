package cst210.view;

import cst210.app.Main;
import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.mode.GameMode;
import cst210.mode.GomokuMode;
import cst210.model.Board;
import cst210.model.Position;
import cst210.model.Stone;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The main menu, laid out like the front page of a newspaper. On the left
 * a framed part of the game board replays a short game: nine numbered
 * stones appear one by one and Black's winning five is circled in red. On
 * the right are the Item Mode check box with the four items, and the
 * buttons to start the game, read the rules or exit.
 */
public class MenuView extends VBox {

    // The short game shown on the board: Black and White take turns, Black wins on move 9.
    private static final int[][] DEMO_MOVES = {
        {7, 7}, {7, 9}, {6, 8}, {9, 7}, {8, 6}, {5, 7}, {5, 9}, {4, 10}, {9, 5}
    };
    private static final int FIRST_LINE = 1;               // the window runs from line 2 to line 15
    private static final int CELLS_SHOWN = 13;

    private final GameMode gomoku = new GomokuMode();
    private final CheckBox itemBox = new CheckBox("Item Mode");

    /** Builds the menu. app is used to start the game or open the rules. */
    public MenuView(Main app) {
        Theme.apply(this);
        setPadding(new Insets(26, 48, 26, 48));

        HBox body = new HBox(48, createBoardWindow(), createChoices(app));
        VBox.setMargin(body, new Insets(22, 0, 0, 0));
        getChildren().addAll(createMasthead(), body);
    }

    /** Creates the masthead: the title with a thick and a thin rule under it. */
    private VBox createMasthead() {
        Label title = Theme.label("GOMOKU", Theme.headline(128), Theme.INK);
        title.setWrapText(false);
        HBox row = new HBox(title);
        row.getStyleClass().add("masthead");
        Region thinRule = new Region();
        thinRule.getStyleClass().add("thin-rule");
        return new VBox(3, row, thinRule);
    }

    /**
     * Creates the part of the board that replays the short game. It is a
     * real BoardView (same spacing as in the game) seen through a framed
     * square window, so the menu and the game draw stones the same way.
     */
    private Pane createBoardWindow() {
        BoardView boardView = new BoardView(gomoku.getBoardSize(), new BoardListener() {
            @Override
            public void onCellClicked(Position pos) {
            }

            @Override
            public void onRightClick() {
            }

            @Override
            public boolean isHoverAllowed(Position pos) {
                return false;
            }
        }, new MoveRecord());
        boardView.setMouseTransparent(true);

        double cell = BoardView.PIXELS / (gomoku.getBoardSize() + 1);
        double offset = cell * (FIRST_LINE + 1);           // the frame sits on the first line shown
        double side = cell * CELLS_SHOWN;
        boardView.setLayoutX(-offset);
        boardView.setLayoutY(-offset);

        Pane window = new Pane(boardView);
        window.setClip(new Rectangle(side, side));
        window.setPrefSize(side, side);
        window.setMinSize(side, side);
        window.setMaxSize(side, side);
        window.getStyleClass().add("diagram-frame");
        playDemo(boardView);
        return window;
    }

    /**
     * Places the demo stones one after another with a Timeline (one stone
     * every 0.3 s), then circles Black's five. The Timeline runs once.
     */
    private void playDemo(BoardView boardView) {
        Board board = new Board(gomoku.getBoardSize());
        Timeline demo = new Timeline();
        for (int i = 0; i < DEMO_MOVES.length; i++) {
            Position pos = new Position(DEMO_MOVES[i][0], DEMO_MOVES[i][1]);
            Stone color = (i % 2 == 0) ? Stone.BLACK : Stone.WHITE;
            demo.getKeyFrames().add(new KeyFrame(Duration.millis(400 + i * 300), e -> {
                board.place(pos, color);
                boardView.sync(board, pos);
            }));
        }
        // Black's stones are moves 1, 3, 5, 7 and 9; sort them from the bottom row to the top row.
        List<Position> five = new ArrayList<>();
        for (int i = 0; i < DEMO_MOVES.length; i += 2) {
            five.add(new Position(DEMO_MOVES[i][0], DEMO_MOVES[i][1]));
        }
        five.sort((a, b) -> b.getRow() - a.getRow());
        demo.getKeyFrames().add(new KeyFrame(Duration.millis(400 + DEMO_MOVES.length * 300 + 200),
                e -> boardView.getEffects().showWinLine(five)));
        demo.play();
    }

    /** Creates the right side: the Item Mode choice with its four items, and the buttons. */
    private VBox createChoices(Main app) {
        itemBox.setFont(Theme.strong(22));
        itemBox.getStyleClass().add("news-check");
        GridPane items = new GridPane();
        items.setHgap(36);
        items.setVgap(14);
        List<Item> all = ItemFactory.allItems();
        for (int i = 0; i < all.size(); i++) {
            Item item = all.get(i);
            HBox entry = new HBox(12, Theme.icon(item.getIcon(), 32, item.getColor()),
                    Theme.label(item.getName(), Theme.strong(20), Theme.INK));
            entry.setAlignment(Pos.CENTER_LEFT);
            items.add(entry, i % 2, i / 2);
        }
        VBox itemChoice = new VBox(16, itemBox, items);
        itemChoice.getStyleClass().add("section-rule");
        itemChoice.setPadding(new Insets(0, 0, 20, 0));

        Button start = Theme.button("Start Game", true);
        Button rules = Theme.button("How to Play", false);
        Button exit = Theme.button("Exit", false);
        for (Button button : new Button[] {start, rules, exit}) {
            button.setFont(Theme.strong(18));
            button.setStyle("-fx-padding: 10 24 10 24;");   // larger than the style sheet's buttons
        }
        start.setOnAction(e -> app.startGame(gomoku, itemBox.isSelected()));
        rules.setOnAction(e -> app.showRules());
        exit.setOnAction(e -> System.exit(0));
        HBox buttons = new HBox(12, start, rules, exit);

        Region push = new Region();                         // the buttons line up with the board's bottom edge
        VBox.setVgrow(push, Priority.ALWAYS);
        VBox choices = new VBox(itemChoice, push, buttons);
        HBox.setHgrow(choices, Priority.ALWAYS);
        return choices;
    }
}
