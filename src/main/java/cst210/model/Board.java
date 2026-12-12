package cst210.model;

/**
 * The game board, stored as a 2D array of stones.
 * The board only remembers where the stones are. It does not know whose
 * turn it is or who has won; GameController and WinChecker decide that.
 */
public class Board {

    private final int size;            // number of lines in each direction
    private final Stone[][] grid;      // grid[row][col]
    private int stoneCount;            // stones on the board, used to detect a full board

    /** Creates an empty board with size x size points. */
    public Board(int size) {
        this.size = size;
        grid = new Stone[size][size];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                grid[row][col] = Stone.EMPTY;
            }
        }
    }

    /**
     * Puts a stone on a point, replacing what was there.
     * Points outside the board are ignored.
     */
    public void place(Position pos, Stone stone) {
        if (!isInside(pos.getRow(), pos.getCol())) {
            return;
        }
        Stone old = grid[pos.getRow()][pos.getCol()];
        if (old == Stone.EMPTY && stone != Stone.EMPTY) {
            stoneCount++;
        } else if (old != Stone.EMPTY && stone == Stone.EMPTY) {
            stoneCount--;
        }
        grid[pos.getRow()][pos.getCol()] = stone;
    }

    /** Removes the stone on a point (used by the Bomb and Undo items). */
    public void remove(Position pos) {
        place(pos, Stone.EMPTY);
    }

    /** Returns the stone on a point, or EMPTY if the point is outside the board. */
    public Stone get(int row, int col) {
        if (!isInside(row, col)) {
            return Stone.EMPTY;
        }
        return grid[row][col];
    }

    /** Same as get(row, col), but takes a Position. */
    public Stone get(Position pos) {
        return get(pos.getRow(), pos.getCol());
    }

    /** Returns true if no stone is on this point. */
    public boolean isEmpty(Position pos) {
        return get(pos) == Stone.EMPTY;
    }

    /** Returns true if the row and column are on the board. */
    public boolean isInside(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    /** Returns true if every point has a stone, which means the game is a draw. */
    public boolean isFull() {
        return stoneCount == size * size;
    }

    /** Counts how many stones of one colour are on the board. */
    public int count(Stone stone) {
        int total = 0;
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col] == stone) {
                    total++;
                }
            }
        }
        return total;
    }

    /** Returns the number of lines in each direction (15 for Gomoku). */
    public int getSize() {
        return size;
    }
}
