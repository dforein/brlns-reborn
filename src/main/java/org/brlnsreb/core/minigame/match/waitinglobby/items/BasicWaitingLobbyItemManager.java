package org.brlnsreb.core.minigame.match.waitinglobby.items;

import org.powernukkitx.Player;
import org.powernukkitx.utils.Config;

public class BasicWaitingLobbyItemManager extends WaitingLobbyItemManager {

    public BasicWaitingLobbyItemManager(Config config) {
        super(config);
    }

    public void giveItemsWaitingPlayers(Player player) {
        giveRulesBook(player);
    }

    public void giveItemsCountdown(Player player) {
        giveRulesBook(player);
        giveGamePoll(player);
    }

    public void giveItemsCountdownShortened(Player player) {
        giveRulesBook(player);
    }
    

    public void giveRulesBook(Player player) {
        giveItem(player, 1, createRulesBook());
    }
    
}
