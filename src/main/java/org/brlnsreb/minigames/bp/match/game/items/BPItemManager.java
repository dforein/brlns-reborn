package org.brlnsreb.minigames.bp.match.game.items;

import java.util.Set;

import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.minigames.bp.match.game.BPGame;
import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.item.Item;
import org.powernukkitx.utils.DyeColor;

public class BPItemManager extends ItemManager {

    private final Set<CustomPlayer> players;
    
    public BPItemManager(BPGame game) {
        super(null);
        this.players = game.getPlayers();
    }

    public void giveWool(DyeColor color) {
        Item item = Item.get(Item.WOOL, color.getWoolData());
        for (CustomPlayer p : players) {
            for (int i = 0; i < 9; i++) {
                p.getInventory().setItem(i, item);
            }
        }
    }

    public void clearAll() {
        PlayerUtils.clearInventory(players);
    }

}
