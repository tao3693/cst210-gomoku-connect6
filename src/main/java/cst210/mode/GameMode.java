package cst210.mode;

/**
 * The rules that differ between Gomoku and Connect6.
 *
 * The fields every mode has (name, board size, winning length) are stored
 * here once. The rule that really differs, how many stones a player places
 * in a turn, is an abstract method that each subclass overrides.
 * GameController only uses the GameMode type, so it works with either mode.
 */
public abstract class GameMode {

    private final String name;
    private final int boardSize;
    private final int winLength;

    /** Called by the subclass constructors to fill in the common values. */
    protected GameMode(String name, int boardSize, int winLength) {
        this.name = name;
        this.boardSize = boardSize;
        this.winLength = winLength;
    }

    /**
     * Returns how many stones the player must place in this turn.
     * turnNumber counts both players' turns and starts at 1 for Black's first turn.
     */
    public abstract int stonesForTurn(int turnNumber);

    /** Returns a one-line summary of the rules, shown on the menu and in the side panel. */
    public abstract String getDescription();

    /** Returns the name of the mode, "Gomoku" or "Connect6". */
    public String getName() {
        return name;
    }

    /** Returns the number of lines in each direction of the board. */
    public int getBoardSize() {
        return boardSize;
    }

    /** Returns how many stones in a row win (that many or more). */
    public int getWinLength() {
        return winLength;
    }

    /** Returns the name of the mode. */
    @Override
    public String toString() {
        return name;
    }
}
