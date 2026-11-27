package org.brlnsreb.listeners.games;

import org.brlnsreb.core.levels.LevelManager;
import org.brlnsreb.core.maps.GameMapLevel;
import org.brlnsreb.core.maps.MapLevel;
import org.brlnsreb.core.player.CustomPlayer;
import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.level.ChunkTickEvent;
import org.powernukkitx.event.player.PlayerPreChunkRequestEvent;
import org.powernukkitx.plugin.annotation.EventListener;

@EventListener
public class BorderChunkListener implements Listener {

    @EventHandler
    public void onPreChunkRequest(PlayerPreChunkRequestEvent event) {
        if (event.isForced()) return;
        
        CustomPlayer player = (CustomPlayer) event.getPlayer();
        if (player.matchCurrent == null) return;
        if (!player.isPlaying() && !player.isGameSpectator()) return;

        GameMapLevel map = player.matchCurrent.getGame().getMap();
        if (map.areBorderChunksVisible()) return;
        
        int cx = event.getChunkX();
        int cz = event.getChunkZ();
        if (map.maxChunkX + 1 < cx || map.maxChunkZ + 1 < cz || map.minChunkX - 1 > cx || map.minChunkZ - 1 > cz) {
            event.setCancelled();
        }
    }

    @EventHandler 
    public void onChunkTick(ChunkTickEvent event) {
        MapLevel map = LevelManager.getMapLevel(event.getLevel());
        if (!(map instanceof GameMapLevel gameMap)) return;

        int cx = event.getChunk().getX();
        int cz = event.getChunk().getZ();
        if (gameMap.maxChunkX < cx || gameMap.maxChunkZ < cz 
            || gameMap.minChunkX > cx || gameMap.minChunkZ  > cz) {
            event.setCancelled();
        }
    }

}
