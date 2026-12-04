package org.brlnsreb.core.minigame.match.game;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.maps.GameMapLevel;
import org.brlnsreb.core.minigame.match.game.items.SpectatorItemManager;
import org.brlnsreb.core.minigame.match.game.listeners.ListenerAccess;
import org.brlnsreb.core.minigame.Minigame;
import org.brlnsreb.core.minigame.match.MatchState;
import org.brlnsreb.core.minigame.match.MatchStateType;
import org.brlnsreb.core.minigame.match.Match;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerStateType;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.core.player.CustomPlayer.DamageMode;
import org.brlnsreb.core.player.data.PlayerGameData;
import org.brlnsreb.core.player.data.StatType;
import org.brlnsreb.core.player.data.database.AccountsManager;
import org.brlnsreb.utils.TimerSystem;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.brlnsreb.utils.messages.ChatMsgs;
import org.brlnsreb.utils.messages.Messages;
import org.brlnsreb.utils.messages.ChatMsgs.Alignment;
import org.powernukkitx.Player;
import org.powernukkitx.Server;
import org.powernukkitx.level.Location;
import org.powernukkitx.scheduler.ServerScheduler;
import org.powernukkitx.utils.Config;

public abstract class Game {

    protected final Config config;
    protected final Config messages;
    protected final Config mapSettings;
    protected final Messages msgUtil;

    protected final Match match;
    protected final Minigame minigame;
    protected final MatchState state;
    protected final Set<CustomPlayer> players;
    protected final Set<CustomPlayer> spectators;
    protected final GameMapLevel map;
    protected final ListenerAccess listeners;

    protected final SpectatorItemManager spectatorItems;

    protected TimerSystem timer;

    protected final ServerScheduler scheduler;

    public Game(Match match, String mapId, TimeOfDay time, Weather weather) {
        this.config = match.getConfig();
        this.messages = match.getMessages();
        this.msgUtil = match.getMsgUtil();
        this.mapSettings = match.getMapSettings();

        this.match = match;
        this.minigame = match.getMinigame();
        this.state = match.getState();
        this.players = match.getPlayers();
        this.spectators = match.getSpectators();
        this.map = prepareMap(mapId, time, weather);
        this.listeners = createListenerAccess();
        
        this.spectatorItems = new SpectatorItemManager();

        this.scheduler = BrlnsReb.getScheduler();
    }

    protected abstract GameMapLevel prepareMap(String mapId, TimeOfDay time, Weather weather);
    protected abstract ListenerAccess createListenerAccess();
    
    
    //join-leave logic

    public void onJoin(CustomPlayer player) {
        Location spawnLoc = onJoinLocation(player);
        if (spawnLoc == null) {
            player.sendMessage(ChatMsgs.ERROR_PFX + "Something went wrong with the match start, joining lobby...");  //TEXT
            match.onLeave(player);
            return;
        }

        PlayerUtils.changeWorld(player, spawnLoc, false);
        player.removeAllEffects();
        if (map.isNightVisionEnabled()) PlayerUtils.giveNightVision(player);

        player.state = PlayerStateType.PLAYING;
        prepareGameData(player);
        onJoinPreparePlayer(player);
        setPregameNameTag(player);
    }

    protected abstract Location onJoinLocation(CustomPlayer player);
    protected abstract void prepareGameData(CustomPlayer player);
    protected abstract void onJoinPreparePlayer(CustomPlayer player);
    protected abstract void setPregameNameTag(CustomPlayer player);       //name tag + chat name tag

    public void onJoinAsSpectator(CustomPlayer player) {
        PlayerUtils.changeWorld(player, onJoinLocation(player), false);

        player.setGameSpectator();
        
        PlayerUtils.resetUiAndInventories(player);
        PlayerUtils.resetPlayer(player, Player.ADVENTURE, 20);
        spectatorItems.giveTeleporter(player);
        spectatorItems.giveActions(player);

        onJoinPrepareSpectator(player);
        if (map.isNightVisionEnabled()) PlayerUtils.giveNightVision(player);
    }

    protected abstract void onJoinPrepareSpectator(CustomPlayer player);

    public abstract void onLeave(CustomPlayer player);

    public void prepareAndSaveData(CustomPlayer player) { prepareAndSaveData(player, true); }
    public void prepareAndSaveData(CustomPlayer player, boolean message) {
        if (isPregameCountdown()) return;

        AccountsManager.savePlayerData(player);

        int oldLevel = player.data.getFloorLevel();
        player.data.updateLevel();
        player.updateExp();

        if (!message) return;

        PlayerGameData gameData = getGameData(player);
        Messages.sendMessageBlock(player, Alignment.CENTER, true,
            "§l§3Reward Summary",
            "§6You earned §l§2" + gameData.getCoinsEarned() + "§r §6coins",
            "§2You earned §l§6" + gameData.getExpEarned() + "§r §2of experience",
            "§6You got §l§a" + 0 + " §c" + 0 + " §e" + 0 + " §9" + 0 + "§r §6gems",     //TODO: gems
            "§2Support us at:",
            "§6store.brlns.reb"
        );
        
        if (oldLevel < player.data.getFloorLevel()) {
            player.sendMessage(ChatMsgs.INFO_PFX + "Congratulations! you are now on level §e" + player.data.getFloorLevel());    //TEXT
        }
    }


