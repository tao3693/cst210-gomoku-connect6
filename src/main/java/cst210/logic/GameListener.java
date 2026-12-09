package cst210.logic;

import cst210.item.Item;
import cst210.model.Player;

/**
 * The methods GameController calls to tell the screen that something
 * happened. GameView implements this interface, so GameController can
 * update the screen without knowing anything about JavaFX.
 */
public interface GameListener {

    /** Stones were added to or removed from the board. */
    void onBoardChanged();

    /** The turn passed to the other player, or the stones left in this turn changed. */
    void onTurnChanged();

    /** The game ended. winner is null when the game is a draw. */
    void onGameOver(Player winner);

    /** A player used an item successfully. */
    void onItemUsed(Player user, Item item);

    /** A player received a new item at the end of their turn. */
    void onItemReceived(Player player, Item item);

    /** A frozen player's turn was skipped. */
    void onTurnSkipped(Player player);
}
