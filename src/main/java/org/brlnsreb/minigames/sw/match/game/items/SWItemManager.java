/*package org.brlnsreb.minigames.sw.match.game.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.minigames.sw.match.game.SWGame;
import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.block.Block;
import org.powernukkitx.item.Item;
import org.powernukkitx.math.Vector3;

public class SWItemManager extends ItemManager {

    public static final String PATH = "game.items.";
    
    public final SWGame game;

    public SWItemManager(SWGame game) {
        super(game.getConfig());
        
        this.game = game;
    }

    public void giveBasicKit(CustomPlayer player) {
        giveItem(player, 0, SW_ITEMS.get(Item.WOODEN_SWORD).getItem(true));
        giveItem(player, 1, SW_ITEMS.get(Item.MELON_SLICE).getItem(true));
        giveItem(player, INDEX_HELMET, SW_ITEMS.get(Item.LEATHER_HELMET).getItem(true));
        giveItem(player, INDEX_CHESTPLATE, SW_ITEMS.get(Item.LEATHER_CHESTPLATE).getItem(true));
        giveItem(player, INDEX_LEGGINGS, SW_ITEMS.get(Item.LEATHER_LEGGINGS).getItem(true));
        giveItem(player, INDEX_BOOTS, SW_ITEMS.get(Item.LEATHER_BOOTS).getItem(true));
    }

    public void createAndFillChest(int levelId, Vector3 pos) {
        double p;

        ArrayList<Integer> indexes = new ArrayList<>();
        int size = getOrCreateChestInventory(levelId, pos).getSize();
        for (int i = 0; i < size; i++) {
            indexes.add(i);
        }
        Collections.shuffle(indexes);

        p = ThreadLocalRandom.current().nextDouble();
        int remainingSlots = (p < 0.6) ? 8 : ((p < 0.8) ? 9 : (p < 0.95 ? 7 : 6));

        //blocks
        p = ThreadLocalRandom.current().nextDouble();
        int blockSlots = (p < 0.8) ? 2 : 3;
        remainingSlots -= blockSlots;
        for (int i = 0; i < blockSlots; i++) {
            SWItem.addItem(levelId, pos, indexes, BLOCKS);
        }

        //food
        int foodSlots = ThreadLocalRandom.current().nextInt(1, Math.min(4, remainingSlots) + 1);
        remainingSlots -= foodSlots;
        for (int i = 0; i < foodSlots; i++) {
            SWItem.addItem(levelId, pos, indexes, FOOD);
        }

        //others
        for (int i = 0; i < remainingSlots; i++) {
            int type = ThreadLocalRandom.current().nextInt(1, 4);
            switch (type) {
                case 1 -> {
                    //tool
                    p = ThreadLocalRandom.current().nextDouble();
                    SWItem.addItem(levelId, pos, indexes, 
                        (p < 0.9) ? COMMON_TOOLS : DIAMOND_TOOLS
                    );
                }

                case 2 -> {
                    //armor
                    p = ThreadLocalRandom.current().nextDouble();
                    SWItem.addItem(levelId, pos, indexes, 
                        (p < 0.28) ?                        LEATHER_ARMOR :
                        (p < 0.25 + 0.28) ?                 CHAINMAIL_ARMOR :
                        (p < 0.27 + 0.25 + 0.28) ?          GOLDEN_ARMOR :
                        (p < 0.15 + 0.27 + 0.25 + 0.28) ?   IRON_ARMOR :
                                                            DIAMOND_ARMOR
                    );
                }

                case 3 -> SWItem.addItem(levelId, pos, indexes, MISC);     //misc
            }
        }
    }

    private static class SWItem {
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

        public static void addItem(int levelId, Vector3 pos, ArrayList<Integer> randomIndexes, List<SWItem> itemGroup) {
            getOrCreateChestInventory(levelId, pos).setItem(
                randomIndexes.removeLast(), 
                getRandomItem(itemGroup)
            );
        }

        public static Item getRandomItem(List<SWItem> itemList) {
            return itemList.get(
                ThreadLocalRandom.current().nextInt(0, itemList.size())
            ).getItem();
        }

        public Item getItem() { return getItem(false); }
        public Item getItem(boolean unitary) {
            Item item = Item.get(itemId).setCustomName(name);
            if (!unitary && maxCount != 1) {
                item.count = (minCount == maxCount) 
                    ? maxCount
                    : ThreadLocalRandom.current().nextInt(minCount, maxCount + 1);
            }

            switch (item.getId()) {
                case Item.WOODEN_AXE, Item.STONE_AXE, 
                    Item.IRON_AXE, Item.DIAMOND_AXE -> item.setDamage(item.getDamage() + 2);
                default -> {}
            }
            
            return item;
        }
    }

    private static final List<SWItem> BLOCKS = List.of(
        new SWItem(Item.DIRT, 8, 16),
        new SWItem(Block.COBBLESTONE, 8, 16)
    );

    private static final List<SWItem> FOOD = List.of(
        new SWItem(Item.GOLDEN_APPLE),
        new SWItem(Item.GOLDEN_CARROT),
        new SWItem(Item.COOKED_MUTTON),
        new SWItem(Item.COOKED_PORKCHOP),
        new SWItem(Item.COOKED_SALMON),
        new SWItem(Item.COOKED_BEEF),
        new SWItem(Item.BAKED_POTATO),
        new SWItem(Block.BEETROOT),
        new SWItem(Item.BEETROOT_SOUP),
        new SWItem(Item.BREAD),
        new SWItem(Item.CARROT),
        new SWItem(Item.COOKED_CHICKEN),
        new SWItem(Item.COOKED_COD),
        new SWItem(Item.COOKED_RABBIT),
        new SWItem(Item.MUSHROOM_STEW),
        new SWItem(Item.RABBIT_STEW),
        new SWItem(Item.SUSPICIOUS_STEW),
        new SWItem(Item.APPLE),
        new SWItem(Item.CHORUS_FRUIT),
        new SWItem(Item.MELON_SLICE),
        new SWItem(Item.POISONOUS_POTATO),
        new SWItem(Item.PUMPKIN_PIE),
        new SWItem(Item.BEEF),
        new SWItem(Item.CHICKEN),
        new SWItem(Item.MUTTON),
        new SWItem(Item.PORKCHOP),
        new SWItem(Item.SWEET_BERRIES),
        new SWItem(Item.COOKIE),
        new SWItem(Item.PUFFERFISH),
        new SWItem(Item.COD),
        new SWItem(Item.SALMON),
        new SWItem(Item.ROTTEN_FLESH)
    );

    private static final List<SWItem> COMMON_TOOLS = List.of(
        new SWItem(Item.WOODEN_SWORD),
        new SWItem(Item.WOODEN_AXE),
        new SWItem(Item.WOODEN_PICKAXE),
        new SWItem(Item.WOODEN_SHOVEL),
        new SWItem(Item.STONE_SWORD),
        new SWItem(Item.STONE_AXE),
        new SWItem(Item.STONE_PICKAXE),
        new SWItem(Item.STONE_SHOVEL),
        new SWItem(Item.GOLDEN_SWORD),
        new SWItem(Item.GOLDEN_AXE),
        new SWItem(Item.GOLDEN_PICKAXE),
        new SWItem(Item.GOLDEN_SHOVEL),
        new SWItem(Item.IRON_SWORD),
        new SWItem(Item.IRON_AXE),
        new SWItem(Item.IRON_PICKAXE),
        new SWItem(Item.IRON_SHOVEL),
        new SWItem(Item.BOW)
    );

    private static final List<SWItem> DIAMOND_TOOLS = List.of(
        new SWItem(Item.DIAMOND_SWORD),
        new SWItem(Item.DIAMOND_AXE),
        new SWItem(Item.DIAMOND_PICKAXE),
        new SWItem(Item.DIAMOND_SHOVEL)
    );

    private static final List<SWItem> LEATHER_ARMOR = List.of(
        new SWItem(Item.LEATHER_HELMET),
        new SWItem(Item.LEATHER_CHESTPLATE, "Leather Tunic"),
        new SWItem(Item.LEATHER_LEGGINGS),
        new SWItem(Item.LEATHER_BOOTS)
    );

    private static final List<SWItem> CHAINMAIL_ARMOR = List.of(
        new SWItem(Item.CHAINMAIL_HELMET),
        new SWItem(Item.CHAINMAIL_CHESTPLATE),
        new SWItem(Item.CHAINMAIL_LEGGINGS),
        new SWItem(Item.CHAINMAIL_BOOTS)
    );

    private static final List<SWItem> GOLDEN_ARMOR = List.of(
        new SWItem(Item.GOLDEN_HELMET),
        new SWItem(Item.GOLDEN_CHESTPLATE),
        new SWItem(Item.GOLDEN_LEGGINGS),
        new SWItem(Item.GOLDEN_BOOTS)
    );

    private static final List<SWItem> IRON_ARMOR = List.of(
        new SWItem(Item.IRON_HELMET),
        new SWItem(Item.IRON_CHESTPLATE),
        new SWItem(Item.IRON_LEGGINGS),
        new SWItem(Item.IRON_BOOTS)
    );

    private static final List<SWItem> DIAMOND_ARMOR = List.of(
        new SWItem(Item.DIAMOND_HELMET),
        new SWItem(Item.DIAMOND_CHESTPLATE),
        new SWItem(Item.DIAMOND_LEGGINGS),
        new SWItem(Item.DIAMOND_BOOTS)
    );

    private static final List<SWItem> MISC = List.of(
        new SWItem(Item.FEATHER),
        new SWItem(Item.STRING),
        new SWItem(Item.REDSTONE),
        new SWItem(Item.IRON_INGOT),
        new SWItem(Item.GOLD_INGOT),
        new SWItem(Item.COAL),
        new SWItem(Item.STICK),
        new SWItem(Item.FLINT_AND_STEEL),
        new SWItem(Item.FLINT),
        new SWItem(Item.INK_SAC),
        new SWItem(Item.MILK_BUCKET),
        new SWItem(Item.COCOA_BEANS),
        new SWItem(Block.TORCH, 3),
        new SWItem(Item.GUNPOWDER),
        new SWItem(Item.QUARTZ, 5),
        new SWItem(Block.TORCH, 3),
        new SWItem(Block.REDSTONE_TORCH, 3)
    );

    private static final Map<String, SWItem> SW_ITEMS = new HashMap<>();
    static {
        registerItems(BLOCKS);
        registerItems(FOOD);
        registerItems(COMMON_TOOLS);
        registerItems(DIAMOND_TOOLS);
        registerItems(LEATHER_ARMOR);
        registerItems(CHAINMAIL_ARMOR);
        registerItems(GOLDEN_ARMOR);
        registerItems(IRON_ARMOR);
        registerItems(DIAMOND_ARMOR);
        registerItems(MISC);
    }

    private static void registerItems(List<SWItem> itemList) {
        for (SWItem item : itemList) {
            SW_ITEMS.put(item.itemId, item);
        }
    }

}
*///CHEST2

