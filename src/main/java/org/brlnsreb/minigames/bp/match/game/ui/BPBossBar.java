package org.brlnsreb.minigames.bp.match.game.ui;

import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.utils.abstraction.BossBarAbstract;
import org.powernukkitx.utils.DyeColor;
import org.powernukkitx.utils.TextFormat;

public class BPBossBar extends BossBarAbstract {

    private final Game game;

    public BPBossBar(Game game) {
        this.game = game;
    }

    public void updatePregameBossBars(int secondsCountdown, int secondsRemaining) {
        String message = "§l§6Prepare to dance in: §c" + secondsRemaining;
        for (CustomPlayer p : game.getPlayers()) {
            updateCountdown(p, message, secondsRemaining, secondsCountdown);
        }
    }

    public void updateBossBarWaiting() {
        for (CustomPlayer p : game.getPlayers()) {
            updateBossBar(p, "§l§cWaiting...");
        }
    }

    public void updateBossBarWoolColor(DyeColor color) {
        String message = "§l" + getTextColor(color) + color.getName();
        for (CustomPlayer p : game.getPlayers()) {
            updateBossBar(p, message);
        }
    }

    private String getTextColor(DyeColor color) {
        return (
            switch (color) {
                case WHITE      -> TextFormat.WHITE;
                case ORANGE     -> TextFormat.GOLD;
                case MAGENTA    -> TextFormat.LIGHT_PURPLE;
                case LIGHT_BLUE -> TextFormat.AQUA;
                case YELLOW     -> TextFormat.YELLOW;
                case LIME       -> TextFormat.GREEN;
                case PINK       -> TextFormat.LIGHT_PURPLE;
                case GRAY       -> TextFormat.DARK_GRAY;
                case LIGHT_GRAY -> TextFormat.GRAY;
                case CYAN       -> TextFormat.DARK_AQUA;
                case PURPLE     -> TextFormat.DARK_PURPLE;
                case BLUE       -> TextFormat.BLUE;
                case BROWN      -> TextFormat.GRAY;
                case GREEN      -> TextFormat.DARK_GREEN;
                case RED        -> TextFormat.RED;
                case BLACK      -> TextFormat.BLACK;
            }
        ).toString();
    }
    
}
