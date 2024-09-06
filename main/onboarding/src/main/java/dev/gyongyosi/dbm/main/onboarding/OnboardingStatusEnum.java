package dev.gyongyosi.dbm.main.onboarding;

public enum OnboardingStatusEnum {
    ALL,
    TIPS_ONLY,
    ADVISOR_ONLY,
    NONE
    ;

    public boolean areTipsEnabled() {
        return this == ALL || this == TIPS_ONLY;
    }

    public boolean isAdvisorEnabled() {
        return this == ALL || this == ADVISOR_ONLY;
    }
}
