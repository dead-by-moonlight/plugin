package dev.gyongyosi.dbm.api.interfaces.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;

public interface Health {
    HealthStateEnum getState();

    void setHealthy();

    void setInjured(boolean speedBoost);

    void setDowned();

    void setOnHook(Hook hook);

    double getHealProgress();

    int getMaxHealProgress();

    int getBleedOutProgress();
}
