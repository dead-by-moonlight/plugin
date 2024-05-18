package dev.gyongyosi.dbm.api.util.reason;

import java.util.Objects;

public class AlertReason extends Reason {

    private final boolean palletDrop;
    private final boolean fastVault;
    private final boolean skillCheckFail;
    private final boolean generatorCompleted;

    AlertReason(AlertReasonBuilder builder) {
        super(builder);
        palletDrop = builder.isPalletDrop();
        fastVault = builder.isFastVault();
        skillCheckFail = builder.isSkillCheckFail();
        generatorCompleted = builder.isGeneratorCompleted();
    }

    public boolean isPalletDrop() {
        return palletDrop;
    }

    public boolean isFastVault() {
        return fastVault;
    }

    public boolean isSkillCheckFail() {
        return skillCheckFail;
    }

    public boolean isGeneratorCompleted() {
        return generatorCompleted;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AlertReason that)) return false;
        if (!super.equals(o)) return false;
        return isPalletDrop() == that.isPalletDrop() && isFastVault() == that.isFastVault() && isSkillCheckFail() == that.isSkillCheckFail() && isGeneratorCompleted() == that.isGeneratorCompleted();
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isPalletDrop(), isFastVault(), isSkillCheckFail(), isGeneratorCompleted());
    }
}
