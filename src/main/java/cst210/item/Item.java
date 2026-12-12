package cst210.item;

import cst210.logic.GameController;
import cst210.model.Position;

/**
 * The parent class of the four power-up items used in Item Mode.
 *
 * Every item has a name and a description. Each subclass overrides
 * canUse() to say when it can be used and apply() to do its effect.
 * Items that need the player to click stones (Bomb, Swap) also override
 * getTargetCount() and isValidTarget(). GameController and ItemBar only
 * use the Item type, so they never need to know which item they hold.
 */
public abstract class Item {

    private final String name;
    private final String description;

    /** Called by the subclass constructors to set the name and description. */
    protected Item(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /** Returns true if the item would have an effect right now. */
    public abstract boolean canUse(GameController game);

    /**
     * Does the item's effect. targets holds the points the player clicked
     * (empty for items without targets). Returns false if nothing changed.
     */
    public abstract boolean apply(GameController game, Position[] targets);

    /**
     * Returns the item's icon as SVG path data on a 24 x 24 grid.
     * The view draws it as lines, so the item itself needs no JavaFX.
     */
    public abstract String getIcon();

    /** Returns the item's colour as a hex string such as "#D4231B", used for its icon and effects. */
    public abstract String getColor();

    /**
     * Returns how many board points the player must click to use this item.
     * Most items need none, so the default is 0.
     */
    public int getTargetCount() {
        return 0;
    }

    /** Returns true if the player has to click points on the board. */
    public boolean needsTarget() {
        return getTargetCount() > 0;
    }

    /**
     * Checks one clicked point while the player is choosing targets.
     * step is 0 for the first click and 1 for the second. Items without
     * targets never accept a point.
     */
    public boolean isValidTarget(GameController game, int step, Position pos) {
        return false;
    }

    /** Returns the instruction shown while the player chooses target number step. */
    public String getTargetHint(int step) {
        return "";
    }

    /** Returns the item's name, such as "Bomb". */
    public String getName() {
        return name;
    }

    /** Returns one sentence explaining the item, shown in the rules page. */
    public String getDescription() {
        return description;
    }

    /** Returns the item's name. */
    @Override
    public String toString() {
        return name;
    }
}
