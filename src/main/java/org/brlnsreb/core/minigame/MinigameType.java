package org.brlnsreb.core.minigame;

import org.brlnsreb.minigames.mm.MurderMystery;
import org.brlnsreb.minigames.sw.SkyWars;
import org.brlnsreb.minigames.bp.BlockParty;

public enum MinigameType {
    MURDER_MYSTERY(1, "mm", "§aMurder§2Mystery", "§aM§2M", 
        true, false, MurderMystery.class),
    SKY_WARS(2, "sw", "§aSky§eWars", "§aS§eW", 
        true, true, SkyWars.class),
    BLOCK_PARTY(3, "bp", "§6Block§cParty", "§6B§cP", 
        false, false, BlockParty.class);

    public static final int size = MinigameType.values().length;

    public final int id;
    public final String nameTag;
    public final String displayName;
    public final String displayNameTagP;
    public final String displayNameTagY;
    public final String prefix;
    public final boolean timeVoted;
    public final boolean weatherVoted;
    public final Class<? extends Minigame> clazz;
    private boolean enabled = false;

    private MinigameType(int id, String nameTag, String displayName, String prefix, 
                boolean timeVoted, boolean weatherVoted, Class<? extends Minigame> clazz) {
        this.id = id;
        this.nameTag = nameTag;
        this.displayName = "§l" + displayName;
        this.displayNameTagP = "§l§d" + nameTag.toUpperCase() + "§r";
        this.displayNameTagY = "§l§e" + nameTag.toUpperCase() + "§r";
        this.prefix = "§l" + prefix + " §r";
        this.timeVoted = timeVoted;
        this.weatherVoted = weatherVoted;
        this.clazz = clazz;
    }
    
    public static MinigameType fromId(int id) {
        for (MinigameType mg : values()) {
            if (mg.id == id) return mg;
        }
        return null;
    }

    public static MinigameType fromNameTag(String nameTag) {
        for (MinigameType mg : values()) {
            if (mg.nameTag.equals(nameTag)) return mg;
        }
        return null;
    }

    public void enable() { enabled = true; }
    public boolean isEnabled() { return enabled; }
}
