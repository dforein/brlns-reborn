package org.brlnsreb.minigames.sw.match.game.items;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.blockentity.BlockEntityChest;
import org.powernukkitx.item.Item;

public class SWItem {
    public final String itemId;
    public final String name;
    public final int minCount;
    public final int maxCount;

    public SWItem(String itemId) {
        this(itemId, Item.get(itemId).getName(), 1, 1);
    }

    public SWItem(String itemId, String name) {
        this(itemId, name, 1, 1);
    }

    public SWItem(String itemId, int count) {
        this(itemId, Item.get(itemId).getName(), count, count);
    }

    public SWItem(String itemId, int minCount, int maxCount) {
        this(itemId, Item.get(itemId).getName(), minCount, maxCount);
    }

    public SWItem(String itemId, String name, int minCount, int maxCount) {
        this.itemId = itemId;
        this.name = name;
        this.minCount = minCount;
        this.maxCount = maxCount;
    }

    public Item getItem() { return getItem(false); }
    public Item getItem(boolean unitary) {
        Item item = Item.get(itemId).setCustomName(name);
        if (!unitary && maxCount != 1) {
            item.count = (minCount == maxCount) 
                ? maxCount
                : ThreadLocalRandom.current().nextInt(minCount, maxCount + 1);
        }

        if (item.isTool() || item.isArmor() || item.isBow()) {
            ItemManager.makeUnbreakable(item);
        }
        
        return item;
    }

    public static Item getRandomItem(List<SWItem> itemList) {
        return itemList.get(
            ThreadLocalRandom.current().nextInt(0, itemList.size())
        ).getItem();
    }

    @SafeVarargs
    public static Item getRandomItemMultiSource(List<SWItem>... itemLists) {
        int length = 0;
        for (List<SWItem> itemList : itemLists) {
            length += itemList.size();
        }

        int index = ThreadLocalRandom.current().nextInt(0, length);
        Item item = null;
        for (List<SWItem> itemList : itemLists) {
            if (index + 1 > itemList.size()) {
                index -= itemList.size();
            } else {
                item = itemList.get(index).getItem();
                break;
            }
        }
        return item;
    }

    public static void addItem(BlockEntityChest chest, ArrayList<Integer> randomIndexes, List<SWItem> itemGroup) {
        chest.getInventory().setItem(randomIndexes.removeLast(), getRandomItem(itemGroup));
    }

}