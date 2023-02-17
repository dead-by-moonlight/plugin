package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.interfaces.game.GeneratingArena;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class Generator implements dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator {

    private static final String CONFIG_NAME = "worldobjects.generator";

    private Map<String, Object> objectConfig;
    private Map<String, Object> globalConfig;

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
    public void setGlobalConfiguration(Map<String, Object> globalConfiguration) {
        this.globalConfig = globalConfiguration;
    }

    @Override
    public void setObjectConfiguration(Map<String, Object> objectConfiguration) {
        this.objectConfig = objectConfiguration;
    }

    @Override
    public boolean canSpawn(GeneratingArena generatingArena, WorldObjectRecord selectedRecord) {
        int horizontalDistance = (int) globalConfig.get("spawn.horizontalDistance");
        int verticalDistance = (int) globalConfig.get("spawn.verticalDistance");
        List<WorldObjectRecord> records = generatingArena.getWorldObjectConfigs().entrySet().stream()
                .filter(e -> e.getKey().getConfigName().equalsIgnoreCase(CONFIG_NAME))
                .map(Map.Entry::getValue)
                .findFirst().orElseThrow();

        return records.stream()
                .map(WorldObjectRecord::getCoordinate)
                .noneMatch(c -> (horizontalDistance > 0 && calculateHorizontalDistance(selectedRecord.getCoordinate(), c) < horizontalDistance) || (verticalDistance > 0 && calculateVerticalDistance(selectedRecord.getCoordinate(), c) < verticalDistance));
    }

    @Override
    public void startInteraction(DbmPlayer player) {

    }

    @Override
    public List<String> getArenaConfigurationErrorList(Map<String, Object> arenaConfiguration) {
        return null;
    }

    private double calculateHorizontalDistance(BlockCoordinate l1, BlockCoordinate l2){
        return Math.sqrt(Math.pow(l1.getX() - l2.getX(), 2) + Math.pow(l1.getZ() - l2.getZ(), 2));
    }

    private double calculateVerticalDistance(BlockCoordinate l1, BlockCoordinate l2){
        return Math.abs(l1.getY() - l2.getY());
    }
}
