package dev.gyongyosi.dbm.api.game.player;

import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.reason.DeathReasonEnum;

import java.util.Set;

public interface Health {
    HealthStateEnum getState();

    Set<Survivor> getHealers();

    void setHealthy();
    void setInjured(boolean speedBoost);
    void setDeepWound(boolean speedBoost);
    void setDying();
    void setOnHook(Hook hook);
    void setDead(String announcement, DeathReasonEnum reason);
    default void setDead(DeathReasonEnum reason) {
        setDead(null, reason);
    }

    double getHealProgress();
    void setHealProgress(double progress);
    void resetHealProgress();
    int getMaxHealProgress();

    int getBleedOutProgress();

    int getDeepWoundTimeLeft();
}
