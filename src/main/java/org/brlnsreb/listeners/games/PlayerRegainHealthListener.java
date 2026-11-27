package org.brlnsreb.listeners.games;

import org.brlnsreb.core.player.CustomPlayer;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.entity.EntityRegainHealthEvent;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class PlayerRegainHealthListener implements Listener {
    
    @EventHandler 
    public void onRegainHealth(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof CustomPlayer player && player.isPlaying()) {
            player.matchCurrent.getListenerAccess().onRegainHealth(player);
        }
    }

}
