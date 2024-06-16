package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectGame;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectWorldObject;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.InteractionType;
import dev.gyongyosi.dbm.main.event.world.HatchEventImpl;

import java.util.ArrayList;
import java.util.List;

public abstract class HatchImpl implements Hatch {
    private boolean open = false;
    private boolean shown = false;
    protected final List<String> materials = new ArrayList<>();
    
    @InjectWorldObject
    protected WorldObject<Hatch> worldObject;

    @InjectGame
    protected Game game;

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public void setOpen(boolean open) {
        if (this.open != open) {
            this.open = open;
            if (!shown)
                show();
            if (open)
                open();
            else
                close();
            game.runEvent(new HatchEventImpl(game, worldObject));
        }
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        setOpen(false);
        player.getGame().startEndgame();
    }

    @EventHandler
    public void canInteract(StartWorldObjectInteractionEvent e) {
        if (e.getWorldObject().equals(worldObject)
                && (!isOpen() || !(e.getDbmPlayer() instanceof Killer)))
                e.setCancelled(true);
    }

    @EventHandler
    public void onStart(GameStartedEvent e) {
        materials.add(game.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-1)));
        materials.add(game.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-2)));
        hide();
        shown = false;
    }

    @EventHandler
    public void onStateChange(HealthStateChangedEvent e) {
        if (!e.getTo().isInGame()) {
            var inGame = e.getDbmPlayer().getGame().getSurvivorsWithState(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED,
                    HealthStateEnum.DOWNED, HealthStateEnum.ON_KILLER, HealthStateEnum.ON_HOOK);
            if (inGame.size() == 1) {
                if (!shown) {
                    show();
                    shown = true;
                }
                setOpen(true);
            }
        }
    }

    protected abstract void hide();

    protected abstract void show();

    protected abstract void open();

    protected abstract void close();
}
