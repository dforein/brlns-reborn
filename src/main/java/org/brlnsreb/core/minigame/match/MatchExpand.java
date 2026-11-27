package org.brlnsreb.core.minigame.match;

import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.match.deathlobby.DeathLobby;
import org.brlnsreb.core.minigame.match.game.GameExpand;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.data.StatType;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.powernukkitx.event.entity.EntityDamageEvent;
import org.powernukkitx.level.Location;

public abstract class MatchExpand extends Match {

    protected DeathLobby deathLobby = null;
    
    public MatchExpand(Minigame minigame, int matchNumber) {
        super(minigame, matchNumber);
    }

    @Override
    public void loadGame(String mapId, TimeOfDay time, Weather weather) {
        if (deathLobby == null) deathLobby = new DeathLobby(this);
        super.loadGame(mapId, time, weather);
    }

    public boolean onDeath(CustomPlayer victim, CustomPlayer killer) { 
        return onDeath(null, victim, killer); 
    }
    
    public boolean onDeath(EntityDamageEvent event, CustomPlayer victim, CustomPlayer killer) {
        if (game.isEnding()) return false;
        Location deathLoc = victim.getLocation();

        if (getGame().onDeath(event, victim, killer)) {
            players.remove(victim);
            deathLobby.onJoin(victim);
            game.getGameData(victim).incrementStat(StatType.MATCHES_PLAYED);
            game.prepareAndSaveData(victim, true);

            getGame().afterDeath(event, deathLoc, victim, killer);
            game.removeGameData(victim);
            
            return true;
        }
        return false;
    }

    @Override
    public GameExpand getGame() { return (GameExpand) game; }

}
