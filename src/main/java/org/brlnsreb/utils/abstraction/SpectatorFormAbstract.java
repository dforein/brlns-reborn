package org.brlnsreb.utils.abstraction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.mainhub.MainHub;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.messages.ChatMsgs;
import org.powernukkitx.form.window.SimpleForm;
import org.powernukkitx.scheduler.TaskHandler;
import org.powernukkitx.utils.Config;

public abstract class SpectatorFormAbstract extends FormAbstract {

    private final Map<UUID, List<UUID>> spectatePendingPlayerLists = new HashMap<>();
    private final Map<UUID, TaskHandler> spectateHandlers = new HashMap<>();


    public void openActionsForm(CustomPlayer spectator) {
        if (checkCooldown(spectator)) return;

        SimpleForm form = new SimpleForm("Spectator Actions");

        form.addButton("Return to Lobby");
        form.addButton("Play Again");
        form.addButton("Play Another Game");
        
        form.send(spectator);
        form.onSubmit((p, response) -> handleActionsResponse(spectator, response.buttonId()));
    }

    private void handleActionsResponse(CustomPlayer spectator, int buttonId) {
        spectator.matchCurrent.onLeave(spectator);

        switch (buttonId) {
            case 0 -> spectator.minigameCurrent.onLobbyJoin(spectator);     //return to lobby
            case 1 -> spectator.minigameCurrent.onMatchJoin(spectator);     //play again
            case 2 -> MainHub.instance.onJoin(spectator);                   //play another game
        }
    }


    public void openSpectateForm(CustomPlayer spectator) {
        if (checkCooldown(spectator)) return;

        SimpleForm form = new SimpleForm("Spectate player");

        List<UUID> playerIds = new ArrayList<>();

        form.addButton("Random Player");

        boolean playersEmpty = true;
        for (CustomPlayer p : getGame().getPlayers()) {
            String displayName = getDisplayNameForSpectateForm(p);
            if (displayName == null) continue;
            playersEmpty = false;
            
            form.addButton(displayName);
            playerIds.add(p.getUUID());
        }
        
        if (playersEmpty) {
            spectator.sendMessage(ChatMsgs.ERROR_PFX + "No players alive to teleport to!");
            return;
        }

        spectatePendingPlayerLists.put(spectator.getUUID(), playerIds);
        form.send(spectator);
        form.onSubmit((p, response) -> handleSpectateResponse(spectator, response.buttonId()));
    }

    protected abstract String getDisplayNameForSpectateForm(CustomPlayer player);

    private void handleSpectateResponse(CustomPlayer spectator, int buttonId) {
        Game game = getGame();
        Config messages = Configs.getGlobalMessages();
        
        List<UUID> playerIds = spectatePendingPlayerLists.remove(spectator.getUUID());
        CustomPlayer target = PlayerUtils.getPlayer(playerIds.get(
            buttonId == 0 
                ? ThreadLocalRandom.current().nextInt(playerIds.size()) 
                : (buttonId - 1)
        ));
        
        if (target == null || !game.getPlayers().contains(target)) {
            String msg = YamlUtil.getStr("match.game.spectator.player-not-available", messages);
            game.getMsgUtil().sendMessagePrefix(spectator, msg);
            return;
        }

        spectator.teleport(target.getLocation());

        String msg = YamlUtil.getStr("match.game.spectator.teleported-to", messages);
        game.getMsgUtil().sendMessagePrefix(spectator, msg, new String[] { target.data.name });

        TaskHandler oldHandler = spectateHandlers.remove(spectator.getUUID());
        if (oldHandler != null) oldHandler.cancel();

        final TaskHandler[] currHandler = new TaskHandler[1];
        currHandler[0] = BrlnsReb.getScheduler().scheduleRepeatingTask(() -> {
            if (!game.getPlayers().contains(target) || !game.getSpectators().contains(spectator)
                    || !(game.isInGame() || game.isEnding())
            ) {
                if (currHandler[0] != null) currHandler[0].cancel();
                spectateHandlers.remove(spectator.getUUID());
                return;
            }

            spectator.sendActionBar(
                "§l§aTarget: §e"+ target.data.name +" §aDistance: §d%.2fm".formatted(spectator.distance(target))
            );
        }, 20);

        spectateHandlers.put(spectator.getUUID(), currHandler[0]);
    }

    protected abstract Game getGame();

}
