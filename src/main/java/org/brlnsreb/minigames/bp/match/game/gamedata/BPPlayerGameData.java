package org.brlnsreb.minigames.bp.match.game.gamedata;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.data.PlayerGameData;
import org.powernukkitx.utils.Config;

public class BPPlayerGameData extends PlayerGameData {

    private static int expPerRound;
    private static int coinsPerRound;
    
    public BPPlayerGameData(CustomPlayer player) {
        super(player);
    }

    public static void retrieveConfigData(Config config) {
        expPerRound = config.getInt("game.exp.round", 0);
        coinsPerRound = config.getInt("game.coins.round", 0);
    }

    public void onRoundCompleted() {
        addExp(expPerRound);
        addCoins(coinsPerRound);
    }

}
