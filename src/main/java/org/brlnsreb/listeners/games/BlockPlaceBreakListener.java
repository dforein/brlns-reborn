package org.brlnsreb.listeners.games;

import org.brlnsreb.core.maps.GameMapLevel;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.CustomPlayer.InteractMode;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.block.BlockBreakEvent;
import org.powernukkitx.event.block.BlockPlaceEvent;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class BlockPlaceBreakListener implements Listener {
    
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();
        if (!player.isPlaying()) {
            event.setCancelled();
            return;
        }
        
        switch (player.matchCurrent.state()) {
            case WAITING_LOBBY, LOBBY_COUNTDOWN -> event.setCancelled();
            default -> {
                GameMapLevel map = player.matchCurrent.getGame().getMap();
                double bx = event.getBlock().x;
                double bz = event.getBlock().z;
                if (map.max.x < bx || map.max.z < bz || map.min.x > bx || map.min.z > bz) {
                    event.setCancelled();
                    return;
                }

                if (map.max.y <= event.getBlock().y) {
                    event.setCancelled();
                    return;
                }

                if (player.interactMode == InteractMode.NO_BREAKING_BLOCKS) {
                    CustomPlayer.putPlacedBlock(event.getBlock());
                }
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getPlayer() == null) return;
        CustomPlayer player = (CustomPlayer) event.getPlayer();

        switch (player.interactMode) {
            case FULL -> {}
            case NO_BREAKING_BLOCKS -> {
                if (!CustomPlayer.playerBlocks.containsKey(player.level.getId()) 
                    || !CustomPlayer.playerBlocks.get(player.level.getId()).contains(event.getBlock().asBlockVector3())) {
                    event.setCancelled();
                }
            }
            default -> event.setCancelled();
        }

        if (event.isCancelled()) return;
        if (player.matchCurrent == null) return;
        player.matchCurrent.getListenerAccess().onBlockBreak(player, event);
        /*if (event.getBlock() instanceof BlockChest chest) {
            FakeInventory inventory = ItemManager.getChestInventory(chest);
            if (inventory == null) return;
            
            for (Player p : inventory.getViewers()) {
                p.removeWindow(inventory);
            }
            for (Item item : inventory.getContents().values()) {
                chest.level.dropItem(chest, item, null, true, 40);
            }
        }*///CHEST2
    }

}
