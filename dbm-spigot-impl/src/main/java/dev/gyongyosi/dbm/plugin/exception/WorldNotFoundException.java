package dev.gyongyosi.dbm.plugin.exception;

import dev.gyongyosi.dbm.main.exception.ImplementationException;
import org.bukkit.Location;

public class WorldNotFoundException extends ImplementationException {
    public WorldNotFoundException(Location location) {
        super("The world object of this location was not found: " + location);
    }
}
