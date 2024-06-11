package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.PlayArena;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class TestArena extends PlayArena {

    private static final NestedLinkedHashMap SETTINGS = new NestedLinkedHashMap();

    static {
        SETTINGS.put("players.minimumSurvivors", 1);
        SETTINGS.put("players.maximumSurvivors", 4);
        SETTINGS.put("spawnpoints.lobby", new BlockCoordinate("asd", -1, 1, 1, 0, 0, 0, null));
        SETTINGS.put("spawnpoints.killer", List.of(new BlockCoordinate("asd", 0, 1, 1, 0, 0, 0, null)));
        SETTINGS.put("spawnpoints.survivor", List.of(
                new BlockCoordinate("asd", 1, 1, 1, 0, 0, 0, null),
                new BlockCoordinate("asd", 2, 1, 1, 0, 0, 0, null),
                new BlockCoordinate("asd", 3, 1, 1, 0, 0, 0, null),
                new BlockCoordinate("asd", 4, 1, 1, 0, 0, 0, null)
        ));
        SETTINGS.put("spawnpoints.lever", List.of(
                new BlockCoordinate("asd", 1, 1, 0, 0, 0, 0, null),
                new BlockCoordinate("asd", 1, 1, 1, 0, 0, 0, null)
        ));
        SETTINGS.put("hooks", List.of(new Position("asd", 1, 1, 1, 0, 0)));
        SETTINGS.put("globalConfigs.worldobjects", new NestedLinkedHashMap());
    }

    protected TestArena(Logger logger, int survivorCount) throws InvalidArenaException {
        super(logger, SETTINGS, survivorCount, new ArrayList<>());
    }

    @Override
    public void placeBlocks() {

    }

    @Override
    public void removeBlocks() {

    }

    @Override
    public String getMaterial(WorldObject<?> worldObject) {
        return "";
    }

    @Override
    public void setMaterial(WorldObject<?> worldObject, String material) {

    }
}
