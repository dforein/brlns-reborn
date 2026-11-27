package org.brlnsreb.minigames.sw.match;

import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.minigames.sw.match.game.SWGame;
import org.brlnsreb.minigames.sw.match.waitinglobby.SWWaitingLobby;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;

public class SWMatch extends MatchExpand {

    public SWMatch(Minigame minigame, int matchNumber) {
        super(minigame, matchNumber);
    }

    protected WaitingLobby createWaitingLobby() {
        return new SWWaitingLobby(this);
    }

    protected Game createGame(String mapId, TimeOfDay time, Weather weather) {
        return new SWGame(this, mapId, time, weather);
    }
    
}