package cst210.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Creates items. GameController calls randomItem() when a player earns a
 * new item, and RulesView calls allItems() to list every item.
 * When a new item is added to the game, only this class has to change.
 */
public class ItemFactory {

    private static final Random random = new Random();

    /** Returns a new random item. All four items have the same chance. */
    public static Item randomItem() {
        switch (random.nextInt(4)) { // 0, 1, 2 or 3
            case 0:
                return new BombItem();
            case 1:
                return new UndoItem();
            case 2:
                return new FreezeItem();
            default:
                return new SwapItem();
        }
    }

    /** Returns one item of each type, in a fixed order. */
    public static List<Item> allItems() {
        List<Item> list = new ArrayList<>();
        list.add(new BombItem());
        list.add(new UndoItem());
        list.add(new FreezeItem());
        list.add(new SwapItem());
        return list;
    }
}
