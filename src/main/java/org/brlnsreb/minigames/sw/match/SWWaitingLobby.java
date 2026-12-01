package org.brlnsreb.minigames.sw.match;

import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.core.minigame.match.waitinglobby.items.BasicWaitingLobbyItemManager;
import org.brlnsreb.core.minigame.match.waitinglobby.items.WaitingLobbyItemManager;

public class SWWaitingLobby extends WaitingLobby {

    public SWWaitingLobby(Match match) {
        super(match);
    }

    protected WaitingLobbyItemManager requireItemManager() {
        return new BasicWaitingLobbyItemManager(config);
    }
    
}