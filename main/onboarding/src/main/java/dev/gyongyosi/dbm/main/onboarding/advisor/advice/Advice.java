package dev.gyongyosi.dbm.main.onboarding.advisor.advice;

public interface Advice {
    void increaseCounter();
    void resetCounter();
    boolean isEnabled();
    void disable();
}
