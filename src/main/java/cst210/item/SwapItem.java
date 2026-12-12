package cst210.item;

import cst210.logic.GameController;
import cst210.model.Board;
import cst210.model.Position;
import cst210.model.Stone;

/**
 * Swap: one of your stones and one of the opponent's stones change places.
 * The player clicks the item, then one of their own stones, then an
 * opponent stone. A swap can complete a line, so GameController checks
 * for a win afterwards.
 */
public class SwapItem extends Item {

    /** Creates a Swap item. */
    public SwapItem() {
        super("Swap", "Swap one of your stones with one of your opponent's stones.");
    }

    /** Swap can be used if both players have at least one stone on the board. */
    @Override
    public boolean canUse(GameController game) {
        Board board = game.getBoard();
        return board.count(game.getCurrentPlayer().getColor()) > 0
                && board.count(game.getOpponent().getColor()) > 0;
    }

    /**
     * Exchanges the two stones. They have different colours, so swapping
     * their places is the same as swapping their colours.
     */
    @Override
    public boolean apply(GameController game, Position[] targets) {
        if (targets.length != 2 || !isValidTarget(game, 0, targets[0])
                || !isValidTarget(game, 1, targets[1])) {
            return false;
        }
        Board board = game.getBoard();
        Stone mine = board.get(targets[0]);
        Stone theirs = board.get(targets[1]);
        board.place(targets[0], theirs);
        board.place(targets[1], mine);
        return true;
    }

    /** Swap needs two targets: your stone first, then an opponent stone. */
    @Override
    public int getTargetCount() {
        return 2;
    }

    /** The first click must be your own stone and the second an opponent stone. */
    @Override
    public boolean isValidTarget(GameController game, int step, Position pos) {
        Stone needed;
        if (step == 0) {
            needed = game.getCurrentPlayer().getColor();
        } else {
            needed = game.getOpponent().getColor();
        }
        return game.getBoard().get(pos) == needed;
    }

    /** Tells the player what to click for each step. */
    @Override
    public String getTargetHint(int step) {
        if (step == 0) {
            return "Click one of YOUR stones";
        }
        return "Now click an OPPONENT stone";
    }

    /** Two arrows pointing opposite ways. */
    @Override
    public String getIcon() {
        return "M8 3 L4 7 L8 11 M4 7 L20 7 M16 21 L20 17 L16 13 M20 17 L4 17";
    }

    /** Ink black. */
    @Override
    public String getColor() {
        return "#141414";
    }
}
