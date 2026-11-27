package org.brlnsreb.minigames.sw.match.game.systems;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.messages.ChatMsgs;
import org.powernukkitx.Player;
import org.powernukkitx.Server;
import org.powernukkitx.blockentity.BlockEntity;
import org.powernukkitx.blockentity.BlockEntityChest;
import org.powernukkitx.level.Level;
import org.powernukkitx.level.format.IChunk;
import org.powernukkitx.math.Vector3;
import org.powernukkitx.utils.Config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

public class ChestMapper {

    private static final File mapsFolder = new File(BrlnsReb.instance.getDataFolder(), "sw/maps");
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Set<Vector3>> mapCache = new ConcurrentHashMap<>();

    static {
        if (!mapsFolder.exists()) mapsFolder.mkdirs();
    }

    public static Set<Vector3> loadOrGet(String mapId) {
        if (!mapCache.containsKey(mapId)) {
            loadFromJson(mapId);
        }

        return mapCache.get(mapId);
    }

    public static void scanMapAndSave(Player player, String mapId) {
        String path = "maps." + mapId + ".";
        Config config = Configs.getConfig("sw/maps.yml");

        Level level = Server.getInstance().getLevelByName(config.getString(path + "world"));
        Vector3 min = YamlUtil.parseVector3(config.getString(path + "min"));
        Vector3 max = YamlUtil.parseVector3(config.getString(path + "max"));
        int minChunkX = min.getFloorX() >> 4;
        int minChunkZ = min.getFloorZ() >> 4;
        int maxChunkX = max.getFloorX() >> 4;
        int maxChunkZ = max.getFloorZ() >> 4;

        Set<Vector3> chests = ConcurrentHashMap.newKeySet();

        player.sendMessage("§eScanning "+mapId+" from min to max coordinates to find chests...");

        for (int cx = minChunkX; cx <= maxChunkX; cx++) {
        for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
            if (!level.isChunkLoaded(cx, cz)) {
                level.loadChunk(cx, cz);
            }

            IChunk chunk = level.getChunk(cx, cz);
            if (chunk == null || chunk.getBlockEntities() == null) {
                player.sendMessage(ChatMsgs.ERROR_PFX + "Detected an invalid or unloaded chunk, cannot proceed with map scan.");
                return;
            }

            for (BlockEntity be : chunk.getBlockEntities().values()) {
                if (be instanceof BlockEntityChest chest) {
                    chests.add(chest.getVector3());
                }
            }
        }}

        mapCache.put(mapId, chests);
        saveToJson(mapId);

        player.sendMessage(ChatMsgs.SUCCESS_PFX + "Map scanned successfully! "+ chests.size() +" chest positions saved.");
    }

    private static void saveToJson(String mapId) {
        Set<Vector3> chests = mapCache.get(mapId);
        if (chests.isEmpty()) return;

        try (FileWriter writer = new FileWriter(new File(mapsFolder, mapId + ".json"))) {
            Map<String, Object> data = new HashMap<>();
            data.put("map_id", mapId);
            data.put("chest_count", chests.size());
            data.put("valid_chests", chests);
            
            gson.toJson(data, writer);
        } catch (IOException e) {
            BrlnsReb.logger.error("Failed to save map: " + mapId, e);
        }
    }
    
    private static boolean loadFromJson(String mapId) {
        File file = new File(mapsFolder, mapId + ".json");
        if (!file.exists()) return false;
        
        try (FileReader reader = new FileReader(file)) {
            Map<String, Object> data = gson.fromJson(reader, new TypeToken<Map<String, Object>>(){}.getType());
            
            List<Map<String, Double>> rawChests = (List<Map<String, Double>>) data.get("valid_chests");
            Set<Vector3> chests = ConcurrentHashMap.newKeySet();
            
            for (Map<String, Double> coords : rawChests) {
                chests.add(new Vector3(
                    coords.get("x"),
                    coords.get("y"),
                    coords.get("z")
                ));
            }
            
            mapCache.put(mapId, chests);
            return true;
            
        } catch (IOException e) {
            BrlnsReb.logger.error("Failed to load map: " + mapId, e);
            return false;
        } catch (NullPointerException e) {
            BrlnsReb.logger.error("Failed to load map: " + mapId, e);
            return false;
        }
    }
    
}
