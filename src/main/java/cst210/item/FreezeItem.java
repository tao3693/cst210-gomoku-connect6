package cst210.item;

import cst210.logic.GameController;
import cst210.model.Position;

/**
 * Freeze: the opponent skips their next turn.
 * It cannot be used on an opponent who is already frozen.
 */
public class FreezeItem extends Item {

    /** Creates a Freeze item. */
    public FreezeItem() {
        super("Freeze", "Your opponent skips their next turn.");
    }

    /** Freeze can be used if the opponent is not frozen already. */
    @Override
    public boolean canUse(GameController game) {
        return !game.getOpponent().isFrozen();
    }

    /** Marks the opponent as frozen; GameController skips their next turn. */
    @Override
    public boolean apply(GameController game, Position[] targets) {
        if (!canUse(game)) {
            return false;
        }
        game.getOpponent().setFrozen(true);
        return true;
    }

    /** A snowflake. */
    @Override
    public String getIcon() {
        return "❄"; // Unicode "snowflake"
    }

    /** Light blue. */
    @Override
    public String getColor() {
        return "#3498db";
    }
}
