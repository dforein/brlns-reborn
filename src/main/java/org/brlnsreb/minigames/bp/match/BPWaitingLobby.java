package org.brlnsreb.minigames.bp.match;

import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.core.minigame.match.waitinglobby.items.BasicWaitingLobbyItemManager;
import org.brlnsreb.core.minigame.match.waitinglobby.items.WaitingLobbyItemManager;

public class BPWaitingLobby extends WaitingLobby {

    public BPWaitingLobby(Match match) {
        super(match);
    }

    public WaitingLobbyItemManager requireItemManager() {
        return new BasicWaitingLobbyItemManager(config);
    }
    
}
