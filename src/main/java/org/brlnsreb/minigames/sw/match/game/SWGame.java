package org.brlnsreb.minigames.sw.match.game;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.maps.GameMapLevel;
import org.brlnsreb.core.maps.RandomSpawnsMap;
import org.brlnsreb.core.minigame.match.MatchExpand;
import org.brlnsreb.core.minigame.match.game.GameExpand;
import org.brlnsreb.core.minigame.match.game.listeners.ListenerAccess;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.CustomPlayer.DamageMode;
import org.brlnsreb.core.player.CustomPlayer.InteractMode;
import org.brlnsreb.core.player.data.StatType;
import org.brlnsreb.minigames.sw.match.game.gamedata.SWPlayerGameData;
import org.brlnsreb.minigames.sw.match.game.gamedata.SWPlayerGameData.SWEvent;
import org.brlnsreb.minigames.sw.match.game.items.SWItemManager;
import org.brlnsreb.minigames.sw.match.game.listeners.SWListenerAccess;
import org.brlnsreb.minigames.sw.match.game.systems.ChestMapper;
import org.brlnsreb.minigames.sw.match.game.ui.SWScoreboard;
import org.brlnsreb.utils.SimpleSpectatorForm;
import org.brlnsreb.utils.TimerSystem;
import org.brlnsreb.utils.level.TimeOfDay;
import org.brlnsreb.utils.level.Weather;
import org.brlnsreb.utils.messages.ChatMsgs;
import org.powernukkitx.Player;
import org.powernukkitx.blockentity.BlockEntityChest;
import org.powernukkitx.entity.item.EntityTnt;
import org.powernukkitx.event.entity.EntityDamageByEntityEvent;
import org.powernukkitx.event.entity.EntityDamageEvent;
import org.powernukkitx.level.Location;
import org.powernukkitx.math.Vector3;
import org.powernukkitx.scheduler.Task;

public class SWGame extends GameExpand {

    private final Map<CustomPlayer, SWPlayerGameData> gameDataMap;

    private final SWScoreboard scoreboard;
    private final SimpleSpectatorForm spectatorForm;

    private Task updateUiTask;

    private boolean firstKill = true;

    public SWGame(MatchExpand match, String mapId, TimeOfDay time, Weather weather) {
        super(match, mapId, time, weather);

        this.gameDataMap = new HashMap<>();

        this.scoreboard = new SWScoreboard(this);
        this.spectatorForm = new SimpleSpectatorForm(this);

        Set<Vector3> chestPositions = ChestMapper.loadOrGet(mapId);
        if (chestPositions != null) {
            for (Vector3 pos : chestPositions) {
                int cx = pos.getChunkX();
                int cz = pos.getChunkZ();
                if (!map.level.isChunkLoaded(cx, cz)) {
                    map.level.loadChunk(cx, cz);
                }
                //items.createAndFillChest(map.level.getId(), pos);//CHEST2
                SWItemManager.fillChest((BlockEntityChest) map.level.getBlockEntity(pos));
            }
        } else {
            BrlnsReb.logger.alert("SkyWars: No chests found in map " + mapId);
        }

        SWPlayerGameData.retrieveConfigData(config);
    }

    protected GameMapLevel prepareMap(String mapId, TimeOfDay time, Weather weather) {
        return new RandomSpawnsMap(minigame, mapId, time, weather);
    }

    protected ListenerAccess createListenerAccess() {
        return new SWListenerAccess(this);
    }


    //join-leave logic

    protected Location onJoinLocation(CustomPlayer player) {
        return map.getSpawnFor(player);
    }

    protected void prepareGameData(CustomPlayer player) {
        gameDataMap.put(player, new SWPlayerGameData(player));
    }

    protected void onJoinPreparePlayer(CustomPlayer player) {
        player.interactMode = InteractMode.FULL;
        player.setAttackVars(DamageMode.FULL_NO_FALL_DAMAGE, false, true);
        player.setGamemode(CustomPlayer.SURVIVAL);

        SWItemManager.giveBasicKit(player);
    }

    protected void setPregameNameTag(CustomPlayer player) {
        updateNameTag(player);
    }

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
        msgUtil.broadcastPresetPrefix(players, 
            "pregame-invicibility", new Integer[] { secondsCountdown }
        );

