package dev.gyongyosi.dbm.api.timer;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;

public record ToggleableRecord(Toggleable toggleable, Runnable runnable) {
}
