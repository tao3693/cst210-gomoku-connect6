package cst210.view;

import cst210.model.Position;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A see-through layer on top of the board that draws the marks a reporter
 * would add to a game diagram with a red pen: a loop around the newest
 * stone, loops around chosen item targets, a cross where a stone was
 * removed, and a long loop around the winning line. Each pen mark draws
 * itself once. It also draws short item effects (a growing ring, a flash
 * over the board) and a cross for an illegal click.
 * BoardView creates it; BoardView and GameView call it.
 */
public class EffectLayer extends Pane {

    private static final Interpolator EASE_OUT = Interpolator.SPLINE(0.16, 1, 0.3, 1);

    private final double cell;                           // same spacing as BoardView
    private final Rectangle flash;                       // covers the whole board for a moment
    private final Node[][] strikes;                      // crosses on points whose stone was removed
    private final List<Node> selectionMarks = new ArrayList<>();
    private Node lastMoveMark;                           // loop around the newest stone

    /** Creates the layer. cell is the distance between two lines; size is the number of lines. */
    public EffectLayer(double cell, int size) {
        this.cell = cell;
        strikes = new Node[size][size];
        flash = new Rectangle(BoardView.PIXELS, BoardView.PIXELS);
        flash.setOpacity(0);
        getChildren().add(flash);
    }

    /** Draws a red loop around the newest stone and removes the old one. null removes it. */
    public void markLastMove(Position pos) {
        getChildren().remove(lastMoveMark);
        lastMoveMark = null;
        if (pos != null) {
            lastMoveMark = penLoop(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.62, cell * 0.62, 0, 2.2,
                    seedOf(pos));
            getChildren().add(lastMoveMark);
            drawOn((Path) lastMoveMark, 320);
        }
    }

    /** Leaves a red cross on a point whose stone was removed by an item (Bomb, Undo). */
    public void strike(int row, int col) {
        clearStrike(row, col);
        double x = xOf(col);
        double y = yOf(row);
        double d = cell * 0.28;
        Path first = penStroke(x - d, y - d * 1.05, x + d, y + d * 0.95);
        Path second = penStroke(x - d * 0.95, y + d, x + d * 1.05, y - d);
        Group cross = new Group(first, second);
        strikes[row][col] = cross;
        getChildren().add(cross);
        drawOn(first, 160);
        drawOn(second, 220);
    }

    /** Removes the cross on a point, used when a new stone is placed there. */
    public void clearStrike(int row, int col) {
        if (strikes[row][col] != null) {
            getChildren().remove(strikes[row][col]);
            strikes[row][col] = null;
        }
    }

    /** Draws a ring that grows and fades out at a point (Bomb, Swap). */
    public void burst(Position pos, String color) {
        Circle ring = new Circle(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.3, Color.TRANSPARENT);
        ring.setStroke(Color.web(color));
        ring.setStrokeWidth(cell * 0.09);
        getChildren().add(ring);

        Timeline grow = new Timeline(new KeyFrame(Duration.millis(520),
                new KeyValue(ring.radiusProperty(), cell * 1.4, EASE_OUT),
                new KeyValue(ring.opacityProperty(), 0, Interpolator.EASE_IN)));
        grow.setOnFinished(e -> getChildren().remove(ring));
        grow.play();
    }

    /** Covers the board with a colour that fades away (Freeze, Undo, skipped turn). */
    public void flash(String color) {
        flash.setFill(Color.web(color));
        FadeTransition fade = new FadeTransition(Duration.millis(700), flash);
        fade.setFromValue(0.28);
        fade.setToValue(0);
        fade.play();
    }

    /** Shows a red cross that fades away, used when a click is not allowed. */
    public void cross(Position pos) {
        double x = xOf(pos.getCol());
        double y = yOf(pos.getRow());
        double d = cell * 0.22;
        Line line1 = new Line(x - d, y - d, x + d, y + d);
        Line line2 = new Line(x - d, y + d, x + d, y - d);
        for (Line line : new Line[] {line1, line2}) {
            line.setStroke(Color.web(Theme.RED));
            line.setStrokeWidth(cell * 0.08);
            line.setStrokeLineCap(StrokeLineCap.ROUND);
        }
        Group cross = new Group(line1, line2);
        getChildren().add(cross);

        FadeTransition fade = new FadeTransition(Duration.millis(500), cross);
        fade.setFromValue(1);
        fade.setToValue(0);
        fade.setOnFinished(e -> getChildren().remove(cross));
        fade.play();
    }

    /** Draws a red loop around a stone the player has chosen as an item target. */
    public void showSelection(Position pos) {
        Path loop = penLoop(xOf(pos.getCol()), yOf(pos.getRow()), cell * 0.66, cell * 0.66, 0, 2.2,
                seedOf(pos) + 7);
        loop.setStrokeWidth(cell * 0.1);
        selectionMarks.add(loop);
        getChildren().add(loop);
        drawOn(loop, 260);
    }

    /** Removes all target loops. */
    public void clearSelection() {
        getChildren().removeAll(selectionMarks);
        selectionMarks.clear();
    }

