package dev.gyongyosi.dbm.api.util.skillcheck;

public enum SkillCheckSpeedEnum {
    FAST(1),
    NORMAL(2),
    SLOW(3);

    private final long delay;

    SkillCheckSpeedEnum(long delay) {
        this.delay = delay;
    }

    public long getDelay() {
        return delay;
    }
}