package org.brlnsreb.minigames.sw.match.game.items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.minigames.sw.match.game.SWGame;
import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.block.Block;
import org.powernukkitx.blockentity.BlockEntityChest;
import org.powernukkitx.item.Item;

public class SWItemManager extends ItemManager {

    public static final String PATH = "game.items.";

    public SWItemManager(SWGame game) {
        super(game.getConfig());
    }

    public static void giveBasicKit(CustomPlayer player) {
        giveItem(player, 0, SW_ITEMS.get(Item.WOODEN_SWORD).getItem(true));
        giveItem(player, 1, SW_ITEMS.get(Item.MELON_SLICE).getItem(true));
        giveItem(player, INDEX_HELMET, SW_ITEMS.get(Item.LEATHER_HELMET).getItem(true));
        giveItem(player, INDEX_CHESTPLATE, SW_ITEMS.get(Item.LEATHER_CHESTPLATE).getItem(true));
        giveItem(player, INDEX_LEGGINGS, SW_ITEMS.get(Item.LEATHER_LEGGINGS).getItem(true));
        giveItem(player, INDEX_BOOTS, SW_ITEMS.get(Item.LEATHER_BOOTS).getItem(true));
    }

    public static void fillChest(BlockEntityChest chest) {
        double p;
        chest.setInventoryTitle("BrokenLens Chest");

        ArrayList<Integer> indexes = new ArrayList<>();
        for (int i = 0; i < chest.getInventory().getSize(); i++) {
            indexes.add(i);
        }
        Collections.shuffle(indexes);

        p = ThreadLocalRandom.current().nextDouble();
        int remainingSlots = (p < 0.6) ? 8 : ((p < 0.8) ? 9 : (p < 0.95 ? 7 : 6));

        //blocks
        p = ThreadLocalRandom.current().nextDouble();
        int blockSlots = (p < 0.8) ? 2 : 3;
        remainingSlots -= blockSlots;
        for (int i = 0; i < blockSlots; i++) {
            SWItem.addItem(chest, indexes, BLOCKS);
        }

        //food
        int foodSlots = ThreadLocalRandom.current().nextInt(1, Math.min(4, remainingSlots) + 1);
        remainingSlots -= foodSlots;
        for (int i = 0; i < foodSlots; i++) {
            SWItem.addItem(chest, indexes, FOOD);
        }

        //others
        for (int i = 0; i < remainingSlots; i++) {
            int type = ThreadLocalRandom.current().nextInt(1, 4);
            switch (type) {
                case 1 -> {
                    //tool
                    p = ThreadLocalRandom.current().nextDouble();
                    SWItem.addItem(chest, indexes, 
                        (p < 0.9) ? COMMON_TOOLS : DIAMOND_TOOLS
                    );
                }

                case 2 -> {
                    //armor
                    p = ThreadLocalRandom.current().nextDouble();
                    SWItem.addItem(chest, indexes, 
                        (p < 0.28) ?                        LEATHER_ARMOR :
                        (p < 0.25 + 0.28) ?                 CHAINMAIL_ARMOR :
                        (p < 0.27 + 0.25 + 0.28) ?          GOLDEN_ARMOR :
                        (p < 0.15 + 0.27 + 0.25 + 0.28) ?   IRON_ARMOR :
                                                            DIAMOND_ARMOR
                    );
                }

                case 3 -> SWItem.addItem(chest, indexes, MISC);     //misc
            }
        }
    }

