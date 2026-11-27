package org.brlnsreb.core.minigame.match.game;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.data.PlayerGameData;
import org.brlnsreb.utils.Cooldowns;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.powernukkitx.Server;
import org.powernukkitx.event.entity.EntityDamageEvent;
import org.powernukkitx.item.Item;
import org.powernukkitx.level.Location;
import org.powernukkitx.utils.Config;

public abstract class GameExpand extends Game {

    private static long assistMs;
    private static int assistExp;
    private static int assistCoins;

    private final Map<UUID, Integer> killsInSeries = new ConcurrentHashMap<>();
    private static final Object KILLING_SERIES_KEY = new Object();
    private static long killingSeriesMs;
    private static int killingSeriesPerKillExp;
    private static int godlikeSeriesBaseExp;
    private static int godlikeSeriesPerKillExp;

    protected final MatchExpand match;

    public GameExpand(MatchExpand match, String mapId, TimeOfDay time, Weather weather) {
        super(match, mapId, time, weather);
        this.match = match;

        Config globalConfig = Configs.getGlobalConfig();
        final String PATH = "match.game.kills.";

        assistMs                    = 1000 * globalConfig.getInt(PATH + "valid-assist-seconds");
        assistExp                   = globalConfig.getInt(PATH + "exp.assist");
        assistCoins                 = globalConfig.getInt(PATH + "coins.assist");
        
        killingSeriesMs             = 1000 * globalConfig.getInt(PATH + "valid-killing-series-seconds");
        killingSeriesPerKillExp     = globalConfig.getInt(PATH + "exp.killing-series-per-kill");
        godlikeSeriesBaseExp        = globalConfig.getInt(PATH + "exp.godlike-series-base");
        godlikeSeriesPerKillExp     = globalConfig.getInt(PATH + "exp.godlike-series-per-kill");
    }

    public abstract boolean onDeath(EntityDamageEvent event, CustomPlayer victim, CustomPlayer killer);   //return true = tp to end lobby
    public abstract void afterDeath(EntityDamageEvent event, Location deathLoc, CustomPlayer victim, CustomPlayer killer);

    protected void dropItemsOnDeath(CustomPlayer victim, Location deathLoc) {
        for (Item item : victim.getDrops(Item.AIR)) {
            deathLoc.level.dropItem(deathLoc, item, null, true, 10);
        }
    }

    public void addPossibleAssist(CustomPlayer hitPlayer, CustomPlayer damager) {
        Cooldowns.add(hitPlayer.getUUID(), damager.getUUID(), assistMs);
    }

    protected void checkAssistsAfterDeath(CustomPlayer victim, CustomPlayer killer) {
        UUID victimUuid = victim.getUUID();
        UUID killerUuid = (killer != null) ? killer.getUUID() : null;
        Map<Object, Long> timers = Cooldowns.getCooldownsOn(victimUuid);
        if (timers == null) return;

        ArrayList<UUID> candidates = null;
        for (Object obj : timers.keySet()) {
            if (obj instanceof UUID damagerUuid && damagerUuid != killerUuid) {
                if (candidates == null) candidates = new ArrayList<>();
                candidates.add(damagerUuid);
            }
        }
        if (candidates == null) return;
        
        Config globalMessages = Configs.getGlobalMessages();

        for (UUID damagerUuid : candidates) {
            if (Cooldowns.check(victimUuid, damagerUuid)) {
                PlayerGameData gameData = getGameData(damagerUuid);
                if (gameData == null) continue;

                gameData.addExp(assistExp);
                gameData.addCoins(assistCoins);

                Server.getInstance().getPlayer(damagerUuid).ifPresent(
                    damager -> msgUtil.sendMessagePrefix(
                        damager,
                        YamlUtil.getStr("match.game.kills.assist", globalMessages),
                        new Object[] { victim.data.name, assistCoins, assistExp }
                    )
                );
            }
        }
    }

    protected void checkAndIncreaseKillingSeries(CustomPlayer killer) {
        UUID uuid = killer.getUUID();

        if (Cooldowns.check(uuid, KILLING_SERIES_KEY)) {
            Integer kills = killsInSeries.get(uuid) + 1;
            killsInSeries.put(uuid, kills);

            int exp = (kills < 10)
                ? (killingSeriesPerKillExp * kills)
                : (godlikeSeriesBaseExp + godlikeSeriesPerKillExp * (kills - 10));

            killer.data.addExp(exp);
            
            String messagePath = "match.game.kills." 
                + ((kills < 10) ? (kills + "-kill") : "10-plus-kill");

            msgUtil.sendMessagePrefix(
                killer, 
                YamlUtil.getStr(messagePath, Configs.getGlobalMessages()),
                (kills < 10) ? (new Integer[] { exp }) : (new Integer[] { kills, exp })
            );

        } else {
            killsInSeries.put(uuid, 1);
        }

        Cooldowns.add(uuid, KILLING_SERIES_KEY, killingSeriesMs);
    }

    public MatchExpand getMatch() { return (MatchExpand) match; }
    
}