        if (config.getBoolean("game.check-players-at-game-start")) {
            scheduler.scheduleDelayedTask(this::checkWinConditions, 20);
        }
    }

    protected boolean showStartingMessage() { return false; }

    protected void updatePregameScoreboards(String formattedTime) {
        scoreboard.updateGameScoreboards(formattedTime);
    }


    //GAME

    //start

    protected void setGameNameTag(CustomPlayer player) {}

    protected void startGame() {
        //damage mode
        for (CustomPlayer p : players) {
            p.setAttackVars(DamageMode.FULL, true, true);
        }

        //message
        for (CustomPlayer p : players) p.sendTitle("§l§aGO!", "", 4, 17, 4);
        for (CustomPlayer p : spectators) p.sendTitle("§l§aGO!", "", 4, 17, 4);
        msgUtil.broadcastPresetPrefix(players, "game-start");
        msgUtil.broadcastPresetPrefix("game-start2");

        //timer start
        timer = new TimerSystem();
        timer.start(config.getInt("game.duration"), this::onTimeOut);

        //ui
        updateUiTask = new Task() {
            @Override
            public void onRun(int currentTick) {
                scoreboard.updateGameScoreboards(timer.getFormattedTime());
            }
        };
        scheduler.scheduleRepeatingTask(updateUiTask, config.getInt("game.ui-update-ticks"));

        //player check at game start
        checkWinConditions();
    }
    
    
    //death

    public boolean onDeath(CustomPlayer victim, CustomPlayer killer) {
        dropItemsOnDeath(victim, victim);

        gameDataMap.get(victim).incrementStat(StatType.DEATHS);
        gameDataMap.get(victim).incrementStat(StatType.LOSSES);
        if (killer != null) {
            gameDataMap.get(killer).incrementStat(StatType.KILLS);
        }
        
        return true;
    }

    public void afterDeath(Location deathLoc, CustomPlayer victim, CustomPlayer killer) {
        //send global death message
        EntityDamageEvent event = victim.getLastDamageCause();
        boolean messageSent = false;

        switch (event.getCause()) {
            case ENTITY_ATTACK -> {
                msgUtil.broadcastPresetPrefix(
                    "deaths.kill", 
                    new String[] { victim.data.name, killer.data.name }
                );
                messageSent = true;
            }

            case VOID, FALL -> {
                msgUtil.broadcastPresetPrefix(
                    "deaths.fall" + ThreadLocalRandom.current().nextInt(1, 10), 
                    new String[] { victim.data.name }
                );
                messageSent = true;
            }

            case ENTITY_EXPLOSION -> {
                if (event instanceof EntityDamageByEntityEvent e) {
                    if (e.getDamager() instanceof EntityTnt tnt) {
                        if (tnt.getSource() instanceof CustomPlayer killer_) {
                            killer = killer_;

                            msgUtil.broadcastPresetPrefix(
                                "deaths.kill", 
                                new String[] { victim.data.name, killer.data.name }
                            );
                            messageSent = true;
                        }
                    }
                }
            }

            default -> {}
        }

        if (!messageSent) {
            msgUtil.broadcastPrefix(
                ChatMsgs.getDeathMessage(event.getCause(), '3', victim, killer)
            );
        }

        //handle assists
        checkAssistsAfterDeath(victim, killer);

        if (killer == null) {
            checkWinConditions();
            return;
        }

        //handle first kill
        if (firstKill) {
            handleKillEvent(killer, SWEvent.FIRST_KILL);
            firstKill = false;
        }

        //handle time-independent skywars kill series
        int kills = gameDataMap.get(killer).incrementAndGetKills();
        switch (kills) {
            case 3 -> handleKillEvent(killer, SWEvent.KILLING_SPREE);
            case 5 -> handleKillEvent(killer, SWEvent.RAMPAGE);
            case 7 -> handleKillEvent(killer, SWEvent.DOMINATING);
            case 9 -> handleKillEvent(killer, SWEvent.UNSTOPPABLE);
        }

        //handle time-dependent general kill series
        checkAndIncreaseKillingSeries(killer, victim);

        //
        checkWinConditions();
    }

    private void handleKillEvent(CustomPlayer killer, SWEvent event) {
        SWPlayerGameData gameData = gameDataMap.get(killer);
        gameData.addExp(event);
        gameData.addCoins(event);

        msgUtil.broadcastPresetPrefix(
            event.yamlName, new String[] { killer.data.name }
        );
        msgUtil.sendPresetMessagePrefix(
            killer,
            event.yamlName + "-player", 
            new Integer[] { SWPlayerGameData.getExpPrize(event) }
        );
    }


    //features

    public void updateNameTag(CustomPlayer player) {
        int health = (int) (player.getHealthCurrent() * 5);     //max health: 20 * 5 = 100

        String healthColor;
        if (health <= 25)       healthColor = "§c";
        else if (health <= 50)  healthColor = "§6";
        else                    healthColor = "§a";

        String updated = "§l§e" + player.data.name + " §dL§7| §r" + healthColor + health;
        player.setNameTag(updated);
        player.ingameChatNameTag = " " + updated;
    }
    

    //check win conditions

    public boolean checkWinConditions() {
        if (!this.isInGame()) return false;
        if (players.size() == 0) match.forceStop();

        if (players.size() == 1) {
            onGameEnding();
            return true;
        }

        return false;
    }

    private void onTimeOut() {
        onGameEnding();
    }


    //ending

    public void endGame() {
        stopGame();
    }

    public void onForceStop() {
        stopGame();
    }

    private void stopGame() {
        if (updateUiTask != null) updateUiTask.cancel();
    }
    

    //getters and others

    public void removeGameData(Player player) { gameDataMap.remove(player); }
    public SWPlayerGameData getGameData(Player player) { return gameDataMap.get(player); }
    public SimpleSpectatorForm getSpectatorForm() { return spectatorForm; }

}