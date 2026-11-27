package org.brlnsreb.minigames.mm.match.game.gamedata;

import java.util.EnumMap;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.data.PlayerGameData;
import org.powernukkitx.utils.Config;

public class MMPlayerGameData extends PlayerGameData {

    public static enum MMEvent {
        GOLD,
        KILL,
        MURDERER_KILLS_SHERIFF,
        SHERIFF_KILLS_MURDERER;

        public final String yamlName;
        
        private MMEvent() {
            this.yamlName = this.toString().toLowerCase().replace("_", "-");
        }
    };

    private static EnumMap<MMEvent, Integer> expPrizes = new EnumMap<>(MMEvent.class);
    private static EnumMap<MMEvent, Integer> coinsPrizes = new EnumMap<>(MMEvent.class);
    public MMRole role = null;

    //innocents
    public int gold = 0;
    private static final int GOLD_SHERIFF = 5;

    //murderer
    public boolean flashUsed = false;

    public MMPlayerGameData(CustomPlayer player) {
        super(player);
    }

    public boolean hasEnoughGoldForSheriff() {
        return gold >= GOLD_SHERIFF;
    }

    public static void retrieveConfigData(Config config) {
        for (MMEvent event : MMEvent.values()) {
            int expPrize = config.getInt("game.exp." + event.yamlName, -1);
            if (expPrize > 0) expPrizes.put(event, expPrize);
            int coinsPrize = config.getInt("game.coins." + event.yamlName, -1);
            if (coinsPrize > 0) coinsPrizes.put(event, coinsPrize);
        }
    }

    public static Integer getExpPrize(MMEvent eventType) {
        return expPrizes.get(eventType);
    }

    public static Integer getCoinsPrize(MMEvent eventType) {
        return coinsPrizes.get(eventType);
    }

    public void addExp(MMEvent eventType) {
        Integer exp = expPrizes.get(eventType);
        if (exp == null) return;
        addExp(exp);
    }

    public void addCoins(MMEvent eventType) {
        Integer coins = coinsPrizes.get(eventType);
        if (coins == null) return;
        addCoins(coins);
    }
    
}
