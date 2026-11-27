package org.brlnsreb.utils.messages;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.brlnsreb.core.player.CustomPlayer;
import org.powernukkitx.event.entity.EntityDamageEvent.DamageCause;

public class ChatMsgs {

    public static final String BROKENLENS = "§l§eBroken§6Lens§r";
    public static final String BROKENLENS_GAMES = "§l§eBroken§6Lens §9Games";
    public static final String BROKENLENS_REBORN = "§l§eBroken§6Lens §9Reborn";
    public static final String BROKENLENS_PFX = "§l§eBroken§6Lens§r §d";

    public static final String SUCCESS_PFX = "§l§aSUCCESS§r §a";
    public static final String ERROR_PFX = "§l§cERROR§r §c";
    public static final String INFO_PFX = "§l§eINFO§r §a";

    public static final String SPEC_PFX = " §l§fSPEC§r §7";

    public static final String BAR = "§3»§2▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬§3«";

    //average pixels (considering only mojangles)
    private static final double BAR_PIXELS = 540.0;
    private static final double SPACE_PIXELS = 12.5;
    private static final double CHAR_PIXELS = 15.5;
    private static final double CHAR_BOLD_PIXELS = 18.5;
    private static final double CHAR_SHORT = 3.0;     //e.g. '.', '!', ':', etc

    public enum Alignment { 
        LEFT, 
        CENTER 
    };

    public static String buildBlockContent(Alignment alignment, String... lines) {
        StringBuilder strBuilder = new StringBuilder();

        for (String line : lines) {
            strBuilder.append("§2-§r");

            switch (alignment) {
                case CENTER -> {
                    double linePxs = 0.0;
                    boolean bold = false;
                    
                    for (int i = 0; i < line.length(); i++) {
                        char c = line.charAt(i);

                        if (c == '§' && line.length() > i + 1) {     //if the first condition is true, I can evaluate directly the next char
                            char code = line.charAt(i + 1);
                            switch (code) {
                                case 'l' -> bold = true;
                                case 'r' -> bold = false;
                            }
                            i++;
                        } else {
                            linePxs += switch(c) {
                                case '.', ':', '!', '|', ',' -> CHAR_SHORT;
                                default -> bold ? CHAR_BOLD_PIXELS : CHAR_PIXELS;
                            };                            
                        }
                    }

                    double spacesPxs = (BAR_PIXELS - linePxs) / 2;
                    int spaces = (int) Math.round(spacesPxs / SPACE_PIXELS);

                    if (spaces > 0) strBuilder.append("§r");
                    for (int i = 0; i < spaces; i++) strBuilder.append(" ");
                }

                case LEFT -> strBuilder.append("§l §r");
            }

            strBuilder.append(line);
            strBuilder.append("§r\n");
        }

        return strBuilder.toString();
    }


    private static final Map<String, String> DEATH_MESSAGES = Map.ofEntries(
        Map.entry("attack.outOfWorld",        "%s fell out of the world."),
        Map.entry("fell.accident.generic",    "%s fell from a high place."),
        Map.entry("attack.fall",              "%s hit the ground too hard."),
        Map.entry("attack.inWall",            "%s suffocated in a wall."),
        Map.entry("attack.lava",              "%s tried to swim in lava."),
        Map.entry("attack.lava.player",       "%s was knocked into lava by %s."),
        Map.entry("attack.onFire",            "%s burned to death."),
        Map.entry("attack.inFire",            "%s went up in flames."),
        Map.entry("attack.drown",             "%s drowned."),
        Map.entry("attack.explosion",         "%s blew up."),
        Map.entry("attack.magic",             "%s was killed by magic."),
        Map.entry("attack.lightningBolt",     "%s was struck by lightning."),
        Map.entry("attack.starve",            "%s starved to death."),
        Map.entry("attack.generic",           "%s died.")
    );

    public static String getDeathMessage(DamageCause cause, char victimColor, CustomPlayer victim, CustomPlayer killer) {
        return getDeathMessage(cause, victimColor, 'c', victim, killer);
    }

    public static String getDeathMessage(DamageCause cause, char victimColor, char messageColor, CustomPlayer victim, CustomPlayer killer) {
        String vColor = '§'+victimColor+"§r";
        String mColor = "§"+messageColor;
        String message = DEATH_MESSAGES.get(switch(cause) {
            case VOID           -> "attack.outOfWorld";
            case FALL           -> ThreadLocalRandom.current().nextBoolean() ? "fell.accident.generic" : "attack.fall";
            case SUFFOCATION    -> "attack.inWall";
            case LAVA           -> killer == null ? "attack.lava" : "attack.lava.player";
            case FIRE_TICK      -> "attack.onFire";
            case FIRE           -> "attack.inFire";
            case DROWNING       -> "attack.drown";
            case ENTITY_EXPLOSION, BLOCK_EXPLOSION -> "attack.explosion";
            case MAGIC          -> "attack.magic";
            case LIGHTNING      -> "attack.lightningBolt";
            case HUNGER         -> "attack.starve";
            default             -> "attack.generic";
        });

        if (cause == DamageCause.LAVA && killer != null) {
            return message.formatted(
                vColor + victim.data.name + mColor,
                vColor + killer.data.name + mColor
            );
        }
        return message.formatted(vColor + victim.data.name + mColor);
    }

}