    //<GAME LIFECYCLE>

    //pregame

    public void onPregameStart() {
        int secondsCountdown = config.getInt("game.pregame-countdown-seconds");

        //all players join game world
        for (CustomPlayer p : players) {
            onJoin(p);
        }

        //starting message
        if (showStartingMessage()) {
            msgUtil.broadcastMessageBlock(Alignment.CENTER, true,
                ChatMsgs.BROKENLENS_GAMES,
                "",
                "§7- " + minigame.mgt.displayName + " §7-",
                "",
                "§7 Starting in "+ secondsCountdown +" seconds..."
            );
        }

        //builders message
        List<String> builders = mapSettings.getStringList(map.getConfigPath() + "builders");
        if (!builders.isEmpty()) {
            String buildersStr = String.join("&7, &d", builders);
            
            String buildersTeam = YamlUtil.getStr(map.getConfigPath() + "build-team", mapSettings);
            if (buildersTeam != null && buildersTeam.length() > 0) buildersStr = buildersStr + " &7/ &d" + buildersTeam;

            String creditsMsg = YamlUtil.getStr("match.game.map-credits", Configs.getGlobalMessages()).formatted(buildersStr);
            msgUtil.broadcastPrefix(creditsMsg);
        }

        prepareGame(secondsCountdown);
        onPregameCountdown(secondsCountdown);
    }

    protected abstract boolean showStartingMessage(); 
    protected abstract void prepareGame(int secondsCountdown);


    //pregame countdown

    protected void onPregameCountdown(int secondsCountdown) {
        state.current = MatchStateType.PREGAME_COUNTDOWN;

        timer = new TimerSystem();
        timer.start(secondsCountdown, () -> {
            int secondsRemaining = timer.getSecondsRemaining();
            
            updatePregameUi(secondsCountdown, secondsRemaining, timer.getFormattedTime());

            if (secondsRemaining <= 3 && secondsRemaining > 0) {
                char color = switch (secondsRemaining) {
                    case 3  -> 'e';
                    case 2  -> '6';
                    default -> 'c';
                };
                for (CustomPlayer p : players) {
                    p.sendTitle("§l§" + color + secondsRemaining, "", 4, 17, 4);
                }
                for (CustomPlayer p : spectators) {
                    p.sendTitle("§l§" + color + secondsRemaining, "", 4, 17, 4);
                }
            }
        }, this::onGameStart);
    }

    protected abstract void updatePregameUi(int secondsCountdown, int secondsRemaining, String formattedTime);


    //ingame

    protected void onGameStart() {
        if (isEnding()) return;
        
        state.current = MatchStateType.IN_GAME;
        for (CustomPlayer p : players) setGameNameTag(p);
        startGame();
    }
    
    protected abstract void setGameNameTag(CustomPlayer player);
    protected abstract void startGame();


    //ending

    protected void onGameEnding() {
        state.current = MatchStateType.ENDING;

        endGame();
        
        for (CustomPlayer p : players) {
            p.setAttackVars(DamageMode.INVULNERABLE, false, false);
            getGameData(p).incrementStat(StatType.MATCHES_PLAYED);
            prepareAndSaveData(p);
        }

        scheduler.scheduleDelayedTask(() -> {
            match.onEnding();
            map.close();
        }, config.getInt("game.ending-duration") * 20);
    }

    protected abstract void endGame();
    public abstract boolean checkWinConditions();    //should be considered also the case where everyone left the game, so no winners


    //others

    public void close() {
        map.close();
    }

    public abstract void onForceStop();

    //</GAME LIFECYCLE>


    //getters and others

    public boolean isPregameCountdown() { return state.current == MatchStateType.PREGAME_COUNTDOWN; }
    public boolean isInGame() { return state.current == MatchStateType.IN_GAME; }
    public boolean isEnding() { return state.current == MatchStateType.ENDING; }

    public abstract void removeGameData(Player player);
    public abstract PlayerGameData getGameData(Player player);

    public PlayerGameData getGameData(UUID uuid) {
        Optional<Player> playerOptional = Server.getInstance().getPlayer(uuid);
        Player player = playerOptional.isPresent() ? playerOptional.get() : null;
        return getGameData(player);
    }

    public Set<CustomPlayer> getPlayers() { return players; }
    public Set<CustomPlayer> getSpectators() { return spectators; }
    public GameMapLevel getMap() { return map; }
    public Config getConfig() { return config; }
    public Config getMessages() { return messages; }
    public Messages getMsgUtil() { return msgUtil; }
    public MatchState getState() { return state; }
    public MatchStateType state() { return state.current; }
    public ListenerAccess getListenerAccess() { return listeners; }
    public TimerSystem getTimer() { return timer; }

}