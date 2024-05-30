package dev.gyongyosi.dbm.api.interfaces.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.SurvivorDieReasonEnum;

public interface Health {
    HealthStateEnum getState();

    void setHealthy();

    void setInjured(boolean speedBoost);

    void setDowned();

    void setOnHook(Hook hook);

    void setDie(String announcement, SurvivorDieReasonEnum reason);
    default void setDie(SurvivorDieReasonEnum reason) {
        setDie(null, reason);
    }

    double getHealProgress();

    int getMaxHealProgress();

    int getBleedOutProgress();
}
