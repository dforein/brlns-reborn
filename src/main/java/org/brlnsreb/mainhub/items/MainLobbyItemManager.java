package org.brlnsreb.mainhub.items;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.mainhub.systems.MagicStaff;
import org.brlnsreb.mainhub.ui.GamesForm;
import org.brlnsreb.mainhub.ui.MenuForm;
import org.brlnsreb.utils.Cooldowns;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.Player;
import org.powernukkitx.item.Item;

public class MainLobbyItemManager extends ItemManager {

    public static MainLobbyItemManager instance;
    
    public MainLobbyItemManager() {
        super(Configs.getGlobalConfig());
        instance = this;
        
        MagicStaff.init();
    }

    public void onConfigReload() {
        MagicStaff.onConfigReload();
    } 

    public boolean onSpecialItemUse(CustomPlayer player, Item item) {
        if (Cooldowns.checkOrAdd(player, SPECIAL_ITEMS_COOLDOWN_KEY, SPECIAL_ITEMS_COOLDOWN_MS)) return false;
        
        switch (item.getId()) {
            case Item.ORANGE_DYE -> GamesForm.openForm(player);
            case Item.PURPLE_DYE -> MenuForm.openForm(player);
            case Item.BLAZE_ROD  -> MagicStaff.doMagic(player);
            case Item.SLIME_BALL -> player.minigameCurrent.onMatchJoin(player);
            default -> { return false; }
        }
        return true;
    }

    public void giveMainHubItems(Player player) {
        PlayerUtils.clearInventory(player);

        giveGames(player);
        giveMenu(player);
        giveMagicStaff(player);
    }

    public void giveMinigameLobbyItems(Player player) {
        giveMainHubItems(player);
        giveJoinGame(player);
    }

    private void giveGames(Player player) {
        giveItem(player, 1, Item.ORANGE_DYE, getStr("lobby.items.games.name"));
    }

    private void giveMenu(Player player) {
        giveItem(player, 2, Item.PURPLE_DYE, getStr("lobby.items.menu.name"));
    }

    private void giveMagicStaff(Player player) {
        giveItem(player, 3, Item.BLAZE_ROD, getStr("lobby.items.magic-staff.name"));
    }

    private void giveJoinGame(Player player) {
        giveItem(player, 7, Item.SLIME_BALL, getStr("lobby.items.join-game.name"));
    }

}
