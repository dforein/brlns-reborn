package org.brlnsreb.commands.maintenance.minigames;

import org.powernukkitx.Player;
import org.powernukkitx.block.BlockAir;
import org.powernukkitx.command.Command;
import org.powernukkitx.command.CommandSender;
import org.powernukkitx.level.generator.object.BlockManager;
import org.powernukkitx.utils.TextFormat;

public class EmptyChunk extends Command {

    public EmptyChunk() {
        super("emptychunk");
        setDescription("Empty the chunk you're in");
        setPermission("admin");
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(TextFormat.RED + "No permission!");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(TextFormat.RED + "Only players can use this command!");
            return true;
        }

        int minX = player.getChunkX() << 4;
        int minZ = player.getChunkZ() << 4;
        int maxX = minX + 15;
        int maxZ = minZ + 15;
        int minY = player.level.getMinHeight();
        int maxY = 192;

        BlockManager blockManager = new BlockManager(player.level);

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y < maxY; y++) {
                    blockManager.setBlockStateAt(x, y, z, BlockAir.STATE);
                }
            }
        }

        blockManager.applySubChunkUpdate();
        player.sendMessage("Emptied chunk from ("+minX+", "+minZ+") to ("+maxX+", "+maxZ+")");

        return true;
    }
    
}
