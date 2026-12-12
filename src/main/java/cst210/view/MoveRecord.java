package cst210.view;

import cst210.model.Position;
import cst210.model.Stone;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

import java.util.ArrayList;
import java.util.List;

/**
 * The game record printed beside the board, like the move list under a
 * newspaper game diagram: move number, stone colour and point, for
 * example "23 ● H8". A move whose stone was later removed by an item is
 * struck through in red; a stone that changed colour (Swap) gets its new
 * colour and a red outline. The list shows as many of the newest moves as
 * fit in its height, four to a row. BoardView adds the moves.
 */
public class MoveRecord extends Pane {

    private static final int COLUMNS = 4;
    private static final double ROW_HEIGHT = 28;

    private final List<StackPane> entries = new ArrayList<>();
    private final List<StoneShape> stones = new ArrayList<>();   // the small stone of each entry

    /** Creates an empty record. */
    public MoveRecord() {
        setMinHeight(ROW_HEIGHT);
    }

    /** Removes every move, used when a new round starts. */
    public void clear() {
        entries.clear();
        stones.clear();
        getChildren().clear();
    }

    /** Adds a move to the end of the record. */
    public void add(int number, Stone color, Position pos) {
        Label numberLabel = Theme.label(String.valueOf(number), Theme.headline(17), Theme.INK);
        numberLabel.setMinWidth(30);
        numberLabel.setAlignment(Pos.CENTER_RIGHT);
        StoneShape stone = new StoneShape(color, 6);
        Label point = Theme.label(pos.toString(), Theme.strong(15), Theme.INK);
        HBox row = new HBox(6, numberLabel, stone, point);
        row.setAlignment(Pos.CENTER_LEFT);

        StackPane entry = new StackPane(row);
        entry.setAlignment(Pos.CENTER_LEFT);
        entries.add(entry);
        stones.add(stone);
        getChildren().add(entry);
        requestLayout();
    }

    /** Strikes through move number (counting from 1) in red. */
    public void strike(int number) {
        if (number < 1 || number > entries.size()) {
            return;
        }
        StackPane entry = entries.get(number - 1);
        HBox row = (HBox) entry.getChildren().get(0);
        row.setOpacity(0.55);
        Line line = new Line(0, 0, 76, 0);
        line.setStroke(Color.web(Theme.RED));
        line.setStrokeWidth(2.5);
        line.setTranslateX(4);
        entry.getChildren().add(line);
    }

    /** Shows that move number (counting from 1) changed colour: new colour, red outline. */
    public void mark(int number, Stone newColor) {
        if (number < 1 || number > stones.size()) {
            return;
        }
        StoneShape stone = stones.get(number - 1);
        stone.setColor(newColor);
        stone.setStroke(Color.web(Theme.RED));
        stone.setStrokeWidth(2.5);
    }

    /** Places the newest moves in rows of four and hides older ones that do not fit. */
    @Override
    protected void layoutChildren() {
        int rows = Math.max(1, (int) (getHeight() / ROW_HEIGHT));
        int capacity = rows * COLUMNS;
        int first = Math.max(0, entries.size() - capacity);
        double columnWidth = getWidth() / COLUMNS;
        for (int i = 0; i < entries.size(); i++) {
            StackPane entry = entries.get(i);
            boolean shown = i >= first;
            entry.setVisible(shown);
            if (shown) {
                int slot = i - first;
                entry.resizeRelocate((slot % COLUMNS) * columnWidth, (slot / COLUMNS) * ROW_HEIGHT,
                        columnWidth, ROW_HEIGHT);
            }
        }
    }
}
