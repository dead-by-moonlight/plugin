package dev.gyongyosi.dbm.api.util;

public enum HealthStateEnum {
    HEALTHY,
    INJURED,
    DOWNED,
    ON_KILLER,
    ON_HOOK,
    DEAD,
    ESCAPED;

    public boolean isInGame() {
        return this != DEAD && this != ESCAPED;
    }
}
