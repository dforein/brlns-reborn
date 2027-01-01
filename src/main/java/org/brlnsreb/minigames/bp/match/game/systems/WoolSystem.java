package org.brlnsreb.minigames.bp.match.game.systems;

import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.core.maps.RandomSpawnsMap;
import org.brlnsreb.minigames.bp.match.game.BPGame;
import org.powernukkitx.block.Block;
import org.powernukkitx.block.BlockWool;
import org.powernukkitx.item.Item;
import org.powernukkitx.utils.DyeColor;

public class WoolSystem {

    private static final double probability = 0.09;
    private static final int minBlocks = 5;

    private static final DyeColor[] COLORS = {
        DyeColor.BLACK, DyeColor.BLUE, DyeColor.BROWN, DyeColor.CYAN,
        DyeColor.GRAY, DyeColor.GREEN, DyeColor.LIGHT_BLUE, DyeColor.LIGHT_GRAY, 
        DyeColor.LIME, DyeColor.MAGENTA, DyeColor.ORANGE, DyeColor.PINK, 
        DyeColor.PURPLE, DyeColor.RED, DyeColor.WHITE, DyeColor.YELLOW
    };
    private static final HashMap<DyeColor, Block> WOOLS = new HashMap<>();

    private final RandomSpawnsMap map;
    private final int woolY;

    private DyeColor choosen;

    public WoolSystem(BPGame game) {
        this.map = (RandomSpawnsMap) game.getMap();
        this.woolY = (int) map.getSpawns().getFirst().y - 1;

        for (DyeColor color : COLORS) {
            WOOLS.put(color, Item.get(Item.WOOL, color.getWoolData()).getBlock());
        }
    }

    public DyeColor chooseAndSetColor(int rounds) {
        int choosenIndex = ThreadLocalRandom.current().nextInt(0, COLORS.length);
        choosen = COLORS[choosenIndex];
        double roundFactor = Math.exp(-0.1 * (rounds - 1));

        int choosenBlocks = 0;
        for (int x = (int) map.min.x; x <= map.max.x; x++) {
            for (int z = (int) map.min.z; z <= map.max.z; z++) {
                double extraction = ThreadLocalRandom.current().nextDouble();
                Block woolBlock;
                if (extraction <= probability * roundFactor) {
                    woolBlock = WOOLS.get(choosen);
                    choosenBlocks++;
                } else {
                    int i = ThreadLocalRandom.current().nextInt(0, COLORS.length - 1);
                    if (i >= choosenIndex) i++;
                    woolBlock = WOOLS.get(COLORS[i]);
                }

                map.level.setBlock(x, woolY, z, woolBlock, true, false);
            }
        }

        while (choosenBlocks < minBlocks) {
            int x = ThreadLocalRandom.current().nextInt((int) map.min.x, (int) map.max.x);
            int z = ThreadLocalRandom.current().nextInt((int) map.min.z, (int) map.max.z);
            if (map.level.getBlock(x, woolY, z) instanceof BlockWool) continue;

            map.level.setBlock(x, woolY, z, WOOLS.get(choosen), true, false);
            choosenBlocks++;
        }

        return choosen;
    }

    public void removeWool() {
        Block air = Block.get(Block.AIR);
        for (int x = (int) map.min.x; x <= map.max.x; x++) {
            for (int z = (int) map.min.z; z <= map.max.z; z++) {
                if (map.level.getBlock(x, woolY, z) instanceof BlockWool woolBlock
                        && woolBlock.getDyeColor() != choosen) {
                    map.level.setBlock(x, woolY, z, air, true, false); 
                }
            }
        }
    }

    public DyeColor getChoosenColor() { return choosen; }
    
}
