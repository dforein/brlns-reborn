package org.brlnsreb.minigames.sw.match.game.listeners;

import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.BrlnsReb;
import org.brlnsreb.core.minigame.match.game.listeners.ListenerAccess;
import org.brlnsreb.core.player.CustomPlayer;
import org.brlnsreb.minigames.sw.match.game.SWGame;
import org.brlnsreb.minigames.sw.match.game.items.SWItemManager;
import org.brlnsreb.utils.Cooldowns;
import org.brlnsreb.utils.SimpleSpectatorForm;
import org.brlnsreb.utils.config.Configs;
import org.brlnsreb.utils.config.YamlUtil;
import org.brlnsreb.utils.messages.ChatMsgs;
import org.cloudburstmc.protocol.bedrock.packet.AnimatePacket;
import org.powernukkitx.block.Block;
import org.powernukkitx.block.BlockChest;
import org.powernukkitx.block.BlockOre;
import org.powernukkitx.entity.effect.Effect;
import org.powernukkitx.entity.effect.EffectType;
import org.powernukkitx.entity.item.EntityItem;
import org.powernukkitx.event.block.BlockBreakEvent;
import org.powernukkitx.event.entity.EntityDamageByEntityEvent;
import org.powernukkitx.event.entity.EntityDamageEvent;
import org.powernukkitx.event.entity.EntityDamageEvent.DamageCause;
import org.powernukkitx.event.player.PlayerChatEvent;
import org.powernukkitx.event.player.PlayerCommandPreprocessEvent;
import org.powernukkitx.event.player.PlayerDropItemEvent;
import org.powernukkitx.event.player.PlayerItemHeldEvent;
import org.powernukkitx.item.Item;
import org.powernukkitx.item.ItemFood;

public class SWListenerAccess extends ListenerAccess {

    private static final Object COMBAT_COOLDOWN_KEY = new Object();
    private static final long COMBAT_COOLDOWN_MS = 10 * 1000;

    private static final EffectType[] effects = {
        EffectType.ABSORPTION, EffectType.BLINDNESS, EffectType.DARKNESS, EffectType.FIRE_RESISTANCE, 
        EffectType.HASTE, EffectType.HEALTH_BOOST, EffectType.INVISIBILITY, EffectType.JUMP_BOOST,
        EffectType.LEVITATION, EffectType.MINING_FATIGUE, EffectType.NAUSEA, EffectType.NIGHT_VISION,
        EffectType.POISON, EffectType.REGENERATION, EffectType.RESISTANCE, EffectType.SLOWNESS,
        EffectType.SLOW_FALLING, EffectType.SPEED, EffectType.STRENGTH, EffectType.WATER_BREATHING,
        EffectType.WEAKNESS, EffectType.WITHER
    };

    private static float weaponDamageFactor;

    private final SWGame game;
    private final SimpleSpectatorForm spectatorForm;

    public SWListenerAccess(SWGame game) {
        super(game);
        this.game = game;
        this.spectatorForm = new SimpleSpectatorForm(game);

        weaponDamageFactor = (float) Configs.getGlobalConfig().getDouble("match.game.weapon-damage-factor");
    }

    public boolean onSpecialItemUse(CustomPlayer player, Item item) {
        if (player.isPlaying()) {
            if (!(item instanceof ItemFood foodItem)) return false;
            useFood(player, foodItem);
            game.updateNameTag(player);
        } else if (player.isGameSpectator()) {
            if (Cooldowns.checkOrAdd(player, SPECIAL_ITEMS_COOLDOWN_KEY, SPECIAL_ITEMS_COOLDOWN_MS)) {
                return false;
            }
            switch (item.getId()) {
                case Item.COMPASS -> spectatorForm.openSpectateForm(player);
                case Item.CLOCK   -> spectatorForm.openActionsForm(player);
                default -> { return false; }
            }
        }

        return true;
    }

    public boolean onChestOpening(CustomPlayer player, BlockChest chest) {
        if (player.getItemInHand().getDamage() > 1 && Cooldowns.check(player, COMBAT_COOLDOWN_KEY)) {
            game.getMsgUtil().sendMessagePrefix(player, 
                ChatMsgs.ERROR_PFX + YamlUtil.getStr("unequip-weapon", game.getMessages())
            );
            return false;
        }
        
        return true;
    }

