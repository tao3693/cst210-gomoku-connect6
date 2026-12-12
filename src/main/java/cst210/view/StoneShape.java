package cst210.view;

import cst210.model.Stone;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * A stone drawn on the screen. It is a Circle that knows how to colour
 * itself as a black or white stone, printed flat like a stone in a
 * newspaper game diagram. It is used on the board, in the side panel and
 * on the menu.
 */
public class StoneShape extends Circle {

    private Stone color;

    /** Creates a stone of the given colour and radius. */
    public StoneShape(Stone color, double radius) {
        super(radius);
        setColor(color);
    }

    /** Paints the stone black or white (used again when a Swap changes its colour). */
    public void setColor(Stone color) {
        this.color = color;
        if (color == Stone.WHITE) {
            setFill(Color.web(Theme.WHITE));
        } else {
            setFill(Color.web(Theme.INK));
        }
        setStroke(Color.web(Theme.INK));             // a white stone needs an ink outline
        setStrokeWidth(Math.max(1.2, getRadius() * 0.08));
    }

    /** Returns the colour this stone is showing. */
    public Stone getColor() {
        return color;
    }
}