    public static void onCoalOreBreak(Block block) {
        block.level.dropItem(block.add(0.5, 0.5, 0.5), SWItem.getRandomItem(FOOD));
    }

    public static void onGoldOreBreak(Block block) {
        Item item = SWItem.getRandomItemMultiSource(
            LEATHER_ARMOR, 
            GOLDEN_ARMOR, 
            CHAINMAIL_ARMOR, 
            IRON_ARMOR, 
            DIAMOND_ARMOR
        );
        block.level.dropItem(block.add(0.5, 0.5, 0.5), item);
    }

    public static void onIronOreBreak(Block block) {
        Item item = SWItem.getRandomItemMultiSource(
            BLOCKS,
            FOOD,
            COMMON_TOOLS, 
            DIAMOND_TOOLS,
            LEATHER_ARMOR, 
            GOLDEN_ARMOR, 
            CHAINMAIL_ARMOR, 
            IRON_ARMOR, 
            DIAMOND_ARMOR,
            MISC
        );
        block.level.dropItem(block.add(0.5, 0.5, 0.5), item);
    }

    public static void onDiamondOreBreak(Block block) {
        Item item = SWItem.getRandomItemMultiSource(
            DIAMOND_ARMOR, 
            DIAMOND_TOOLS
        );
        block.level.dropItem(block.add(0.5, 0.5, 0.5), item);
    }