    /** Draws one long red loop around the winning stones. */
    public void showWinLine(List<Position> line) {
        if (line.isEmpty()) {
            return;
        }
        getChildren().remove(lastMoveMark);
        Position first = line.get(0);
        Position last = line.get(line.size() - 1);
        double x1 = xOf(first.getCol());
        double y1 = yOf(first.getRow());
        double x2 = xOf(last.getCol());
        double y2 = yOf(last.getRow());
        double length = Math.hypot(x2 - x1, y2 - y1);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        Path loop = penLoop((x1 + x2) / 2, (y1 + y2) / 2, length / 2 + cell * 0.62, cell * 0.6, angle, 6,
                seedOf(first));
        loop.setStrokeWidth(cell * 0.11);
        getChildren().add(loop);
        drawOn(loop, 700);
    }

    /**
     * Builds a hand-drawn loop around (cx, cy). rx and ry are the half width
     * and half height before turning by angle (radians). roundness 2 gives an
     * oval and larger values a rounder rectangle. The loop goes a little past
     * its start, like a pen circle, and wobbles slightly; seed keeps the wobble
     * the same each time for the same point.
     */
    private Path penLoop(double cx, double cy, double rx, double ry, double angle, double roundness, long seed) {
        Random random = new Random(seed);
        int count = 16;
        double start = -Math.PI * 0.75 + random.nextDouble() * 0.4;
        double sweep = Math.PI * 2 + 0.55;
        double[] xs = new double[count + 1];
        double[] ys = new double[count + 1];
        for (int i = 0; i <= count; i++) {
            double t = start + sweep * i / count;
            double grow = 1 + 0.08 * i / count + (random.nextDouble() - 0.5) * 0.05;
            double c = Math.cos(t);
            double s = Math.sin(t);
            // A "superellipse": larger roundness pushes the curve towards the corners.
            double px = rx * grow * Math.signum(c) * Math.pow(Math.abs(c), 2 / roundness);
            double py = ry * grow * Math.signum(s) * Math.pow(Math.abs(s), 2 / roundness);
            xs[i] = cx + px * Math.cos(angle) - py * Math.sin(angle);
            ys[i] = cy + px * Math.sin(angle) + py * Math.cos(angle);
        }
        Path path = smoothPath(xs, ys);
        path.setStrokeWidth(cell * 0.085);
        return path;
    }

    /** Builds one slightly curved red pen stroke from (x1, y1) to (x2, y2). */
    private Path penStroke(double x1, double y1, double x2, double y2) {
        double bend = cell * 0.05;
        double[] xs = {x1, (x1 + x2) / 2 + bend, x2};
        double[] ys = {y1, (y1 + y2) / 2 - bend, y2};
        Path path = smoothPath(xs, ys);
        path.setStrokeWidth(cell * 0.085);
        return path;
    }

    /** Joins the points with smooth curves (Catmull-Rom curves turned into Bezier curves). */
    private Path smoothPath(double[] xs, double[] ys) {
        Path path = new Path(new MoveTo(xs[0], ys[0]));
        int last = xs.length - 1;
        for (int i = 0; i < last; i++) {
            int before = Math.max(i - 1, 0);
            int after = Math.min(i + 2, last);
            double c1x = xs[i] + (xs[i + 1] - xs[before]) / 6;
            double c1y = ys[i] + (ys[i + 1] - ys[before]) / 6;
            double c2x = xs[i + 1] - (xs[after] - xs[i]) / 6;
            double c2y = ys[i + 1] - (ys[after] - ys[i]) / 6;
            path.getElements().add(new CubicCurveTo(c1x, c1y, c2x, c2y, xs[i + 1], ys[i + 1]));
        }
        path.setStroke(Color.web(Theme.RED));
        path.setFill(Color.TRANSPARENT);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setMouseTransparent(true);
        return path;
    }

    /**
     * Makes a path draw itself from start to end. The stroke is dashed with one
     * dash as long as the path, and the dash slides into place.
     */
    private void drawOn(Path path, int millis) {
        double length = pathLength(path);
        path.getStrokeDashArray().setAll(length, length);
        path.setStrokeDashOffset(length);
        Timeline draw = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(path.strokeDashOffsetProperty(), 0, EASE_OUT)));
        draw.play();
    }

    /** Estimates a path's length by adding the straight distances between its points. */
    private double pathLength(Path path) {
        double length = 0;
        double x = 0;
        double y = 0;
        for (Object element : path.getElements()) {
            if (element instanceof MoveTo) {
                x = ((MoveTo) element).getX();
                y = ((MoveTo) element).getY();
            } else if (element instanceof CubicCurveTo) {
                CubicCurveTo curve = (CubicCurveTo) element;
                length += Math.hypot(curve.getX() - x, curve.getY() - y);
                x = curve.getX();
                y = curve.getY();
            }
        }
        return length * 1.08 + 4;                        // curves are a little longer than straight lines
    }

    /** Returns a number made from a point, so each point gets its own wobble. */
    private long seedOf(Position pos) {
        return pos.getRow() * 31L + pos.getCol();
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
