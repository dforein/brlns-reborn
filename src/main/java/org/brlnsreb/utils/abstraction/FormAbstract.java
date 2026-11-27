package org.brlnsreb.utils.abstraction;

import org.brlnsreb.utils.Cooldowns;
import org.powernukkitx.Player;

public abstract class FormAbstract {

    protected static final Object OPENING_COOLDOWN_KEY = new Object();
    protected static final long OPENING_COOLDOWN_MS = 500;

    protected static boolean checkCooldown(Player player) {
        boolean check = Cooldowns.checkOrAdd(player, OPENING_COOLDOWN_KEY, OPENING_COOLDOWN_MS);
        if (!check) player.getInventory().setHeldItemIndex(0);
        
        return check;
    }

}
