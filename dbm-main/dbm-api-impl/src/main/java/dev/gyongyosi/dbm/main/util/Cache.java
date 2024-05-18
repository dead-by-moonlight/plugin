package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

import java.util.*;

public class Cache {
    private static final Map<UUID, DbmPlayerImpl> playerMap = new HashMap<>();

    private static final String UUID_IN_MAP = "The specified UUID is already in the map.";
    private static final String UUID_NOT_IN_MAP = "The specified UUID was not found in the map.";

    private Cache() {

    }

    public static void addPlayerCache(UUID uuid, DbmPlayerImpl dbmPlayerImpl) {
        Objects.requireNonNull(uuid);
        Objects.requireNonNull(dbmPlayerImpl);
        if (playerMap.put(uuid, dbmPlayerImpl) != null)
            throw new IllegalStateException(UUID_IN_MAP);
    }

    public static void removePlayerCache(UUID uuid) {
        Objects.requireNonNull(uuid);
        if (playerMap.remove(uuid) == null)
            throw new IllegalStateException(UUID_NOT_IN_MAP);
    }

    public static Optional<DbmPlayerImpl> getPlayer(UUID uuid) {
        Objects.requireNonNull(uuid);
        return Optional.ofNullable(playerMap.get(uuid));
    }
}
