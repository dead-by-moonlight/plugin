package dev.gyongyosi.dbm.spigot.exception;

import dev.gyongyosi.dbm.main.exception.ImplementationException;

import java.util.UUID;

public class PlayerNotFoundException extends ImplementationException {
    public PlayerNotFoundException(UUID uuid) {
        super("Player with id was not found: " + uuid);
    }

    public PlayerNotFoundException(UUID id1, UUID id2) {
        super("Player(s) with the following ids were not found: " + id1 + " , " + id2);
    }
}
