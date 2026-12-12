package cst210.view;

import cst210.model.Board;
import cst210.model.Position;
import cst210.model.Stone;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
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
 * Draws the board and the stones, and turns mouse clicks into board points.
 *
 * BoardView keeps a 2D array of the stones it is showing. sync() compares
 * that array with the real Board and only animates what changed: new stones
 * fade in, removed stones fade out, and stones that changed colour (Swap)
 * blink once. BoardView never changes the Board; it reports clicks to its
 * BoardListener (GameView). Short effects are drawn by an EffectLayer on top.
 */
public class BoardView extends Pane {

    public static final double PIXELS = 720;            // width and height of the board image

    private final int size;                              // lines per side (15)
    private final double cell;                           // distance between two lines
    private final BoardListener listener;
    private final StoneShape[][] stones;                 // stones on screen, null = empty
    private final Pane stoneLayer = new Pane();
    private final Circle lastMoveDot;                    // red dot on the newest stone
    private final StoneShape ghost;                      // faded stone that follows the mouse
    private final Circle targetRing;                     // red ring shown when aiming an item
    private final EffectLayer effects;

    private boolean targetMode;                          // true while choosing an item target
    private Position hovered;                            // point under the mouse, or null

    /** Creates the board picture for a board of the given size. */
    public BoardView(int size, BoardListener listener) {
        this.size = size;
        this.listener = listener;
        cell = PIXELS / (size + 1);                      // leave one cell of margin for labels
        stones = new StoneShape[size][size];
        setPrefSize(PIXELS, PIXELS);
        setMaxSize(PIXELS, PIXELS);

        drawBoard();

        lastMoveDot = new Circle(cell * 0.12, Color.RED);
        lastMoveDot.setVisible(false);
        ghost = new StoneShape(Stone.BLACK, cell * 0.45);
        ghost.setOpacity(0.4);
        ghost.setVisible(false);
        targetRing = new Circle(cell * 0.55, Color.TRANSPARENT);
        targetRing.setStroke(Color.RED);
        targetRing.setStrokeWidth(3);
        targetRing.setVisible(false);
        effects = new EffectLayer(cell);

        getChildren().addAll(stoneLayer, ghost, targetRing, lastMoveDot, effects);
        // The pictures on top must not block the mouse.
        effects.setMouseTransparent(true);
        ghost.setMouseTransparent(true);
        targetRing.setMouseTransparent(true);
        lastMoveDot.setMouseTransparent(true);

        setOnMouseMoved(e -> handleMouseMoved(e));
        setOnMouseExited(e -> {
            hovered = null;
            updateHover();
        });
        setOnMouseClicked(e -> handleMouseClicked(e));
    }

    /**
     * Updates the stones on screen so they match the board.
     * lastPlaced gets the red dot (null hides the dot).
     */
    public void sync(Board board, Position lastPlaced) {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Stone real = board.get(row, col);
                StoneShape shown = stones[row][col];
                if (shown == null && real != Stone.EMPTY) {
                    addStone(row, col, real);
                } else if (shown != null && real == Stone.EMPTY) {
                    removeStone(row, col);
                } else if (shown != null && real != shown.getColor()) {
                    changeStone(shown, real);
                }
            }
        }
        if (lastPlaced == null) {
            lastMoveDot.setVisible(false);
        } else {
            lastMoveDot.setCenterX(xOf(lastPlaced.getCol()));
            lastMoveDot.setCenterY(yOf(lastPlaced.getRow()));
            lastMoveDot.setVisible(true);
        }
        updateHover();
    }

    /**
     * Sets how the mouse preview looks: a faded stone of ghostColor for
     * normal moves, or a red ring while the player aims an item.
     */
    public void setHoverMode(Stone ghostColor, boolean targetMode) {
        this.targetMode = targetMode;
        ghost.setColor(ghostColor);
        updateHover();
    }

    /** Returns the layer used for item effects and the winning line. */
    public EffectLayer getEffects() {
        return effects;
    }

    /** Draws the wooden background, the grid lines, the star points and the coordinates. */
    private void drawBoard() {
        Rectangle wood = new Rectangle(PIXELS, PIXELS, Color.rgb(226, 176, 102));
        wood.setArcWidth(16);
        wood.setArcHeight(16);
        wood.setStroke(Color.rgb(138, 90, 34));
        wood.setStrokeWidth(3);
        getChildren().add(wood);

        double first = xOf(0);
        double last = xOf(size - 1);
        for (int i = 0; i < size; i++) {
            Line across = new Line(first, yOf(i), last, yOf(i));
            Line down = new Line(xOf(i), first, xOf(i), last);
            getChildren().addAll(across, down);

            // Letters above and below the board, numbers on the left and right.
            String letter = new Position(0, i).toString().substring(0, 1);
            addLabel(letter, xOf(i), cell * 0.45);
            addLabel(letter, xOf(i), PIXELS - cell * 0.45);
            addLabel("" + (i + 1), cell * 0.45, yOf(i));
            addLabel("" + (i + 1), PIXELS - cell * 0.45, yOf(i));
        }

        // Star points help players find their way, as on a real board.
        int edge = 3;
        int middle = size / 2;
        int far = size - 1 - edge;
        int[] points = {edge, middle, far};
        for (int row : points) {
            for (int col : points) {
                boolean onEdgeMiddle = (row == middle && col != middle) || (row != middle && col == middle);
                if (size < 19 && onEdgeMiddle) {
                    continue; // the 15 x 15 board has only 5 star points
                }
                getChildren().add(new Circle(xOf(col), yOf(row), 4, Color.BLACK));
            }
        }
    }

    /** Adds one coordinate label centred at (x, y). */
    private void addLabel(String text, double x, double y) {
        Text label = new Text(text);
        label.setFill(Color.rgb(107, 69, 25));
        label.setX(x - label.getLayoutBounds().getWidth() / 2);
        label.setY(y + 4);
        getChildren().add(label);
    }

    /** Puts a new stone on the screen; it fades in. */
    private void addStone(int row, int col, Stone color) {
        StoneShape stone = new StoneShape(color, cell * 0.45);
        stone.setCenterX(xOf(col));
        stone.setCenterY(yOf(row));
        stoneLayer.getChildren().add(stone);
        stones[row][col] = stone;

        FadeTransition fade = new FadeTransition(Duration.millis(200), stone);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /** Fades a stone out, then removes it (Bomb and Undo). */
    private void removeStone(int row, int col) {
        StoneShape stone = stones[row][col];
        stones[row][col] = null;

        FadeTransition fade = new FadeTransition(Duration.millis(300), stone);
        fade.setToValue(0);
        fade.play();
        // Remove the stone from the screen when the fade has finished.
        Timeline cleanUp = new Timeline(new KeyFrame(Duration.millis(300),
                e -> stoneLayer.getChildren().remove(stone)));
        cleanUp.play();
    }

    /** Changes a stone's colour (Swap): it fades out, changes colour, and fades back in. */
    private void changeStone(StoneShape stone, Stone newColor) {
        FadeTransition blink = new FadeTransition(Duration.millis(150), stone);
        blink.setFromValue(1);
        blink.setToValue(0);
        blink.setAutoReverse(true);  // fade back in after fading out
        blink.setCycleCount(2);
        blink.play();
        Timeline paint = new Timeline(new KeyFrame(Duration.millis(150), e -> stone.setColor(newColor)));
        paint.play();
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
