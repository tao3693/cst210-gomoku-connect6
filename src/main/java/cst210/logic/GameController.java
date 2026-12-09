package cst210.logic;

import cst210.item.Item;
import cst210.item.ItemFactory;
import cst210.mode.GameMode;
import cst210.model.Board;
import cst210.model.Player;
import cst210.model.Position;
import cst210.model.Stone;

import java.util.ArrayList;
import java.util.List;

/**
 * Runs one round of the game: it owns the board and both players, keeps
 * track of whose turn it is, places stones, applies items and decides who
 * wins.
 *
 * GameView calls placeStone() and useItem() when the player clicks. After
 * every change the controller calls a method of its GameListener so the
 * screen can redraw. This class does not use JavaFX at all.
 */
public class GameController {

    private static final int ITEM_INTERVAL = 2;   // one new item every 2 turns a player completes

    private final Board board;
    private final GameMode mode;
    private final Player black = new Player("Black", Stone.BLACK);
    private final Player white = new Player("White", Stone.WHITE);
    private final boolean itemsEnabled;
    private final GameListener listener;
    private final List<TurnRecord> history = new ArrayList<>();   // finished turns, newest last

    private Player current;                // whose turn it is
    private int turnNumber;                // counts both players' turns, starts at 1
    private int stonesLeft;                // stones the current player still has to place
    private int stonesPlaced;              // stones already placed in this turn
    private boolean itemUsedThisTurn;
    private TurnRecord currentTurn;        // the turn being played now
    private Position lastPlaced;           // newest stone, marked with a red dot

    private boolean gameOver;
    private Player winner;                 // null while playing or after a draw
    private List<Position> winLine = new ArrayList<>();

    /** Starts a new round. Black moves first. */
    public GameController(GameMode mode, boolean itemsEnabled, GameListener listener) {
        this.mode = mode;
        this.itemsEnabled = itemsEnabled;
        this.listener = listener;
        board = new Board(mode.getBoardSize());

        current = black;
        turnNumber = 1;
        stonesLeft = mode.stonesForTurn(turnNumber);
        currentTurn = new TurnRecord(Stone.BLACK, false);
    }

    /**
     * Places a stone for the current player. Called when the board is clicked.
     * After the stone is placed we check for a win, then for a full board,
     * then whether the turn is over. Returns false if the move is not allowed.
     */
    public boolean placeStone(Position pos) {
        if (gameOver || !board.isInside(pos.getRow(), pos.getCol()) || !board.isEmpty(pos)) {
            return false;
        }
        board.place(pos, current.getColor());
        currentTurn.addPlaced(pos);
        lastPlaced = pos;
        stonesPlaced++;
        stonesLeft--;
        listener.onBoardChanged();

        // Every stone is checked, so in Connect6 the first of two stones can already win.
        List<Position> line = WinChecker.findWinLine(board, pos, mode.getWinLength());
        if (line.size() > 0) {
            finishGame(current, line);
        } else if (board.isFull()) {
            finishGame(null, new ArrayList<>());     // draw
        } else if (stonesLeft == 0) {
            endTurn();
        } else {
            listener.onTurnChanged();                // same player, one stone left
        }
        return true;
    }

    /**
     * Uses an item from the current player's bag. targets are the points the
     * player clicked (an empty array if the item needs none).
     * Returns false and changes nothing if the item cannot be used now.
     */
    public boolean useItem(Item item, Position[] targets) {
        if (!canUseItem(item) || targets.length != item.getTargetCount()) {
            return false;
        }
        if (!item.apply(this, targets)) {
            return false;
        }
        Player user = current;
        user.removeItem(item);                       // each item can be used once
        itemUsedThisTurn = true;
        listener.onItemUsed(user, item);
        listener.onBoardChanged();
        listener.onTurnChanged();
        checkWinAfterItem(targets);
        return true;
    }

    /**
     * Returns true if the current player may use this item now.
     * Rules: Item Mode is on, the game is not over, no item used yet this
     * turn, no stone placed yet this turn, and the item's own condition.
     * ItemBar uses this to grey out buttons.
     */
    public boolean canUseItem(Item item) {
        return itemsEnabled && !gameOver && !itemUsedThisTurn && stonesPlaced == 0
                && current.hasItem(item) && item.canUse(this);
    }

    /** Returns true if pos is an acceptable target for step 0 or 1 of the item. */
    public boolean isValidItemTarget(Item item, int step, Position pos) {
        return board.isInside(pos.getRow(), pos.getCol()) && item.isValidTarget(this, step, pos);
    }

