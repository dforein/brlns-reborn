package org.brlnsreb.utils;

import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.utils.abstraction.SpectatorFormAbstract;

public class SimpleSpectatorForm extends SpectatorFormAbstract {

    private Game game;

    public SimpleSpectatorForm(Game game) {
        this.game = game;
    }

    protected String getDisplayNameForSpectateForm(CustomPlayer player) { return player.data.name; }
    protected Game getGame() { return game; }
    
}
