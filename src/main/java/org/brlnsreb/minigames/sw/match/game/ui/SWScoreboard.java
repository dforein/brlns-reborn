package org.brlnsreb.minigames.sw.match.game.ui;

import org.brlnsreb.minigames.sw.match.game.SWGame;
import org.brlnsreb.utils.abstraction.ScoreboardAbstract;

public class SWScoreboard extends ScoreboardAbstract {

    private final SWGame game;

    public SWScoreboard(SWGame game) {
        this.game = game;
    }

    public void updateGameScoreboards(String formattedTime) {
        String[] lines = {
            "§a",
            "  §l§6Game time:",
            "   §a" + formattedTime,
            "  §l§2Players:",
            "   §a" + game.getPlayers().size(),
            "  §l§bSpectators:",
            "   §a" + game.getSpectators().size(),
            "§b"
        };

        update(game.getPlayers(), lines);
        update(game.getSpectators(), lines);
    }
    
}
