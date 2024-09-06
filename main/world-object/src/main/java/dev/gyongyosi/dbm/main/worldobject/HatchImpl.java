package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.global.HatchEventImpl;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.ArrayList;
import java.util.List;

public abstract class HatchImpl implements Hatch {
    private boolean open = false;
    private boolean shown = false;
    protected final List<String> materials = new ArrayList<>();

    @Inject
    protected WorldObject<Hatch> worldObject;

    @Inject
    protected Trial trial;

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
            if (open) {
                open();
                trial.announce(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.HATCH_OPEN));
            } else {
                trial.announce(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.HATCH_CLOSED));
                close();
            }
            trial.runEvent(new HatchEventImpl(trial, worldObject));
        }
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        setOpen(false);
        player.getTrial().startEndgame();
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void canInteract(CanInteractWithWorldObjectEvent e) {
        if (e.getWorldObject().equals(worldObject)
                && (!isOpen() || !(e.getDbmPlayer() instanceof Killer)))
            e.setCancelled(true);
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onStart(TrialStartedEvent e) {
        materials.add(trial.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-1)));
        materials.add(trial.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-2)));
        hide();
        shown = false;
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onStateChange(HealthStateChangedEvent e) {
        if (!e.getTo().isInGame()) {
            var inGame = e.getDbmPlayer().getTrial().getSurvivorsWithState(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED,
                    HealthStateEnum.DEEP_WOUND, HealthStateEnum.DYING, HealthStateEnum.ON_KILLER, HealthStateEnum.ON_HOOK);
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
