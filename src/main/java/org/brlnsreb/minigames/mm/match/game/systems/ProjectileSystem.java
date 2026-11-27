package org.brlnsreb.minigames.mm.match.game.systems;

import org.brlnsreb.minigames.mm.match.game.MMGame;
import org.brlnsreb.minigames.mm.match.game.entities.ThrownSwordEntity;
import org.brlnsreb.utils.Cooldowns;
import org.powernukkitx.Player;
import org.powernukkitx.entity.Entity;
import org.powernukkitx.level.Sound;
import org.powernukkitx.math.Vector3;

public class ProjectileSystem {
    
    private final MMGame game;
    private static double swordThrowSpeed;
    private final long cooldownMs;
    
    public ProjectileSystem(MMGame game) {
        this.game = game;
        swordThrowSpeed = game.getConfig().getDouble("game.items.sword.throw-speed");

        this.cooldownMs = 1000 * game.getConfig().getInt("game.items.sword.throw-cooldown");
    }
    
    public boolean throwSword(Player murderer) {
        if (Cooldowns.checkOrAdd(murderer, cooldownMs)) return false;

        Vector3 startVect = murderer.getDirectionVector().divide(2.0).add(
            murderer.x,
            murderer.y + murderer.getEyeHeight(),
            murderer.z
        );

        ThrownSwordEntity thrownSword = new ThrownSwordEntity(
            murderer.getChunk(), 
            Entity.getDefaultNBT(startVect)
        );

        thrownSword.shootingEntity = murderer;
        Vector3 direction = murderer.getDirectionVector();
        thrownSword.setMotion(direction.multiply(swordThrowSpeed));
        
        thrownSword.spawnToAll();

        game.getMap().level.addSound(murderer, Sound.RANDOM_BOW, 0.8f, 0.5f);

        return true;
    }

    public int getCooldownSeconds(Player murderer) {
        return Cooldowns.getRemainingSeconds(murderer);
    }

}