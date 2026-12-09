package cst210.logic;

import cst210.model.Position;
import cst210.model.Stone;

import java.util.ArrayList;
import java.util.List;

/**
 * A record of one finished turn: whose turn it was and where they placed
 * their stones. GameController keeps a list of these as the game history,
 * and the Undo item reads the latest one to know which stones to take back.
 * A turn that was skipped because of Freeze is recorded with no stones.
 */
public class TurnRecord {

    private final Stone color;
    private final List<Position> placed = new ArrayList<>();
    private final boolean skipped;

    /** Creates an empty record for a turn of the given colour. */
    public TurnRecord(Stone color, boolean skipped) {
        this.color = color;
        this.skipped = skipped;
    }

    /** Adds one stone to the record. Only GameController (same package) calls this. */
    void addPlaced(Position pos) {
        placed.add(pos);
    }

    /** Returns the colour of the player who owned this turn. */
    public Stone getColor() {
        return color;
    }

    /** Returns a copy of the list of stones placed in this turn. */
    public List<Position> getPlaced() {
        return new ArrayList<>(placed);
    }

    /** Returns true if the player was frozen and did not play this turn. */
    public boolean isSkipped() {
        return skipped;
    }
}