    public static void onLapisOreBreak(Block block) {
        Item item = SWItem.getRandomItemMultiSource(
            COMMON_TOOLS, 
            DIAMOND_TOOLS
        );
        block.level.dropItem(block.add(0.5, 0.5, 0.5), item);
    }

    private static final List<SWItem> BLOCKS = List.of(
        new SWItem(Item.DIRT, 8, 16),
        new SWItem(Block.COBBLESTONE, 8, 16)
    );

    private static final List<SWItem> FOOD = List.of(
        new SWItem(Item.MELON_SLICE),
        new SWItem(Item.GOLDEN_CARROT),
        new SWItem(Item.COOKED_MUTTON),
        new SWItem(Item.COOKED_PORKCHOP),
        new SWItem(Item.COOKED_SALMON),
        new SWItem(Item.COOKED_BEEF),
        new SWItem(Item.BAKED_POTATO),
        new SWItem(Block.BEETROOT),
        new SWItem(Item.BEETROOT_SOUP),
        new SWItem(Item.BREAD),
        new SWItem(Item.CARROT),
        new SWItem(Item.COOKED_CHICKEN),
        new SWItem(Item.COOKED_COD),
        new SWItem(Item.COOKED_RABBIT),
        new SWItem(Item.MUSHROOM_STEW),
        new SWItem(Item.RABBIT_STEW),
        new SWItem(Item.SUSPICIOUS_STEW),
        new SWItem(Item.APPLE),
        new SWItem(Item.CHORUS_FRUIT),
        new SWItem(Item.GOLDEN_APPLE),
        new SWItem(Item.POISONOUS_POTATO),
        new SWItem(Item.PUMPKIN_PIE),
        new SWItem(Item.BEEF),
        new SWItem(Item.CHICKEN),
        new SWItem(Item.MUTTON),
        new SWItem(Item.PORKCHOP),
        new SWItem(Item.SWEET_BERRIES),
        new SWItem(Item.COOKIE),
        new SWItem(Item.PUFFERFISH),
        new SWItem(Item.COD),
        new SWItem(Item.SALMON),
        new SWItem(Item.ROTTEN_FLESH)
    );

