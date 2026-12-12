package cst210.view;

import cst210.model.Board;
import cst210.model.Position;
import cst210.model.Stone;
import javafx.animation.FadeTransition;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/**
 * Draws the board as a newspaper game diagram and turns mouse clicks into
 * board points. Every stone carries its move number, like a printed game
 * record.
 *
 * BoardView keeps a 2D array of the stones it is showing. sync() compares
 * that array with the real Board and only animates what changed: new stones
 * fade in and get the next move number, removed stones fade out and leave a
 * red cross, and stones that changed colour (Swap) blink once. BoardView
 * never changes the Board; it reports clicks to its BoardListener
 * (GameView). Pen marks and effects are drawn by an EffectLayer on top, and
 * each move is also written in a MoveRecord.
 */
public class BoardView extends Pane {

    public static final double PIXELS = 680;            // width and height of the board image

    private final int size;                              // lines per side (15)
    private final double cell;                           // distance between two lines
    private final BoardListener listener;
    private final MoveRecord record;                     // list of moves beside the board
    private final StoneShape[][] stones;                 // stones on screen, null = empty
    private final Text[][] numbers;                      // move number printed on each stone
    private final int[][] moveOf;                        // move number of each stone, 0 = empty
    private final Pane stoneLayer = new Pane();
    private final StoneShape ghost;                      // faded stone that follows the mouse
    private final Circle targetRing;                     // dashed red ring shown when aiming an item
    private final EffectLayer effects;

    private int moveCount;                               // stones placed so far this round
    private Position lastShown;                          // stone that has the last-move loop
    private boolean targetMode;                          // true while choosing an item target
    private Position hovered;                            // point under the mouse, or null

    /** Creates the board picture for a board of the given size. Moves are also written in record. */
    public BoardView(int size, BoardListener listener, MoveRecord record) {
        this.size = size;
        this.listener = listener;
        this.record = record;
        cell = PIXELS / (size + 1);                      // leave one cell of margin for labels
        stones = new StoneShape[size][size];
        numbers = new Text[size][size];
        moveOf = new int[size][size];
        setPrefSize(PIXELS, PIXELS);
        setMinSize(PIXELS, PIXELS);
        setMaxSize(PIXELS, PIXELS);

        drawBoard();

        ghost = new StoneShape(Stone.BLACK, cell * 0.46);
        ghost.setOpacity(0.35);
        ghost.setVisible(false);
        targetRing = new Circle(cell * 0.6, Color.TRANSPARENT);
        targetRing.setStroke(Color.web(Theme.RED));
        targetRing.setStrokeWidth(cell * 0.07);
        targetRing.getStrokeDashArray().setAll(cell * 0.18, cell * 0.12);
        targetRing.setVisible(false);
        effects = new EffectLayer(cell, size);

        getChildren().addAll(stoneLayer, ghost, targetRing, effects);
        // The pictures on top must not block the mouse.
        stoneLayer.setMouseTransparent(true);
        effects.setMouseTransparent(true);
        ghost.setMouseTransparent(true);
        targetRing.setMouseTransparent(true);

        setOnMouseMoved(e -> handleMouseMoved(e));
        setOnMouseExited(e -> {
            hovered = null;
            updateHover();
        });
        setOnMouseClicked(e -> handleMouseClicked(e));
    }

