package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectWorldObject;

public class TotemImpl implements dev.gyongyosi.dbm.api.interfaces.game.worldobject.Totem {
    @InjectWorldObject
    private WorldObject<TotemImpl> worldObject;

    @Override
    public boolean isHex() {
        return false;
    }

    @Override
    public boolean isCleansed() {
        return false;
    }

    @Override
    public void setHex(PerkCore perkCore) {
        // TODO: implement
    }

    @Override
    public void setDull() {
        // TODO: implement
    }

    @EventHandler
    private void canInteract(StartWorldObjectInteractionEvent e) {
        if (e.getWorldObject().equals(worldObject) && (!(e.getDbmPlayer() instanceof Survivor) || isCleansed()))
            e.setCancelled(true);
    }

    @Override
    public void startInteraction(DbmPlayer player) {
        // TODO: implement
    }
}
