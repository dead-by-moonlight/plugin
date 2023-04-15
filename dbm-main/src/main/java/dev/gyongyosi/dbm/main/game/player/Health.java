package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.main.event.player.survivor.HealthStateChangedEvent;

public abstract class Health {
    private HealthStateEnum state = HealthStateEnum.HEALTHY;
    protected Survivor survivor;
    private final Toggleable healTimer;
    private final Toggleable bleedOutTimer;

    public Health(Toggleable healTimer, Toggleable bleedOutTimer) {
        this.healTimer = healTimer;
        this.bleedOutTimer = bleedOutTimer;
    }

    public Health setSurvivor(Survivor survivor) {
        if (this.survivor != null)
            throw new IllegalStateException("Survivor was already set.");
        this.survivor = survivor;
        return this;
    }

    public HealthStateEnum getState() {
        return state;
    }

    public boolean isBeingHealed() {
        return false;
    }

    private void changeHealthState(HealthStateEnum to){
        HealthStateEnum before = state;
        state = to;
        resetProgress();
        Game game = survivor.getGame();
        updatePlayer();
        HealthStateChangedEvent event = new HealthStateChangedEvent(survivor, before, to);
        game.runEvent(event);
        if (game.getInProgress()) {
            ((dev.gyongyosi.dbm.main.game.Game)game).updateObjectivesDisplay();
            if (state == HealthStateEnum.DOWNED)
                setPlayerOnGround();
            switch (to) {
                case HEALTHY:
                    game.announce(survivor.getDisplayName() + " " + LanguageManager.getString("core.survivor.announce.healthy").orElse("is not Healthy."));
                    break;
                case INJURED:
                    game.announce(survivor.getDisplayName() + " " + LanguageManager.getString("core.survivor.announce.injured").orElse("is now Injured"));
                    break;
                case DOWNED:
                    game.announce(survivor.getDisplayName() + " " + LanguageManager.getString("core.survivor.announce.dying").orElse("is now Dying"));
                    break;
            }
        }
    }

    protected abstract void updatePlayer();
    protected abstract void setPlayerOnGround();

    private void resetProgress() {
        // TODO
    }
}
