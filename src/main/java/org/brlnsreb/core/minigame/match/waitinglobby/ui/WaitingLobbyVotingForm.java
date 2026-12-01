package org.brlnsreb.core.minigame.match.waitinglobby.ui;

import org.brlnsreb.core.minigame.match.waitinglobby.WaitingLobby;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.brlnsreb.utils.voting.VotingForm;
import org.brlnsreb.utils.voting.VotingSystem;
import org.powernukkitx.Player;
import org.powernukkitx.form.response.CustomResponse;
import org.powernukkitx.form.window.CustomForm;
import org.powernukkitx.utils.Config;

public class WaitingLobbyVotingForm extends VotingForm {

    private VotingSystem<String> mapVoting;
    private Config mapSettings;
    private VotingSystem<TimeOfDay> timeVoting;
    private VotingSystem<Weather> weatherVoting;

    public WaitingLobbyVotingForm(WaitingLobby waitingLobby) {
        super(waitingLobby.getMsgUtil());
        this.mapVoting = waitingLobby.getMapVoting();
        this.mapSettings = waitingLobby.getMapSettings();

        this.timeVoting = waitingLobby.getTimeVoting();
        this.weatherVoting = waitingLobby.getWeatherVoting();
    }

    private String getMapDisplayName(String mapId) {
        return YamlUtil.getStr("maps." + mapId + ".name", mapSettings);
    }
    private String getTimeDisplayName(TimeOfDay time) { return time.displayName; }
    private String getWeatherDisplayName(Weather weather) { return weather.displayName; }

    protected void addElements(CustomForm form, Player player) {
        addVotingDropdown(form, player, 
            mapVoting, 
            this::getMapDisplayName,
            "Vote for map:"
        );

        if (timeVoting == null) return;

        addVotingDropdown(form, player, 
            timeVoting,
            this::getTimeDisplayName, 
            "Vote for time:"
        );

        if (weatherVoting == null) return;
        
        addVotingDropdown(form, player, 
            weatherVoting,
            this::getWeatherDisplayName, 
            "Vote for weather:"
        );
    }
    
    protected int handleResponse(Player player, CustomResponse response) {
        int dropdownIndex = 0;
        Config messages = Configs.getGlobalMessages();

        handleVotingResponse(player, response, dropdownIndex++, 
            mapVoting, this::getMapDisplayName, 
            YamlUtil.getStr("match.waiting-lobby.voting.map-vote", messages)
        );

        if (timeVoting == null) return dropdownIndex;

        handleVotingResponse(player, response, dropdownIndex++, 
            timeVoting, this::getTimeDisplayName, 
            YamlUtil.getStr("match.waiting-lobby.voting.time-vote", messages)
        );

        if (weatherVoting == null) return dropdownIndex;

        handleVotingResponse(player, response, dropdownIndex++, 
            weatherVoting, this::getWeatherDisplayName, 
            YamlUtil.getStr("match.waiting-lobby.voting.weather-vote", messages)
        );

        return dropdownIndex;
    }
    
}
