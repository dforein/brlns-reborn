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
        form.addButton(" §6Chests mapping", p -> chestsMapping(p));
        form.send(player);
    }

    private void chestsMapping(Player player) {
        SimpleForm form = new SimpleForm("Select " + mgt.nameTag.toUpperCase() + " map for chests mapping");
        List<String> mapList = getAllMaps();

        form.addButton("§6Go back", p -> openForm(p));
        for (String map : mapList) {
            form.addButton(map, p -> startChestsMapping(p, map));
        }

        form.send(player);
    }

    private void startChestsMapping(Player player, String mapId) {
        ChestMapper.scanMapAndSave(player, mapId);
    }
    
}
