package org.brlnsreb.listeners.general;

import org.powernukkitx.block.Block;
import org.powernukkitx.block.BlockButton;
import org.powernukkitx.block.BlockCake;
import org.powernukkitx.block.BlockCandleCake;
import org.powernukkitx.block.BlockChest;
import org.powernukkitx.block.BlockDoor;
import org.powernukkitx.block.BlockFarmland;
import org.powernukkitx.block.BlockFenceGate;
import org.powernukkitx.block.BlockLever;
import org.powernukkitx.block.BlockPressurePlateBase;
import org.powernukkitx.block.BlockTrapdoor;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.block.ItemFrameUseEvent;
import org.powernukkitx.event.player.PlayerInteractEvent;
import org.powernukkitx.event.player.PlayerInteractEvent.Action;
import org.powernukkitx.item.Item;
import org.powernukkitx.event.player.PlayerBucketEmptyEvent;
import org.powernukkitx.event.player.PlayerBucketFillEvent;
import org.powernukkitx.event.player.PlayerInteractEntityEvent;
import org.powernukkitx.plugin.annotation.EventListener;
import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.lobby.entities.NPCEntity;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerStateType;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.core.player.CustomPlayer.InteractMode;
import org.brlnsreb.mainhub.items.MainLobbyItemManager;

import static org.powernukkitx.block.property.CommonBlockProperties.BITE_COUNTER;

@EventListener
public class PlayerInteractListener implements Listener {

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();
        Item item = event.getItem();
        boolean isRightClick = switch(event.getAction()) {
            case RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK, RIGHT_HOLD_BLOCK -> true;
            default -> false;
        };

        if (player.interactMode == InteractMode.FULL || player.interactMode == InteractMode.NO_BREAKING_BLOCKS) {
            if (isRightClick) {
                if (event.getBlock() instanceof BlockChest chest) {
                    if (player.matchCurrent.getListenerAccess().onChestOpening(player, chest)) {     //TODO add setCancelled if false
                        /*BlockEntityChest chestBlockEntity = chest.getOrCreateBlockEntity();
                        if (chestBlockEntity != null) {
                            player.addWindow(chestBlockEntity.getInventory());
                        }
                        event.setCancelled();*/
                        //player.addWindow(ItemManager.getOrCreateChestInventory(chest.level.getId(), chest.getVector3()));
                        //event.setCancelled(); //CHEST2
                    } else if (checkSpecialItemInteraction(player, item)) {
                        event.setCancelled();
                    }
                } else if (checkSpecialItemInteraction(player, item)) {
                    event.setCancelled();
                }
            } else if (player.interactMode == InteractMode.FULL && event.getAction() == Action.LEFT_CLICK_BLOCK) {
                player.matchCurrent.getListenerAccess().onBlockBreakStart(player, event.getBlock());
            }
            return;
        }
        if (player.interactMode == InteractMode.NOTHING) {
            if (isRightClick) checkSpecialItemInteraction(player, item);
            event.setCancelled();
            return;
        }

        if (isRightClick && checkSpecialItemInteraction(player, item)) {
            event.setCancelled();
            return;
        }

        Block block = event.getBlock();
        if (block == null) return;

        if (block instanceof BlockDoor
            || block instanceof BlockFenceGate
            || block instanceof BlockTrapdoor
            || block instanceof BlockButton
            || block instanceof BlockLever
        ) return;

        if (block instanceof BlockCake cake) {
            if (player.state == PlayerStateType.LOBBY) {
                if (cake.getBiteCount() >= BITE_COUNTER.getMax()) {
                    BrlnsReb.getScheduler().scheduleTask(
                        () -> cake.level.setBlock(cake, Block.get(Block.CAKE), true)
                    );
                }
            }
            PlayerUtils.scheduleFoodReset(player);
            return;
        }

        if (block instanceof BlockCandleCake) {
            event.setCancelled();
            PlayerUtils.scheduleFoodReset(player);
            return;
        }

        switch (event.getAction()) {
            case PHYSICAL -> {
                if (block instanceof BlockFarmland 
                    || block instanceof BlockPressurePlateBase) {
                    event.setCancelled();
                }
            }

            default -> event.setCancelled();
        }
    }

    private boolean checkSpecialItemInteraction(CustomPlayer player, Item item) {
        if (item == null) return false;

        if (player.state == PlayerStateType.LOBBY) {
            return MainLobbyItemManager.instance.onSpecialItemUse(player, item);
        }

        if (player.matchCurrent != null) {
            return player.matchCurrent.onSpecialItemUse(player, item);
        }

        return false;
    }

    @EventHandler
    public void onInteractEntity(PlayerInteractEntityEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();

        if (player.interactMode == InteractMode.FULL) return;
        if (event.getEntity() instanceof NPCEntity) return;

        event.setCancelled();
    }

    @EventHandler
    public void onInteractItemFrame(ItemFrameUseEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();

        if (player != null && player.interactMode != InteractMode.FULL) {
            event.setCancelled();
        }
    }

    @EventHandler
    public void onInteractBucketFill(PlayerBucketFillEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();

        if (player.interactMode != InteractMode.FULL) {
            event.setCancelled();
        }
    }

    @EventHandler
    public void onInteractBucketEmpty(PlayerBucketEmptyEvent event) {
        CustomPlayer player = (CustomPlayer) event.getPlayer();

        if (player.interactMode != InteractMode.FULL) {
            event.setCancelled();
        }
    }

}