package cst210.model;

/**
 * A point on the board, given by its row and column (both start at 0).
 * A Position cannot be changed after it is created, so it is safe to keep
 * in lists such as the stones placed in one turn.
 */
public class Position {

    private final int row;
    private final int col;

    /** Creates the point at the given row and column. */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Returns the row (0 = top line). */
    public int getRow() {
        return row;
    }

    /** Returns the column (0 = left line). */
    public int getCol() {
        return col;
    }

    /**
     * Returns the board label of this point, for example "H8".
     * The letter I is skipped, as on a real Go board, so it is not mixed up with J.
     */
    @Override
    public String toString() {
        char letter = (char) ('A' + col);
        if (col >= 8) {
            letter++; // skip 'I'
        }
        return letter + "" + (row + 1);
    }
}
