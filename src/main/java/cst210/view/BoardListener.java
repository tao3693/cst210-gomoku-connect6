package cst210.view;

import cst210.model.Position;

/**
 * The methods BoardView calls when the mouse is used on the board.
 * GameView implements this interface and decides what each click means.
 * This keeps BoardView simple: it only draws and reports clicks.
 */
public interface BoardListener {

    /** A point on the board was left-clicked. */
    void onCellClicked(Position pos);

    /** The board was right-clicked (cancels choosing an item target). */
    void onRightClick();

    /** Returns true if the mouse preview should be shown at this point. */
    boolean isHoverAllowed(Position pos);
}
