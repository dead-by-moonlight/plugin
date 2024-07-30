package dev.gyongyosi.dbm.main.test.worldobject;

import dev.gyongyosi.dbm.api.game.worldobject.Generator;

public class TestGenerator implements Generator {
    @Override
    public void regressStart(double amount, double multiplier) {

    }

    @Override
    public void regress(double amount) {

    }

    @Override
    public boolean isRegressing() {
        return false;
    }

    @Override
    public boolean isDone() {
        return false;
    }

    @Override
    public int getMaxProgress() {
        return 0;
    }

    @Override
    public double getProgress() {
        return 0;
    }

    @Override
    public void setProgress(double v) {

    }

    @Override
    public void kickSurvivors() {

    }

    @Override
    public boolean isBlocked() {
        return false;
    }

    @Override
    public void setBlocked(boolean isBlocked) {

    }
}
