package cst210.mode;

/**
 * Connect6 (Six in a Row): 19 x 19 board, six or more in a row wins.
 * Black places one stone in the first turn; after that every turn is two
 * stones. The smaller first move stops Black from having a big head start.
 */
public class Connect6Mode extends GameMode {

    /** Creates the Connect6 rules. */
    public Connect6Mode() {
        super("Connect6", 19, 6);
    }

    /** Turn 1 is one stone, every later turn is two. */
    @Override
    public int stonesForTurn(int turnNumber) {
        if (turnNumber == 1) {
            return 1;
        }
        return 2;
    }

    /** Returns the Connect6 rule summary. */
    @Override
    public String getDescription() {
        return "19 x 19 board, 2 stones per turn, 6 in a row wins";
    }
}
