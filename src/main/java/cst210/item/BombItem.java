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

    /** A jagged blast, the shape of an explosion. */
    @Override
    public String getIcon() {
        return "M12 1.5 L13.8 7.6 L19.4 4.6 L16.4 10.2 L22.5 12 L16.4 13.8 L19.4 19.4 L13.8 16.4"
                + " L12 22.5 L10.2 16.4 L4.6 19.4 L7.6 13.8 L1.5 12 L7.6 10.2 L4.6 4.6 L10.2 7.6 Z";
    }

    /** Ink black. */
    @Override
    public String getColor() {
        return "#141414";
    }
}