    /**
     * Returns the newest finished turn, or null at the start of the game.
     * Turns alternate, so this is always the opponent's last turn.
     */
    public TurnRecord getLastTurn() {
        if (history.isEmpty()) {
            return null;
        }
        return history.get(history.size() - 1);
    }

    /**
     * Removes the stones of the newest finished turn (used by the Undo item).
     * A stone is only removed if it still has its owner's colour, because a
     * Bomb or Swap may have changed it since.
     */
    public void undoLastTurn() {
        if (history.isEmpty()) {
            return;
        }
        TurnRecord last = history.remove(history.size() - 1);
        for (Position pos : last.getPlaced()) {
            if (board.get(pos) == last.getColor()) {
                board.remove(pos);
            }
        }
    }

    /** Returns the board. Items change it directly; the screen only reads it. */
    public Board getBoard() {
        return board;
    }

    /** Returns the player whose turn it is. */
    public Player getCurrentPlayer() {
        return current;
    }

    /** Returns the player who is waiting. */
    public Player getOpponent() {
        if (current == black) {
            return white;
        }
        return black;
    }

    /** Returns the Black player. */
    public Player getBlack() {
        return black;
    }

    /** Returns the White player. */
    public Player getWhite() {
        return white;
    }

    /** Returns the rules of this round. */
    public GameMode getMode() {
        return mode;
    }

    /** Returns the turn number (1 = Black's first turn). */
    public int getTurnNumber() {
        return turnNumber;
    }

    /** Returns how many stones the current player still has to place this turn. */
    public int getStonesLeft() {
        return stonesLeft;
    }

    /** Returns how many stones the current player has placed this turn. */
    public int getStonesPlaced() {
        return stonesPlaced;
    }

    /** Returns true if Item Mode is on. */
    public boolean isItemsEnabled() {
        return itemsEnabled;
    }

    /** Returns true if the current player has used an item this turn. */
    public boolean isItemUsedThisTurn() {
        return itemUsedThisTurn;
    }

    /** Returns the newest stone if it is still on the board, otherwise null. */
    public Position getLastPlaced() {
        if (lastPlaced == null || board.isEmpty(lastPlaced)) {
            return null;
        }
        return lastPlaced;
    }

    /** Returns true after a win or a draw. */
    public boolean isGameOver() {
        return gameOver;
    }

    /** Returns the winner, or null while playing or after a draw. */
    public Player getWinner() {
        return winner;
    }

    /** Returns the stones of the winning line (empty if nobody has won). */
    public List<Position> getWinLine() {
        return new ArrayList<>(winLine);
    }

    /**
     * Ends the current turn: counts it, maybe gives an item, saves it in the
     * history and passes the turn on. If the next player is frozen, their
     * turn is skipped straight away.
     */
    private void endTurn() {
        current.addCompletedTurn();
        giveItemIfDue(current);
        history.add(currentTurn);
        startNextTurn();

        if (current.isFrozen()) {
            current.setFrozen(false);                // a freeze lasts one turn only
            history.add(new TurnRecord(current.getColor(), true));
            listener.onTurnSkipped(current);
            startNextTurn();
        }
        listener.onTurnChanged();
    }

    /** Switches to the other player and resets the counters for the new turn. */
    private void startNextTurn() {
        turnNumber++;
        current = getOpponent();
        stonesLeft = mode.stonesForTurn(turnNumber);
        stonesPlaced = 0;
        itemUsedThisTurn = false;
        currentTurn = new TurnRecord(current.getColor(), false);
    }

    /** Gives the player a random item after their 2nd, 4th, 6th... turn, unless the bag is full. */
    private void giveItemIfDue(Player player) {
        if (!itemsEnabled || player.getTurnsCompleted() % ITEM_INTERVAL != 0) {
            return;
        }
        Item item = ItemFactory.randomItem();
        if (player.addItem(item)) {                  // false when the bag is full
            listener.onItemReceived(player, item);
        }
    }

    /**
     * Checks the points an item changed for a new winning line. A Swap can
     * give both players a line at once; the item user is checked first, so
     * in that case the item user wins.
     */
    private void checkWinAfterItem(Position[] changed) {
        Player[] order = {current, getOpponent()};
        for (Player player : order) {
            for (Position pos : changed) {
                if (board.get(pos) == player.getColor()) {
                    List<Position> line = WinChecker.findWinLine(board, pos, mode.getWinLength());
                    if (line.size() > 0) {
                        finishGame(player, line);
                        return;
                    }
                }
            }
        }
    }

    /** Ends the game. theWinner is null for a draw. */
    private void finishGame(Player theWinner, List<Position> line) {
        gameOver = true;
        winner = theWinner;
        winLine = line;
        listener.onGameOver(theWinner);
    }
}
