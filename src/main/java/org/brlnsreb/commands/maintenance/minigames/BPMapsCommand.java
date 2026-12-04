package org.brlnsreb.commands.maintenance.minigames;

import org.brlnsreb.commands.maintenance.minigames.abstraction.MapsCommand;
import org.brlnsreb.core.minigame.MinigameType;

public class BPMapsCommand extends MapsCommand {

    public BPMapsCommand() {
        super(MinigameType.BLOCK_PARTY, new BPMapsSystem());
    }

}
