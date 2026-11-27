package org.brlnsreb.commands.maintenance.minigames;

import org.brlnsreb.commands.maintenance.minigames.abstraction.MapsCommand;
import org.brlnsreb.core.minigame.MinigameType;

public class SWMapsCommand extends MapsCommand {

    public SWMapsCommand() {
        super(MinigameType.SKY_WARS, new SWMapsSystem());
    }
    
}
