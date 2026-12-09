package cst210.view;

import cst210.model.Position;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * A see-through layer on top of the board that draws short effects:
 * the explosion ring of an item, a coloured flash over the whole board,
 * a red cross for an illegal click, rings around chosen item targets and
 * the flashing winning line. BoardView creates it; GameView calls it.
 */
public class EffectLayer extends Pane {

    private final double cell;                           // same spacing as BoardView
    private final Rectangle flash;                       // covers the whole board for a moment
    private final List<Circle> selectionRings = new ArrayList<>();

    /** Creates the layer. cell is the distance between two board lines. */
    public EffectLayer(double cell) {
        this.cell = cell;
        flash = new Rectangle(BoardView.PIXELS, BoardView.PIXELS);
        flash.setArcWidth(16);
        flash.setArcHeight(16);
        flash.setOpacity(0);
        getChildren().add(flash);
    }

    /**
     * Draws a ring that grows and fades out at a point (Bomb, Swap).
     * A Timeline moves the ring a little every 20 ms, 25 times.
     */
    public void burst(Position pos, String color) {
        Circle ring = new Circle(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.3, Color.TRANSPARENT);
        ring.setStroke(Color.web(color));                // web() reads a colour like "#e74c3c"
        ring.setStrokeWidth(4);
        getChildren().add(ring);

        Timeline grow = new Timeline(new KeyFrame(Duration.millis(20), e -> {
            ring.setRadius(ring.getRadius() + 2);
            ring.setOpacity(ring.getOpacity() - 0.04);
            if (ring.getOpacity() <= 0.05) {
                getChildren().remove(ring);
            }
        }));
        grow.setCycleCount(25);
        grow.play();
    }

    /** Covers the board with a colour that fades away (Freeze, Undo, skipped turn). */
    public void flash(String color) {
        flash.setFill(Color.web(color));
        FadeTransition fade = new FadeTransition(Duration.millis(700), flash);
        fade.setFromValue(0.5);
        fade.setToValue(0);
        fade.play();
    }

    /** Shows a red cross that fades away, used when a click is not allowed. */
    public void cross(Position pos) {
        double x = xOf(pos.getCol());
        double y = yOf(pos.getRow());
        double d = cell * 0.25;
        Line line1 = new Line(x - d, y - d, x + d, y + d);
        Line line2 = new Line(x - d, y + d, x + d, y - d);
        line1.setStroke(Color.RED);
        line2.setStroke(Color.RED);
        line1.setStrokeWidth(3);
        line2.setStrokeWidth(3);
        Group cross = new Group(line1, line2);
        getChildren().add(cross);

        FadeTransition fade = new FadeTransition(Duration.millis(500), cross);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.play();
        Timeline cleanUp = new Timeline(new KeyFrame(Duration.millis(500), e -> getChildren().remove(cross)));
        cleanUp.play();
    }

    /** Draws an orange ring around a stone the player has chosen as an item target. */
    public void showSelection(Position pos) {
        Circle ring = new Circle(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.55, Color.TRANSPARENT);
        ring.setStroke(Color.ORANGE);
        ring.setStrokeWidth(3);
        selectionRings.add(ring);
        getChildren().add(ring);
    }

    /** Removes all target rings. */
    public void clearSelection() {
        for (Circle ring : selectionRings) {
            getChildren().remove(ring);
        }
        selectionRings.clear();
    }

    /**
     * Draws a gold line through the winning stones, with a ring around each
     * stone, and makes them flash on and off forever.
     */
    public void showWinLine(List<Position> line) {
        if (line.isEmpty()) {
            return;
        }
        Group winGroup = new Group();
        Position first = line.get(0);
        Position last = line.get(line.size() - 1);
        Line stroke = new Line(xOf(first.getCol()), yOf(first.getRow()), xOf(last.getCol()), yOf(last.getRow()));
        stroke.setStroke(Color.GOLD);
        stroke.setStrokeWidth(cell * 0.15);
        winGroup.getChildren().add(stroke);
        for (Position pos : line) {
            Circle ring = new Circle(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.55, Color.TRANSPARENT);
            ring.setStroke(Color.GOLD);
            ring.setStrokeWidth(3);
            winGroup.getChildren().add(ring);
        }
        getChildren().add(winGroup);

        // Switch the line on and off every 0.4 seconds, like a flashing text.
        Timeline blink = new Timeline(new KeyFrame(Duration.millis(400),
                e -> winGroup.setVisible(!winGroup.isVisible())));
        blink.setCycleCount(Timeline.INDEFINITE);
        blink.play();
    }

    /** Returns the x pixel of a column line (same formula as BoardView). */
    private double xOf(int col) {
        return cell * (col + 1);
    }

    /** Returns the y pixel of a row line (same formula as BoardView). */
    private double yOf(int row) {
        return cell * (row + 1);
    }
}
