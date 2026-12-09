package cst210.item;

import cst210.logic.GameController;
import cst210.logic.TurnRecord;
import cst210.model.Position;

/**
 * Undo: takes back every stone the opponent placed in their last turn
 * (one stone in Gomoku, up to two in Connect6).
 * It cannot be used if the opponent placed nothing last turn, for example
 * because they were frozen.
 */
public class UndoItem extends Item {

    /** Creates an Undo item. */
    public UndoItem() {
        super("Undo", "Take back all stones your opponent placed in their last turn.");
    }

    /**
     * Undo can be used if the opponent's last turn still has at least one
     * stone on the board. A stone may already be gone because of a Bomb or Swap.
     */
    @Override
    public boolean canUse(GameController game) {
        TurnRecord last = game.getLastTurn();
        if (last == null || last.isSkipped()) {
            return false;
        }
        for (Position pos : last.getPlaced()) {
            if (game.getBoard().get(pos) == last.getColor()) {
                return true;
            }
        }
        return false;
    }

    /** Asks the controller to remove the opponent's last turn. */
    @Override
    public boolean apply(GameController game, Position[] targets) {
        if (!canUse(game)) {
            return false;
        }
        game.undoLastTurn();
        return true;
    }

    /** An arrow turning back. */
    @Override
    public String getIcon() {
        return "↶"; // Unicode "anticlockwise top semicircle arrow"
    }

    /** Purple. */
    @Override
    public String getColor() {
        return "#8e44ad";
    }
}
