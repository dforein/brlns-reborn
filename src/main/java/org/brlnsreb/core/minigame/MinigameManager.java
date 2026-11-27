package org.brlnsreb.core.minigame;

import java.util.ArrayList;
import java.util.List;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.utils.config.Configs;
import org.powernukkitx.utils.Config;

public class MinigameManager {
    
    private static final List<Minigame> minigames = new ArrayList<>();

    public MinigameManager() {
        Config globalConfig = Configs.getGlobalConfig();
        for (MinigameType mgt : MinigameType.values()) {
            if (globalConfig.getBoolean("enabled-minigames." + mgt.nameTag)) {
                mgt.enable();
            }
        }

        for (MinigameType mgt : MinigameType.values()) {
            if (!mgt.isEnabled()) continue;
            try {
                minigames.add(mgt.clazz.getDeclaredConstructor(MinigameType.class).newInstance(mgt));
                BrlnsReb.logger.info("MinigameManager: "+mgt.displayName+" §rinitialized");
            } catch (Exception e) {
                BrlnsReb.logger.error("§cMinigameManager: Minigame initialization failed for "+mgt.displayName+" §r§c:", e);
            }
        }
    }

    public static void forceStop() {
        for (Minigame mg : minigames) {
            for (Match match : new ArrayList<>(mg.getMatches())) {
                match.forceStop(true);
            }
        }
    }

    public static Minigame getMinigame(String gameNameTag) {
        return getMinigame(MinigameType.fromNameTag(gameNameTag));
    }

    public static Minigame getMinigame(MinigameType minigame) {
        for (Minigame mg : minigames) {
            if (mg.mgt.id == minigame.id) return mg;
        }
        return null;
    }

    public static List<Minigame> getMinigames() {
        return minigames;
    }

    public static void onConfigReload() {
        for (Minigame mg : minigames) {
            mg.onConfigReload();
        }
    }

}
