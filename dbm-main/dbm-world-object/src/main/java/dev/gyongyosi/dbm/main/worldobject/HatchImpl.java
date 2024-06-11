package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectWorldObject;
import dev.gyongyosi.dbm.api.util.InteractionType;

public abstract class HatchImpl implements Hatch {
    @InjectWorldObject
    protected WorldObject<HatchImpl> worldObject;

    @Override
    public boolean isOpen() {
        return false;
    }

    @Override
    public int getClosedAmount() {
        return 0;
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        // TODO: implement
    }

    @EventHandler
    private void canInteract(StartWorldObjectInteractionEvent e) {
        if (e.getWorldObject().equals(worldObject)
                && (!isOpen() || !(e.getDbmPlayer() instanceof Killer)))
                e.setCancelled(true);
    }

    @EventHandler
    public void onStart(GameStartedEvent e) {
        hide();
    }

    protected abstract void hide();
}
