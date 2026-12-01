package org.brlnsreb.commands.maintenance.minigames;

import java.util.List;

import org.brlnsreb.commands.maintenance.minigames.abstraction.MapsSystem;
import org.brlnsreb.core.minigame.MinigameType;
import org.brlnsreb.minigames.sw.match.game.systems.ChestMapper;
import org.powernukkitx.Player;
import org.powernukkitx.form.window.SimpleForm;

public class SWMapsSystem extends MapsSystem {

    public SWMapsSystem() {
        super(MinigameType.SKY_WARS);
    }

    protected boolean isWeatherFixed() { return false; }

    @Override
    public void openForm(Player player) {
        SimpleForm form = createMapsForm();
        form.addButton(" §6Chests mapping and trim borders", p -> refinement(p));
        form.send(player);
    }

    private void refinement(Player player) {
        SimpleForm form = new SimpleForm("Select " + mgt.nameTag.toUpperCase() + " map for chest mapping and trim borders");
        List<String> mapList = getAllMaps();

        form.addButton("§6Go back", p -> openForm(p));
        for (String map : mapList) {
            form.addButton(map, p -> startRefinement(p, map));
        }

        form.send(player);
    }

    private void startRefinement(Player player, String mapId) {
        ChestMapper.scanMapAndSave(player, mapId);
        trimBorders(player, mapId);
    }
    
}
