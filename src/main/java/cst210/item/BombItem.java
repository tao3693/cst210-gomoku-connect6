package cst210.item;

import cst210.logic.GameController;
import cst210.model.Position;

/**
 * Bomb: removes one of the opponent's stones.
 * The player clicks the item, then clicks the opponent stone to destroy.
 */
public class BombItem extends Item {

    /** Creates a Bomb item. */
    public BombItem() {
        super("Bomb", "Remove one of your opponent's stones.");
    }

    /** Bomb can be used if the opponent has at least one stone on the board. */
    @Override
    public boolean canUse(GameController game) {
        return game.getBoard().count(game.getOpponent().getColor()) > 0;
    }

    /** Removes the chosen opponent stone. */
    @Override
    public boolean apply(GameController game, Position[] targets) {
        if (targets.length != 1 || !isValidTarget(game, 0, targets[0])) {
            return false;
        }
        game.getBoard().remove(targets[0]);
        return true;
    }

    /** Bomb needs one target. */
    @Override
    public int getTargetCount() {
        return 1;
    }

    /** The target must be an opponent stone, not an empty point or your own stone. */
    @Override
    public boolean isValidTarget(GameController game, int step, Position pos) {
        return game.getBoard().get(pos) == game.getOpponent().getColor();
    }

    /** Tells the player what to click. */
    @Override
    public String getTargetHint(int step) {
        return "Click an opponent stone to blow it up";
    }

    /** A star shape. */
    @Override
    public String getIcon() {
        return "✹"; // Unicode "twelve pointed star"
    }

    /** Red. */
    @Override
    public String getColor() {
        return "#e74c3c";
    }
}
