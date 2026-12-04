package org.brlnsreb.minigames.bp.match.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.brlnsreb.core.maps.GameMapLevel;
import org.brlnsreb.core.maps.RandomSpawnsMap;
import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.minigame.match.game.GameExpand;
import org.brlnsreb.core.minigame.match.game.listeners.ListenerAccess;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.CustomPlayer.DamageMode;
import org.brlnsreb.core.player.CustomPlayer.InteractMode;
import org.brlnsreb.core.player.data.StatType;
import org.brlnsreb.minigames.bp.match.game.gamedata.BPPlayerGameData;
import org.brlnsreb.minigames.bp.match.game.items.BPItemManager;
import org.brlnsreb.minigames.bp.match.game.systems.WoolSystem;
import org.brlnsreb.minigames.bp.match.game.ui.BPBossBar;
import org.brlnsreb.minigames.bp.match.game.ui.BPScoreboard;
import org.brlnsreb.utils.SoundUtil;
import org.brlnsreb.utils.TimerSystem;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.brlnsreb.utils.messages.Messages;
import org.powernukkitx.Player;
import org.powernukkitx.level.Location;
import org.powernukkitx.level.Sound;
import org.powernukkitx.scheduler.Task;

public class BPGame extends GameExpand {

    private final Map<CustomPlayer, BPPlayerGameData> gameDataMap = new HashMap<>();

    private final BPBossBar bossBar;
    private final BPScoreboard scoreboard;
    private final BPItemManager items;

    private final WoolSystem wool;

    private int rounds = 0;
    private final TimerSystem timer;
    private static int roundSeconds;
    private static int removedBlocksSeconds;

    private Task deathTask;

    public BPGame(MatchExpand match, String mapId, TimeOfDay time, Weather weather) {
        super(match, mapId, time, weather);

        this.bossBar = new BPBossBar(this);
        this.scoreboard = new BPScoreboard(this);
        this.items = new BPItemManager(this);

        this.wool = new WoolSystem(this);

        this.timer = new TimerSystem();
        roundSeconds = config.getInt("game.round-seconds");
        removedBlocksSeconds = config.getInt("game.removed-blocks-seconds");

        BPPlayerGameData.retrieveConfigData(config);
    }

    protected GameMapLevel prepareMap(String mapId, TimeOfDay time, Weather weather) {
        RandomSpawnsMap map = new RandomSpawnsMap(minigame, mapId, time, weather);
        map.setBorderChunksVisibility(true);
        return map;
    }

    protected ListenerAccess createListenerAccess() {
        return new ListenerAccess(this);
    }


    //join-leave logic

    protected Location onJoinLocation(CustomPlayer player) {
        return map.getSpawnFor(player);
    }

    protected void prepareGameData(CustomPlayer player) {
        gameDataMap.put(player, new BPPlayerGameData(player));
    }

    protected void onJoinPreparePlayer(CustomPlayer player) {
        player.interactMode = InteractMode.LIMITED;
        player.setAttackVars(DamageMode.INVULNERABLE, false, true);
    }

    protected void setPregameNameTag(CustomPlayer player) {}

    public void onJoinPrepareSpectator(CustomPlayer player) {
        player.setAllowFlight(true);
        player.setFlying(true);
    }

    public void onLeave(CustomPlayer player) {
        if (!player.isPlaying() || !this.isInGame()) return;

        checkWinConditions();
    }


    //<GAME LIFECYCLE>

    //pregame

    protected void prepareGame(int secondsCountdown) {
        deathTask = new Task() {
            @Override
            public void onRun(int currentTick) {
                List<CustomPlayer> outOfBounds = null;
                for (CustomPlayer p : players) {
                    if (!map.isInMap(p)) {
                        if (outOfBounds == null) outOfBounds = new ArrayList<>();
                        outOfBounds.add(p);
                    }
                }
                if (outOfBounds == null) return;

                for (CustomPlayer p : outOfBounds) {
                    if (isInGame()) match.onDeath(p, null);
                    else p.teleport(onJoinLocation(p));
                }
            }
        };

        scheduler.scheduleRepeatingTask(deathTask, 10);
    }

    protected boolean showStartingMessage() { return false; }

    protected void updatePregameUi(int secondsCountdown, int secondsRemaining, String formattedTime) {
        bossBar.updatePregameBossBars(secondsCountdown, secondsRemaining);
    }


    //GAME

    //start

    protected void setGameNameTag(CustomPlayer player) {}

    protected void startGame() {
        //message
        Messages.sendActionBar(players, "game-start", messages, 20);
        Messages.sendActionBar(spectators, "game-start", messages, 20);
        SoundUtil.sendSoundTo(players, Sound.RANDOM_CLICK.getSound());
        SoundUtil.sendSoundTo(spectators, Sound.RANDOM_CLICK.getSound());

        //timer
        startRound();
    }


    //features

    public void startRound() {
        rounds++;
        wool.chooseAndSetColor(rounds);

        timer.start(roundSeconds, () -> {
            int secondsRemaining = timer.getSecondsRemaining();

            scoreboard.updateGameScoreboards(secondsRemaining, rounds);

            if (secondsRemaining > 5) {
                bossBar.updateBossBarWaiting();
            } else {
                bossBar.updateBossBarWoolColor(wool.getChoosenColor());
                items.giveWool(wool.getChoosenColor());
            }

        }, this::removeWool);
    }

    public void removeWool() {
        items.clearAll();
        wool.removeWool();

        timer.start(removedBlocksSeconds, () -> {
            for (CustomPlayer p : players) {
                gameDataMap.get(p).onRoundCompleted();
            }
            startRound();
        });
    }
    
    
    //death

    public boolean onDeath(CustomPlayer victim, CustomPlayer killer) {
        if (!this.isInGame()) {
            if (this.isEnding()) return false;
            victim.teleport(onJoinLocation(victim));
            return false;
        }
        gameDataMap.get(victim).incrementStat(StatType.LOSSES);
        msgUtil.broadcastPresetPrefix("death", new String[] { victim.data.name });
        return true;
    }

    public void afterDeath(Location deathLoc, CustomPlayer victim, CustomPlayer killer) {
        checkWinConditions();
    }

    public boolean checkWinConditions() {
        if (!this.isInGame() && !this.isPregameCountdown()) return false;

        if (players.size() <= 1) {
            onGameEnding();
            return true;
        }

        return false;
    }


    //ending

    public void endGame() {
        for (CustomPlayer p : players) {
            getGameData(p).incrementStat(StatType.WINS);
        }
        stopGame();
    }

    public void onForceStop() {
        stopGame();
    }

    private void stopGame() {
        timer.stop();
        if (deathTask != null) deathTask.cancel();
    }
    

    //getters and others

    public void removeGameData(Player player) { gameDataMap.remove(player); }
    public BPPlayerGameData getGameData(Player player) { return gameDataMap.get(player); }
    
}
