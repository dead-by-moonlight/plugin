package dev.gyongyosi.dbm.api.util.reason;

import java.util.Objects;

public class SkillCheckReason extends Reason {
    private final boolean struggling;
    private final boolean healing;
    private final boolean repairing;

    SkillCheckReason(SkillCheckReasonBuilder builder) {
        super(builder);
        this.struggling = builder.isStruggling();
        this.healing = builder.isHealing();
        this.repairing = builder.isRepairing();
    }

    public boolean isStruggling() {
        return struggling;
    }

    public boolean isHealing() {
        return healing;
    }

    public boolean isRepairing() {
        return repairing;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SkillCheckReason that)) return false;
        if (!super.equals(o)) return false;
        return struggling == that.struggling && healing == that.healing && repairing == that.repairing;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), struggling, healing, repairing);
    }
}
