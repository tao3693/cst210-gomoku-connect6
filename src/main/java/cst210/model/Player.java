package cst210.model;

import cst210.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * One of the two players. A player has a name, a stone colour, a bag of
 * items, a frozen flag (set by the Freeze item) and a count of the turns
 * they have played, which decides when they get their next item.
 */
public class Player {

    public static final int MAX_ITEMS = 3;   // the bag can hold at most 3 items

    private final String name;
    private final Stone color;
    private final List<Item> items = new ArrayList<>();
    private boolean frozen;
    private int turnsCompleted;

    /** Creates a player with an empty bag. */
    public Player(String name, Stone color) {
        this.name = name;
        this.color = color;
    }

    /**
     * Adds an item to the bag.
     * Returns false and does nothing if the bag is already full.
     */
    public boolean addItem(Item item) {
        if (isBagFull()) {
            return false;
        }
        items.add(item);
        return true;
    }

    /** Takes an item out of the bag after it has been used. */
    public void removeItem(Item item) {
        items.remove(item);
    }

    /** Returns true if this exact item is in the bag. */
    public boolean hasItem(Item item) {
        return items.contains(item);
    }

    /**
     * Returns a copy of the bag. Changing the copy does not change the real
     * bag, so other classes must use addItem() and removeItem().
     */
    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    /** Returns true if the bag holds MAX_ITEMS items. */
    public boolean isBagFull() {
        return items.size() >= MAX_ITEMS;
    }

    /** Returns true if this player has to skip their next turn. */
    public boolean isFrozen() {
        return frozen;
    }

    /** Sets or clears the frozen flag. */
    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    /** Returns how many turns this player has played (skipped turns do not count). */
    public int getTurnsCompleted() {
        return turnsCompleted;
    }

    /** Called by GameController at the end of each turn this player plays. */
    public void addCompletedTurn() {
        turnsCompleted++;
    }

    /** Returns the player's name, "Black" or "White". */
    public String getName() {
        return name;
    }

    /** Returns the colour of this player's stones. */
    public Stone getColor() {
        return color;
    }

    /** Returns the player's name, so a Player can be printed directly. */
    @Override
    public String toString() {
        return name;
    }
}
