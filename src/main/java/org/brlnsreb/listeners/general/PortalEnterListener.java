package org.brlnsreb.listeners.general;

import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.entity.EntityPortalEnterEvent;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class PortalEnterListener implements Listener {

    @EventHandler
    public void onPortalEnter(EntityPortalEnterEvent event) {
        event.setCancelled();
    }
    
}