    private static final List<SWItem> COMMON_TOOLS = List.of(
        new SWItem(Item.WOODEN_SWORD),
        new SWItem(Item.WOODEN_AXE),
        new SWItem(Item.WOODEN_PICKAXE),
        new SWItem(Item.WOODEN_SHOVEL),
        new SWItem(Item.STONE_SWORD),
        new SWItem(Item.STONE_AXE),
        new SWItem(Item.STONE_PICKAXE),
        new SWItem(Item.STONE_SHOVEL),
        new SWItem(Item.GOLDEN_SWORD),
        new SWItem(Item.GOLDEN_AXE),
        new SWItem(Item.GOLDEN_PICKAXE),
        new SWItem(Item.GOLDEN_SHOVEL),
        new SWItem(Item.IRON_SWORD),
        new SWItem(Item.IRON_AXE),
        new SWItem(Item.IRON_PICKAXE),
        new SWItem(Item.IRON_SHOVEL),
        new SWItem(Item.BOW)
    );

    private static final List<SWItem> DIAMOND_TOOLS = List.of(
        new SWItem(Item.DIAMOND_SWORD),
        new SWItem(Item.DIAMOND_AXE),
        new SWItem(Item.DIAMOND_PICKAXE),
        new SWItem(Item.DIAMOND_SHOVEL)
    );

    private static final List<SWItem> LEATHER_ARMOR = List.of(
        new SWItem(Item.LEATHER_HELMET),
        new SWItem(Item.LEATHER_CHESTPLATE, "Leather Tunic"),
        new SWItem(Item.LEATHER_LEGGINGS),
        new SWItem(Item.LEATHER_BOOTS)
    );

    private static final List<SWItem> CHAINMAIL_ARMOR = List.of(
        new SWItem(Item.CHAINMAIL_HELMET),
        new SWItem(Item.CHAINMAIL_CHESTPLATE),
        new SWItem(Item.CHAINMAIL_LEGGINGS),
        new SWItem(Item.CHAINMAIL_BOOTS)
    );

    private static final List<SWItem> GOLDEN_ARMOR = List.of(
        new SWItem(Item.GOLDEN_HELMET),
        new SWItem(Item.GOLDEN_CHESTPLATE),
        new SWItem(Item.GOLDEN_LEGGINGS),
        new SWItem(Item.GOLDEN_BOOTS)
    );

    private static final List<SWItem> IRON_ARMOR = List.of(
        new SWItem(Item.IRON_HELMET),
        new SWItem(Item.IRON_CHESTPLATE),
        new SWItem(Item.IRON_LEGGINGS),
        new SWItem(Item.IRON_BOOTS)
    );

    private static final List<SWItem> DIAMOND_ARMOR = List.of(
        new SWItem(Item.DIAMOND_HELMET),
        new SWItem(Item.DIAMOND_CHESTPLATE),
        new SWItem(Item.DIAMOND_LEGGINGS),
        new SWItem(Item.DIAMOND_BOOTS)
    );

    private static final List<SWItem> MISC = List.of(
        new SWItem(Item.FEATHER),
        new SWItem(Item.STRING),
        new SWItem(Item.REDSTONE),
        new SWItem(Item.IRON_INGOT),
        new SWItem(Item.GOLD_INGOT),
        new SWItem(Item.COAL),
        new SWItem(Item.STICK),
        new SWItem(Item.FLINT_AND_STEEL),
        new SWItem(Item.FLINT),
        new SWItem(Item.INK_SAC),
        new SWItem(Item.MILK_BUCKET),
        new SWItem(Item.COCOA_BEANS),
        new SWItem(Block.TORCH, 3),
        new SWItem(Item.GUNPOWDER),
        new SWItem(Item.QUARTZ, 5),
        new SWItem(Block.TORCH, 3),
        new SWItem(Block.REDSTONE_TORCH, 3)
    );

    private static final Map<String, SWItem> SW_ITEMS = new HashMap<>();
    static {
        registerItems(BLOCKS);
        registerItems(FOOD);
        registerItems(COMMON_TOOLS);
        registerItems(DIAMOND_TOOLS);
        registerItems(LEATHER_ARMOR);
        registerItems(CHAINMAIL_ARMOR);
        registerItems(GOLDEN_ARMOR);
        registerItems(IRON_ARMOR);
        registerItems(DIAMOND_ARMOR);
        registerItems(MISC);
    }

    private static void registerItems(List<SWItem> itemList) {
        for (SWItem item : itemList) {
            SW_ITEMS.put(item.itemId, item);
        }
    }

}