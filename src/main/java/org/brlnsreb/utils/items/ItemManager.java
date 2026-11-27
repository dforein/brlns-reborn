package org.brlnsreb.utils.items;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.brlnsreb.utils.config.YamlUtil;
import org.powernukkitx.Player;
import org.powernukkitx.inventory.HumanInventory;
import org.powernukkitx.inventory.fake.FakeInventory;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.enchantment.Enchantment;
import org.powernukkitx.math.Vector3;
import org.powernukkitx.nbt.tag.CompoundTag;
import org.powernukkitx.utils.Config;
import org.powernukkitx.utils.TextFormat;

public class ItemManager {

    public static final String SPECIAL_ITEMS_COOLDOWN_KEY = "specialitems";
    public static final long SPECIAL_ITEMS_COOLDOWN_MS = 50;
    
    public static final int INDEX_HELMET = HumanInventory.ARMORS_INDEX + 0;
    public static final int INDEX_CHESTPLATE = HumanInventory.ARMORS_INDEX + 1;
    public static final int INDEX_LEGGINGS = HumanInventory.ARMORS_INDEX + 2;
    public static final int INDEX_BOOTS = HumanInventory.ARMORS_INDEX + 3;

    protected static final Map<Integer, Map<Vector3, FakeInventory>> chestMap = new ConcurrentHashMap<>();

    protected Config config;

    public ItemManager(Config config) {
        this.config = config;
    }

    protected String getStr(String path) {
        return YamlUtil.getStr(path, this.config);
    }

    public static void giveItem(Player player, int slot, Item item) {
        player.getInventory().setItem(slot, item);
    }

    public static void giveItem(Player player, int slot, String itemId, String itemName) {
        //give player an item (with name)
        Item item = buildItem(itemId, itemName);
        player.getInventory().setItem(slot, item);
    }

    public static void giveItem(Player player, int slot, String itemId, String itemName, String tag) {
        //give player an item (with name)
        Item item = buildItem(itemId, itemName, tag);
        player.getInventory().setItem(slot, item);
    }

    public static void giveItem(Player player, int slot, String itemId, String itemName, boolean unbreakable) {
        //give player an item (with name + unbreakable)
        Item item = buildItem(itemId, itemName, unbreakable);
        player.getInventory().setItem(slot, item);
    }

    public static void giveItem(Player player, int slot, String itemId, String itemName, int enchantmentId, int enchantmentLevel) {
        //give player an item (with name + enchantment)
        Item item = buildItem(itemId, itemName, enchantmentId, enchantmentLevel);
        player.getInventory().setItem(slot, item);
    }

    public static void giveItem(Player player, int slot, String itemId, String itemName, int enchantmentId, int enchantmentLevel, boolean unbreakable) {
        //give player an item (with name + enchantment + unbreakable)
        Item item = buildItem(itemId, itemName, enchantmentId, enchantmentLevel, unbreakable);
        player.getInventory().setItem(slot, item);
    }

    //custom giveItem with name + enchantment + other, using buildItem to prepare an item object

    public static Item buildItem(String itemId, String itemName) {
        Item item = Item.get(itemId);
        item.setCustomName(TextFormat.colorize(itemName));

        return item;
    }

    public static Item buildItem(String itemId, String itemName, String data) {
        Item item = buildItem(itemId, itemName);
        CompoundTag nbt = item.getNbt();
        if (nbt == null) nbt = new CompoundTag();
        nbt.putCompound("blr", (new CompoundTag()).putString("data", data));
        item.setNbt(nbt);

        return item;
    }

    public static Item buildItem(String itemId, String itemName, boolean unbreakable) {
        Item item = buildItem(itemId, itemName);
        if (unbreakable) makeUnbreakable(item);

        return item;
    }

    public static Item buildItem(String itemId, String itemName, int enchantmentId, int enchantmentLevel) {
        Item item = buildItem(itemId, itemName);
        item.addEnchantment(Enchantment.get(enchantmentId).setLevel(enchantmentLevel));

        return item;
    }

    public static Item buildItem(String itemId, String itemName, int enchantmentId, int enchantmentLevel, boolean unbreakable) {
        Item item = buildItem(itemId, itemName, enchantmentId, enchantmentLevel);
        if (unbreakable) makeUnbreakable(item);

        return item;
    }

    public static void makeUnbreakable(Item item) {
        CompoundTag tag = item.getNbt();
        tag.putByte("Unbreakable", 1);
        item.setNbt(tag);
    }


    /*//chests

    public static FakeInventory getChestInventory(BlockChest chest) {
        Map<Vector3, FakeInventory> chests = chestMap.get(chest.level.getId());
        if (chests == null) return null;
        return chests.get(chest.getVector3());
    }

    public static FakeInventory getOrCreateChestInventory(int levelId, Vector3 pos) {
        Map<Vector3, FakeInventory> chests = chestMap.get(levelId);
        if (chests == null) {
            chests = new ConcurrentHashMap<>();
            chestMap.put(levelId, chests);
        }

        FakeInventory inventory = chests.get(pos);
        if (inventory == null) {
            inventory = new FakeInventory(FakeInventoryType.CHEST);
            inventory.setTitle("BrokenLens Chest");
            chests.put(pos, inventory);
        }

        return inventory;
    }

    public static void onChestBreak(BlockChest chest) {
        Map<Vector3, FakeInventory> chests = chestMap.get(chest.level.getId());
        if (chests == null) return;
        chests.remove(chest.getVector3());
    }

    public static void onLevelUnload(Level level) {
        chestMap.remove(level.getId());
    }*/ //CHEST2
    
}