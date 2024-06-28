package dev.gyongyosi.dbm.api.game.skillcheck;

public interface SkillCheck {
    boolean getStarted();

    boolean getFinished();

    void addGreatRunnable(Runnable runnable);

    void addGoodRunnable(Runnable runnable);

    void addFailRunnable(Runnable runnable);

    int getGoodSize();

    void setGoodSize(int goodSize);

    void stop();

}