    /**
     * Updates the stones on screen so they match the board.
     * lastPlaced gets the red pen loop (null removes it).
     */
    public void sync(Board board, Position lastPlaced) {
        boolean added = false;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Stone real = board.get(row, col);
                StoneShape shown = stones[row][col];
                if (shown == null && real != Stone.EMPTY) {
                    addStone(row, col, real);
                    added = true;
                } else if (shown != null && real == Stone.EMPTY) {
                    removeStone(row, col);
                } else if (shown != null && real != shown.getColor()) {
                    changeStone(row, col, real);
                }
            }
        }
        if (added || !samePoint(lastPlaced, lastShown)) {
            effects.markLastMove(lastPlaced);
            lastShown = lastPlaced;
        }
        updateHover();
    }

    /**
     * Sets how the mouse preview looks: a faded stone of ghostColor for
     * normal moves, or a dashed red ring while the player aims an item.
     */
    public void setHoverMode(Stone ghostColor, boolean targetMode) {
        this.targetMode = targetMode;
        ghost.setColor(ghostColor);
        updateHover();
    }

    /** Returns the layer used for pen marks, item effects and the winning line. */
    public EffectLayer getEffects() {
        return effects;
    }

    /** Draws the grid, the heavy frame, the star points and the coordinates. */
    private void drawBoard() {
        double first = xOf(0);
        double last = xOf(size - 1);
        for (int i = 0; i < size; i++) {
            Line across = new Line(first, yOf(i), last, yOf(i));
            Line down = new Line(xOf(i), first, xOf(i), last);
            for (Line line : new Line[] {across, down}) {
                line.setStroke(Color.web(Theme.INK));
                line.setStrokeWidth(1);
            }
            getChildren().addAll(across, down);

            // Letters above and below the board, numbers on the left and right.
            String letter = new Position(0, i).toString().substring(0, 1);
            addLabel(letter, xOf(i), cell * 0.42);
            addLabel(letter, xOf(i), PIXELS - cell * 0.42);
            addLabel("" + (i + 1), cell * 0.42, yOf(i));
            addLabel("" + (i + 1), PIXELS - cell * 0.42, yOf(i));
        }

        // A heavy frame around the grid, as in a printed diagram.
        Rectangle frame = new Rectangle(first, first, last - first, last - first);
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web(Theme.INK));
        frame.setStrokeWidth(3);
        getChildren().add(frame);

        // Star points help players find their way, as on a real board.
        int edge = 3;
        int middle = size / 2;
        int far = size - 1 - edge;
        int[][] points = {{edge, edge}, {edge, far}, {middle, middle}, {far, edge}, {far, far}};
        for (int[] point : points) {
            getChildren().add(new Circle(xOf(point[1]), yOf(point[0]), cell * 0.09, Color.web(Theme.INK)));
        }
    }

    /** Adds one coordinate label centred at (x, y). */
    private void addLabel(String text, double x, double y) {
        Text label = new Text(text);
        label.setFont(Theme.strong(14));
        label.setFill(Color.web(Theme.GREY));
        label.setTextOrigin(VPos.CENTER);
        label.setX(x - label.getLayoutBounds().getWidth() / 2);
        label.setY(y);
        getChildren().add(label);
    }

    /** Puts a new stone with the next move number on the screen; it fades in. */
    private void addStone(int row, int col, Stone color) {
        moveCount++;
        StoneShape stone = new StoneShape(color, cell * 0.46);
        stone.setCenterX(xOf(col));
        stone.setCenterY(yOf(row));
        Text number = new Text(String.valueOf(moveCount));
        number.setFont(Theme.headline(cell * (moveCount < 100 ? 0.46 : 0.38)));
        number.setTextOrigin(VPos.CENTER);
        number.setX(xOf(col) - number.getLayoutBounds().getWidth() / 2);
        number.setY(yOf(row) + 1);
        paintNumber(number, color);

        stoneLayer.getChildren().addAll(stone, number);
        stones[row][col] = stone;
        numbers[row][col] = number;
        moveOf[row][col] = moveCount;
        effects.clearStrike(row, col);
        record.add(moveCount, color, new Position(row, col));

        fade(stone, 0, 1, 200, false);
        fade(number, 0, 1, 200, false);
    }

    /** Fades a stone out, removes it and leaves a red cross (Bomb and Undo). */
    private void removeStone(int row, int col) {
        fade(stones[row][col], 1, 0, 300, true);
        fade(numbers[row][col], 1, 0, 300, true);
        record.strike(moveOf[row][col]);
        stones[row][col] = null;
        numbers[row][col] = null;
        moveOf[row][col] = 0;
        effects.strike(row, col);
    }

    /** Changes a stone's colour (Swap): it fades out, changes colour, and fades back in. */
    private void changeStone(int row, int col, Stone newColor) {
        StoneShape stone = stones[row][col];
        Text number = numbers[row][col];
        record.mark(moveOf[row][col], newColor);
        fade(number, 1, 0, 150, false);
        FadeTransition out = new FadeTransition(Duration.millis(150), stone);
        out.setFromValue(1);
        out.setToValue(0);
        out.setOnFinished(e -> {
            stone.setColor(newColor);
            paintNumber(number, newColor);
            fade(stone, 0, 1, 150, false);
            fade(number, 0, 1, 150, false);
        });
        out.play();
    }

    /** Prints a move number in white on a black stone and in black on a white stone. */
    private void paintNumber(Text number, Stone stoneColor) {
        number.setFill(Color.web(stoneColor == Stone.BLACK ? Theme.WHITE : Theme.INK));
    }

    /** Fades a node from one opacity to another; remove takes it off the screen afterwards. */
    private void fade(Node node, double from, double to, int millis, boolean remove) {
        FadeTransition fade = new FadeTransition(Duration.millis(millis), node);
        fade.setFromValue(from);
        fade.setToValue(to);
        if (remove) {
            fade.setOnFinished(e -> stoneLayer.getChildren().remove(node));
        }
        fade.play();
    }

    /** Remembers the point under the mouse and moves the preview there. */
    private void handleMouseMoved(MouseEvent e) {
        hovered = toPosition(e.getX(), e.getY());
        updateHover();
    }

    /** Left click reports the point; right click cancels an item. */
    private void handleMouseClicked(MouseEvent e) {
        if (e.getButton() == MouseButton.SECONDARY) {
            listener.onRightClick();
            return;
        }
        Position pos = toPosition(e.getX(), e.getY());
        if (pos != null) {
            listener.onCellClicked(pos);
        }
    }

    /** Shows the preview stone or the target ring at the hovered point, if allowed. */
    private void updateHover() {
        boolean show = hovered != null && listener.isHoverAllowed(hovered);
        ghost.setVisible(show && !targetMode);
        targetRing.setVisible(show && targetMode);
        if (show) {
            ghost.setCenterX(xOf(hovered.getCol()));
            ghost.setCenterY(yOf(hovered.getRow()));
            targetRing.setCenterX(xOf(hovered.getCol()));
            targetRing.setCenterY(yOf(hovered.getRow()));
        }
    }

    /** Returns true if both points are null, or both are the same point. */
    private boolean samePoint(Position a, Position b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.getRow() == b.getRow() && a.getCol() == b.getCol();
    }

    /** Converts a mouse position in pixels to the nearest board point, or null if outside. */
    private Position toPosition(double x, double y) {
        int col = (int) Math.round(x / cell - 1);
        int row = (int) Math.round(y / cell - 1);
        if (row < 0 || row >= size || col < 0 || col >= size) {
            return null;
        }
        return new Position(row, col);
    }

    /** Returns the x pixel of a column line. */
    private double xOf(int col) {
        return cell * (col + 1);
    }

    /** Returns the y pixel of a row line. */
    private double yOf(int row) {
        return cell * (row + 1);
    }
}
