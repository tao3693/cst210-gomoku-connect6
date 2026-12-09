package cst210.mode;

/**
 * Gomoku (Five in a Row): 15 x 15 board, one stone per turn,
 * five or more in a row wins.
 */
public class GomokuMode extends GameMode {

    /** Creates the Gomoku rules. */
    public GomokuMode() {
        super("Gomoku", 15, 5);
    }

    /** In Gomoku every turn is one stone. */
    @Override
    public int stonesForTurn(int turnNumber) {
        return 1;
    }

    /** Returns the Gomoku rule summary. */
    @Override
    public String getDescription() {
        return "15 x 15 board, 1 stone per turn, 5 in a row wins";
    }
}
