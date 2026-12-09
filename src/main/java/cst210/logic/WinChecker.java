package cst210.logic;

import cst210.model.Board;
import cst210.model.Position;
import cst210.model.Stone;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks whether a stone is part of a winning line.
 *
 * A new line must pass through the stone that was just placed, so only that
 * stone is checked. For each of the four directions we first walk backwards
 * to the start of the run of same-coloured stones, then walk forwards and
 * collect the whole run. The class only has static methods, like Math.
 */
public class WinChecker {

    // The four directions as {row step, column step}.
    // The opposite directions are covered by walking backwards.
    private static final int[][] DIRECTIONS = {
        {0, 1},   // horizontal  -
        {1, 0},   // vertical    |
        {1, 1},   // diagonal    \
        {1, -1}   // diagonal    /
    };

    /** Returns true if the stone at pos is in a line of at least winLength stones. */
    public static boolean isWin(Board board, Position pos, int winLength) {
        return findWinLine(board, pos, winLength).size() > 0;
    }

    /**
     * Returns the stones of the winning line that passes through pos, in
     * order from one end to the other. Returns an empty list if there is no
     * winning line. GameView uses the list to highlight the line.
     */
    public static List<Position> findWinLine(Board board, Position pos, int winLength) {
        Stone color = board.get(pos);
        if (color == Stone.EMPTY) {
            return new ArrayList<>();
        }
        for (int[] dir : DIRECTIONS) {
            List<Position> line = collectLine(board, pos, dir[0], dir[1], color);
            if (line.size() >= winLength) { // 5 or more for Gomoku, 6 or more for Connect6
                return line;
            }
        }
        return new ArrayList<>();
    }

    /** Collects the run of same-coloured stones through pos in one direction. */
    private static List<Position> collectLine(Board board, Position pos,
                                              int rowStep, int colStep, Stone color) {
        // Walk backwards until the next point is not our colour.
        int row = pos.getRow();
        int col = pos.getCol();
        while (board.get(row - rowStep, col - colStep) == color) {
            row -= rowStep;
            col -= colStep;
        }
        // Walk forwards from that start point and collect every stone.
        List<Position> line = new ArrayList<>();
        while (board.get(row, col) == color) { // get() returns EMPTY outside the board, so this stops at the edge
            line.add(new Position(row, col));
            row += rowStep;
            col += colStep;
        }
        return line;
    }
}
