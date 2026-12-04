package org.brlnsreb.minigames.bp.match.game.ui;

import org.brlnsreb.minigames.bp.match.game.BPGame;
import org.brlnsreb.utils.abstraction.ScoreboardAbstract;

public class BPScoreboard extends ScoreboardAbstract {

    private final BPGame game;

    public BPScoreboard(BPGame game) {
        this.game = game;
    }

    public void updateGameScoreboards(int seconds, int rounds) {
        String[] lines = {
            "§a",
            "  §l§6Game time:",
            "   §a" + seconds,
            "  §l§dRounds:",
            "   §b§a" + rounds,
            "  §l§bPlayers:",
            "   §c§a" + game.getPlayers().size(),
            "§b"
        };

        update(game.getPlayers(), lines);
        update(game.getSpectators(), lines);
    }
    
}
