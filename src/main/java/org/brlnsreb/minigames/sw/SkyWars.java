package org.brlnsreb.minigames.sw;

import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.MinigameType;
import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.minigames.sw.match.SWMatch;

public class SkyWars extends Minigame {
    
    public SkyWars(MinigameType mgt) {
        super(mgt);
    }

    protected Match createMatch(int newMatchNumber) {
        return new SWMatch(this, newMatchNumber);
    }

}