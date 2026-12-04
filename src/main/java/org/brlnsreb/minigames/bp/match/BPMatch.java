package org.brlnsreb.minigames.bp.match;

import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.minigames.bp.match.game.BPGame;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;

public class BPMatch extends MatchExpand {

    public BPMatch(Minigame minigame, int matchNumber) {
        super(minigame, matchNumber);
    }

    protected WaitingLobby createWaitingLobby() {
        return new BPWaitingLobby(this);
    }

    protected Game createGame(String mapId, TimeOfDay time, Weather weather) {
        return new BPGame(this, mapId, time, weather);
    }
    
}