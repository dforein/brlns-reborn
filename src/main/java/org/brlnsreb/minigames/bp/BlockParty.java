package org.brlnsreb.minigames.bp;

import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.MinigameType;
import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.minigames.bp.match.BPMatch;

public class BlockParty extends Minigame {

    public BlockParty(MinigameType mgt) {
        super(mgt);
    }

    protected Match createMatch(int newMatchNumber) {
        return new BPMatch(this, newMatchNumber);
    }

}
