package org.brlnsreb.listeners.general;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerUtils;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.player.PlayerFoodLevelChangeEvent;
import org.powernukkitx.event.player.PlayerItemConsumeEvent;
import org.powernukkitx.item.ItemFood;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class PlayerEatListener implements Listener {
    
    @EventHandler
    public void onPlayerFoodLevelChange(PlayerFoodLevelChangeEvent event) {
        event.setFoodLevel(18);
        event.setFoodSaturationLevel(18.0F);
        PlayerUtils.scheduleFoodReset((CustomPlayer) event.getPlayer());
    }

    @EventHandler
    public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
        if (event.getItem() instanceof ItemFood) {
            event.getPlayer().getFoodData().setFood(18, 18.0F);
            event.setCancelled();
        }
    }

}
