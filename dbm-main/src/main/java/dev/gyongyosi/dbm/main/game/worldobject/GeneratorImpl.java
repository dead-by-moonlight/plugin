package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;

import java.util.Map;
import java.util.Set;

public class GeneratorImpl implements Generator {

    private WorldObjectConfig config;



    @Override
    public void regressStart(double amount, double multiplier) {

    }

    @Override
    public void regressProgress(double multiplier) {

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
    public void kickSurvivors() {

    }

    @Override
    public boolean isInteractable() {
        return false;
    }

    @Override
    public void setInteractable(boolean isInteractable) {

    }

    @Override
    public Set<Survivor> getSurvivors() {
        return null;
    }

    @Override
    public void setArenaConfiguration(Map<String, Object> configuration) {

    }

    @Override
    public void setConfiguration(WorldObjectConfig worldObjectConfig) {
        this.config = worldObjectConfig;
    }
}
