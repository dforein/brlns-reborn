package org.brlnsreb.listeners.maintenance;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.powernukkitx.event.EventHandler;
import org.powernukkitx.event.Listener;
import org.powernukkitx.event.player.PlayerPreChunkRequestEvent;
import org.powernukkitx.level.Level;
import org.powernukkitx.math.Vector3;

public class MaintenanceBorderChunkListener implements Listener {

    private static record MapBorders(int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ) {}
    private static Map<Integer, MapBorders> levelBorders = new ConcurrentHashMap<>();

    public static void addLevel(Level level, Vector3 min, Vector3 max) {
        levelBorders.put(level.getId(), new MapBorders(
            min.getFloorX() >> 4, 
            min.getFloorZ() >> 4, 
            max.getFloorX() >> 4, 
            max.getFloorZ() >> 4
        ));
    }
    
    public static void removeLevel(Level level) {
        levelBorders.remove(level.getId());
    }

    @EventHandler
    public void onPreChunkRequest(PlayerPreChunkRequestEvent event) {
        if (event.isForced()) return;
        
        MapBorders borders = levelBorders.get(event.getPlayer().level.getId());
        if (borders == null) return;
        
        int cx = event.getChunkX();
        int cz = event.getChunkZ();
        if (borders.maxChunkX + 1 < cx || borders.maxChunkZ + 1 < cz 
            || borders.minChunkX - 1 > cx || borders.minChunkZ - 1 > cz) {
            event.setCancelled();
        }
    }
    
}
