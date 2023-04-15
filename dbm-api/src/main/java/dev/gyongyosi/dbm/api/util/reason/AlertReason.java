package dev.gyongyosi.dbm.api.util.reason;

public class AlertReason extends Reason {

    private final boolean palletDrop;
    private final boolean fastVault;
    private final boolean skillCheckFail;

    AlertReason(AlertReasonBuilder builder) {
        super(builder);
        palletDrop = builder.isPalletDrop();
        fastVault = builder.isFastVault();
        skillCheckFail = builder.isSkillCheckFail();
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
}
