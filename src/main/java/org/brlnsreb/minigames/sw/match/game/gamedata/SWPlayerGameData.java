package org.brlnsreb.minigames.sw.match.game.gamedata;

import java.util.EnumMap;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.data.PlayerGameData;
import org.powernukkitx.utils.Config;

public class SWPlayerGameData extends PlayerGameData {

    public enum SWEvent {
        ASSIST, 
        KILL,
        FIRST_KILL,
        KILLING_SPREE, RAMPAGE, DOMINATING, UNSTOPPABLE;

        public final String yamlName;
        
        private SWEvent() {
            this.yamlName = this.toString().toLowerCase().replace("_", "-");
        }
    }

    private static EnumMap<SWEvent, Integer> expPrizes = new EnumMap<>(SWEvent.class);
    private static EnumMap<SWEvent, Integer> coinsPrizes = new EnumMap<>(SWEvent.class);

    private int kills;

    public SWPlayerGameData(CustomPlayer player) {
        super(player);
    }

    public static void retrieveConfigData(Config config) {
        for (SWEvent event : SWEvent.values()) {
            int expPrize = config.getInt("game.exp." + event.yamlName, 0);
            if (expPrize > 0) expPrizes.put(event, expPrize);
            int coinsPrize = config.getInt("game.coins." + event.yamlName, 0);
            if (coinsPrize > 0) coinsPrizes.put(event, coinsPrize);
        }
    }

    public static Integer getExpPrize(SWEvent eventType) {
        return expPrizes.get(eventType);
    }

    public static Integer getCoinsPrize(SWEvent eventType) {
        return coinsPrizes.get(eventType);
    }

    public void addExp(SWEvent eventType) {
        Integer exp = expPrizes.get(eventType);
        if (exp == null) return;
        addExp(exp);
    }

    public void addCoins(SWEvent eventType) {
        Integer coins = coinsPrizes.get(eventType);
        if (coins == null) return;
        addCoins(coins);
    }

    public int incrementAndGetKills() {
        kills++;
        return kills;
    }
    
}