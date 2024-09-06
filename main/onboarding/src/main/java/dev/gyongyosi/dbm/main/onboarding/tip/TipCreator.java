package dev.gyongyosi.dbm.main.onboarding.tip;

public class TipCreator {
    private TipCreator() {}

    public static Tip createTip(boolean enabled) {
        return enabled ? new EnabledTip() : new DisabledTip();
    }
}