    public boolean onItemPickup(CustomPlayer player, EntityItem itemEntity) { return true; }
    public boolean onItemHeld(CustomPlayer player, PlayerItemHeldEvent event) { return true; }
    public boolean onItemDrop(CustomPlayer player, PlayerDropItemEvent event) { return true; }

    public void onPlayerDamage(CustomPlayer player, EntityDamageEvent event) {
        if (event instanceof EntityDamageByEntityEvent e && e.getDamager() instanceof CustomPlayer damager) {
            game.addPossibleAssist(player, damager);

            Cooldowns.add(player, COMBAT_COOLDOWN_KEY, COMBAT_COOLDOWN_MS);
            Cooldowns.add(damager, COMBAT_COOLDOWN_KEY, COMBAT_COOLDOWN_MS);
            
            if (damager.getItemInHand().getAttackDamage() > 1) {
                event.setDamage(Math.max(event.getFinalDamage() * weaponDamageFactor, 0.5F)
                    + (damager.getItemInHand().isAxe() ? 1 : 0));

                final AnimatePacket magicCritPacket = new AnimatePacket();
                magicCritPacket.setTargetRuntimeID(player.runtimeId());
                magicCritPacket.setAction(AnimatePacket.Action.MAGIC_CRITICAL_HIT);
                magicCritPacket.setData(55f);
                player.level.addChunkPacket(damager.getChunkX(), damager.getChunkZ(), magicCritPacket);
            }

        } else if (event.getCause() == DamageCause.FALL) {
            event.setDamage(event.getFinalDamage() < 17.0F
                ? 0.0F 
                : (event.getFinalDamage() - 17.0F) * 0.5F
            );
        }

        //update health counter in nameTag (skips on death)
        BrlnsReb.getScheduler().scheduleTask(() -> game.updateNameTag(player));
    }

    @Override
    public void onRegainHealth(CustomPlayer player) {
        game.updateNameTag(player);
    }

    public void onBlockBreak(CustomPlayer player, BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!(block instanceof BlockOre)) return;
        boolean removeDrops = true;

        switch (block.getId()) {
            case Block.COAL_ORE     -> SWItemManager.onCoalOreBreak(block);
            case Block.GOLD_ORE     -> SWItemManager.onGoldOreBreak(block);
            case Block.IRON_ORE     -> SWItemManager.onIronOreBreak(block);
            case Block.DIAMOND_ORE  -> SWItemManager.onDiamondOreBreak(block);
            case Block.LAPIS_ORE    -> SWItemManager.onLapisOreBreak(block);
            
            case Block.REDSTONE_ORE, Block.LIT_REDSTONE_ORE -> {
                boolean addHeart = ThreadLocalRandom.current().nextBoolean();
                player.setHealthMax(player.getHealthMax() + (addHeart ? 2 : -2));
                if (!addHeart) {
                    player.setHealthCurrent(player.getHealthCurrent() - 2);
                }
                removeDrops = false;
            }

            case Block.EMERALD_ORE  -> {
                int index = ThreadLocalRandom.current().nextInt(0, effects.length);
                Effect effect = Effect.get(effects[index]);
                effect.setDuration(effect.isBad() ? 200 : 1000);
                player.addEffect(effect);
                removeDrops = false;
            }
        }

        if (removeDrops) {
            event.setDrops(new Item[] {});
        }
    }

    @Override
    public void onBlockBreakStart(CustomPlayer player, Block block) {
        if (!(block instanceof BlockOre)) return;

        String message = switch (block.getId()) {
            case Block.COAL_ORE     -> "ores.coal";
            case Block.GOLD_ORE     -> "ores.gold";
            case Block.IRON_ORE     -> "ores.iron";
            case Block.DIAMOND_ORE  -> "ores.diamond";
            case Block.LAPIS_ORE    -> "ores.lapis";
            case Block.REDSTONE_ORE -> "ores.redstone";
            case Block.EMERALD_ORE  -> "ores.emerald";
            default -> null;
        };
        if (message == null) return;

        player.sendActionBar(YamlUtil.getStr(message, game.getMessages()));
    }

    public boolean onChat(CustomPlayer player, PlayerChatEvent event) { return true; }
    public boolean onCommandPreprocess(CustomPlayer player, PlayerCommandPreprocessEvent event) { return true; }

}