package dev.gyongyosi.dbm.main.onboarding.advisor.advice;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

public abstract class AbstractAdvice implements Advice {

    protected final DbmPlayer player;
    private final long threshold;
    private boolean disabled = false;
    private long counter = 0;

    protected AbstractAdvice(final long threshold, final DbmPlayer player) {
        this.threshold = threshold;
        this.player = player;
    }

    @Override
    public void increaseCounter() {
        if (!disabled) {
            counter++;
            if (counter >= threshold) {
                advise();
            }
        }
    }

    protected abstract void advise();

    @Override
    public void resetCounter() {
        counter = 0;
    }

    @Override
    public boolean isEnabled() {
        return !disabled;
    }

    @Override
    public void disable() {
        disabled = true;
    }
}
