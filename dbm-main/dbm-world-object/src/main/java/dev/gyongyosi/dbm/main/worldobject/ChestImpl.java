package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectWorldObject;

import java.util.List;
import java.util.Map;

public class ChestImpl implements Chest {
    @InjectWorldObject
    private WorldObject<ChestImpl> worldObject;

    @Override
    public boolean isOpen() {
        return false;
    }

    @Override
    public Item addItem(Item item) {
        return null;
    }

    @Override
    public Item getItem() {
        return null;
    }

    @Override
    public Item removeItem() {
        return null;
    }

    @Override
    public boolean getCanBeSearched() {
        return false;
    }

    @Override
    public void startInteraction(DbmPlayer player) {
        // TODO: implement
    }

    @Override
    public List<String> getArenaConfigurationErrorList(Map<String, Object> arenaConfiguration) {
        return null;
    }

    @EventHandler
    private void canInteract(StartWorldObjectInteractionEvent e) {
        if (e.getWorldObject().equals(worldObject) && !(e.getDbmPlayer() instanceof Survivor))
            e.setCancelled(true);
    }
}
