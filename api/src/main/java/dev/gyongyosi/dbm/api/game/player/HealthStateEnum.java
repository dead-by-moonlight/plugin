package dev.gyongyosi.dbm.api.game.player;

public enum HealthStateEnum {
    HEALTHY,
    INJURED,
    DEEP_WOUND,
    DYING,
    ON_KILLER,
    ON_HOOK,
    DEAD,
    ESCAPED;

    public boolean isInGame() {
        return this != DEAD && this != ESCAPED;
    }
}
