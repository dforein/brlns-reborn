package org.brlnsreb.core.minigame.match.game.listeners;

import java.util.Set;

import org.brlnsreb.core.minigame.match.game.Game;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.core.player.PlayerUtils;
import org.brlnsreb.utils.Cooldowns;
import org.brlnsreb.utils.SimpleSpectatorForm;
import org.brlnsreb.utils.abstraction.SpectatorFormAbstract;
import org.brlnsreb.utils.items.ItemManager;
import org.powernukkitx.block.Block;
import org.powernukkitx.block.BlockChest;
import org.powernukkitx.entity.item.EntityItem;
import org.powernukkitx.event.block.BlockBreakEvent;
import org.powernukkitx.event.entity.EntityDamageEvent;
import org.powernukkitx.event.entity.ProjectileHitEvent;
import org.powernukkitx.event.player.PlayerChatEvent;
import org.powernukkitx.event.player.PlayerCommandPreprocessEvent;
import org.powernukkitx.event.player.PlayerDropItemEvent;
import org.powernukkitx.event.player.PlayerItemHeldEvent;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemFood;
import org.powernukkitx.nbt.tag.CompoundTag;

public class ListenerAccess {

    protected static final String SPECIAL_ITEMS_COOLDOWN_KEY = ItemManager.SPECIAL_ITEMS_COOLDOWN_KEY;
    protected static final long SPECIAL_ITEMS_COOLDOWN_MS = ItemManager.SPECIAL_ITEMS_COOLDOWN_MS;
    protected static final String FOOD_COOLDOWN_KEY = "food";
    protected static final long FOOD_COOLDOWN_MS = 200;

    protected Set<CustomPlayer> players;
    protected Set<CustomPlayer> spectators;

    protected final SpectatorFormAbstract spectatorForm;

    public ListenerAccess(Game game) {
        this(game, new SimpleSpectatorForm(game));
    }

    public ListenerAccess(Game game, SpectatorFormAbstract spectatorForm) {
        this.players = game.getPlayers();
        this.spectators = game.getSpectators();
        this.spectatorForm = spectatorForm;
    }
    
    public boolean onSpecialItemUse(CustomPlayer player, Item item) { 
        if (!player.isGameSpectator()) return false;
        if (Cooldowns.checkOrAdd(player, SPECIAL_ITEMS_COOLDOWN_KEY, SPECIAL_ITEMS_COOLDOWN_MS)) {
            return false;
        }

        switch (item.getId()) {
            case Item.COMPASS -> spectatorForm.openSpectateForm(player);
            case Item.CLOCK   -> spectatorForm.openActionsForm(player);
            default -> { return false; }
        }
        
        return true;
    }

    public boolean onChestOpening(CustomPlayer player, BlockChest chest) { return false; }
    public boolean onItemPickup(CustomPlayer player, EntityItem itemEntity) { return false; }
    public boolean onItemHeld(CustomPlayer player, PlayerItemHeldEvent event) { return true; }
    public boolean onItemDrop(CustomPlayer player, PlayerDropItemEvent event) { return false; }
    public void onPlayerDamage(CustomPlayer player, EntityDamageEvent event) {}
    public void onRegainHealth(CustomPlayer player) {}
    public void onBlockBreak(CustomPlayer player, BlockBreakEvent event) { event.setCancelled(); }
    public void onBlockBreakStart(CustomPlayer player, Block pos) {}
    public void onProjectileHit(CustomPlayer player, ProjectileHitEvent event) {}
    public boolean onChat(CustomPlayer player, PlayerChatEvent event) { return true; }
    public boolean onCommandPreprocess(CustomPlayer player, PlayerCommandPreprocessEvent event) { return true; }

    protected boolean useFood(CustomPlayer player, ItemFood item) {
        PlayerUtils.scheduleFoodReset(player);

        if (Cooldowns.checkOrAdd(player, FOOD_COOLDOWN_KEY, FOOD_COOLDOWN_MS)) {
            return false;
        }

        player.heal(item.getNutrition());
        item.onEaten(player);
        player.getInventory().decreaseCount(player.getInventory().getHeldItemIndex());

        CompoundTag c = item.getCustomItemComponent("minecraft:food");
        if (c == null) return true;

        Object tag = c.get("using_converts_to");
        if (!(tag instanceof String)) return true;

        String id = c.getString("using_converts_to");
        if (id == null || id.isBlank()) return true;

        Item container = Item.get(id);
        if (container.isNull()) return true;
        container.setCount(1);

        Item currentHand = player.getInventory().getItemInMainHand();
        if (currentHand.isNull() || currentHand.getCount() <= 0) {
            player.getInventory().setItemInMainHand(container);
            return true;
        }
        if (player.getInventory().canAddItem(container)) {
            player.getInventory().addItem(container);
        } else {
            player.getLevel().dropItem(player.getPosition(), container);
        }

        return true;
    }

}