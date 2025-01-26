package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.global.HatchEventImpl;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.*;

public abstract class HatchImpl implements Hatch {
    private static final Map<Trial, UUID> OBJECTIVE_UUIDS = new HashMap<>();
    private static final int SOUND_RANGE = 20;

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
            } else {
                close();

            }
            trial.updateObjective(OBJECTIVE_UUIDS.get(trial), getObjective());
            trial.runEvent(new HatchEventImpl(trial, worldObject));
        }
    }

    private String getObjective() {
        return LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.HATCH_DISPLAY_NAME) + ": "
                + LanguageManager.getInstance().getString((open ? WorldObjectLanguageTextEnum.HATCH_OPEN : WorldObjectLanguageTextEnum.HATCH_CLOSED));

    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        setOpen(false);
        player.getTrial().startEndgame();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    @SuppressWarnings("unused")
    public void canInteract(CanInteractWithWorldObjectEvent e) {
        if (!isOpen() || !(e.getDbmPlayer() instanceof Killer))
            e.setCancelled(true);
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onStart(WorldInitEvent e) {
        var objectiveId = OBJECTIVE_UUIDS.get(e.getTrial());
        if (objectiveId == null) {
            objectiveId = e.getTrial().createObjective("...");
            OBJECTIVE_UUIDS.put(e.getTrial(), objectiveId);
        }
        trial.updateObjective(objectiveId, getObjective());
        materials.add(trial.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-1)));
        materials.add(trial.getArena().getMaterial(worldObject.getBlockCoordinate().addY(-2)));
        hide();
        shown = false;

        if (trial.getSurvivors().size() == 1) {
            setOpen(true);
        }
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

    protected void show() {
        shown = true;
        List<DbmPlayer> players = new ArrayList<>(trial.getSurvivors());
        trial.getKiller().ifPresent(players::add);
        final var sound = trial.createSoundSource(SoundEffectTypeEnum.HATCH, players, worldObject.getBlockCoordinate().toPosition(), SOUND_RANGE, 1, 20);
        sound.on();
    }

    protected abstract void open();

    protected abstract void close();
}
