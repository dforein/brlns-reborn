package org.brlnsreb.minigames.sw.match.waitinglobby;

import java.util.List;

import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.core.minigame.match.waitinglobby.items.WaitingLobbyItemManager;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.minigames.sw.match.waitinglobby.items.SWWaitingLobbyItemManager;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.brlnsreb.utils.voting.VotingMapTimeWeatherForm;
import org.brlnsreb.utils.voting.VotingSystem;
import org.powernukkitx.event.player.PlayerItemHeldEvent;
import org.powernukkitx.item.Item;

public class SWWaitingLobby extends WaitingLobby {

    private VotingMapTimeWeatherForm votingForm;

    public SWWaitingLobby(Match match) {
        super(match);
    }

    protected void initVotingSystems() {
        this.mapVoting = new VotingSystem<>();
        this.timeVoting = new VotingSystem<>();
        this.weatherVoting = new VotingSystem<>();
    }

    protected WaitingLobbyItemManager requireItemManager() {
        return new SWWaitingLobbyItemManager(config);
    }

    protected void requireVotingForm() {
        this.votingForm = new VotingMapTimeWeatherForm(this);
    }

    @Override
    public void onLeave(CustomPlayer player) {
        timeVoting.removePlayerVote(player);
        weatherVoting.removePlayerVote(player);
        super.onLeave(player);
    }

    @Override
    protected void prepareVoting() {
        super.prepareVoting();
        
        if (timeVoting.getAvailableOptions() == null) {
            timeVoting.setAvailableOptions(List.of(TimeOfDay.values()));
        }

        if (weatherVoting.getAvailableOptions() == null) {
            weatherVoting.setAvailableOptions(List.of(Weather.values()));
        }
    }

    @Override
    protected void finalizeVoting() {
        super.finalizeVoting();
        
        selectedTime = timeVoting.getMostVoted();
        selectedWeather = weatherVoting.getMostVoted();
    }

    public boolean onSpecialItemUse(CustomPlayer player, Item item) {
        switch (item.getId()) {
            case Item.NETHER_STAR -> {
                votingForm.openForm(player);
                return true;
            }
        }
        return false;
    }

    public boolean onItemHeld(CustomPlayer player, PlayerItemHeldEvent event) {
        return true;
    }
    
}