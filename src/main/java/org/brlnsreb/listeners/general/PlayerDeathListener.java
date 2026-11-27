package org.brlnsreb.listeners.general;

import org.brlnsreb.core.lobby.Lobby;
import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.player.CustomPlayer;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.entity.EntityDamageByEntityEvent;
import org.powernukkitx.event.player.PlayerDeathEvent;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class PlayerDeathListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        event.setCancelled();

        CustomPlayer victim = (CustomPlayer) event.getEntity();
        switch (victim.state) {
            case PLAYING -> {
                if (victim.matchCurrent instanceof MatchExpand matchExpand) {
                    CustomPlayer killer = null;
                    if (victim.getLastDamageCause() instanceof EntityDamageByEntityEvent e) {
                        if (e.getDamager() instanceof CustomPlayer p) {
                            killer = p;
                        }
                    }
                    matchExpand.onDeath(victim, killer);
                }
            }

            case LOBBY, WAITING_LOBBY, DEATH_LOBBY -> {
                //go back to lobby spawn (in case of void)
                Lobby lobby = victim.getLobby();
                if (lobby != null) {
                    lobby.teleportToSpawn(victim);
                }
            }

            default -> {}
        }
    }
    
}
