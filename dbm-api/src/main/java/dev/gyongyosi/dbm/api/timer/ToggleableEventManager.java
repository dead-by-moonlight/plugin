package dev.gyongyosi.dbm.api.timer;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ToggleableEventManager {

    private static final Map<UUID, ToggleableRecord> onRunnables = new HashMap<>();
    private static final Map<UUID, ToggleableRecord> tickRunnables = new HashMap<>();
    private static final Map<UUID, ToggleableRecord> offRunnables = new HashMap<>();

    /**
     * Registers a Runnable to run at the specified event.
     * @param toggleable The toggleable this event belongs to
     * @param runnable Method to run
     * @param type When to run
     * @return The generated UUID that you will have to use for identifying the Runnable.
     * @throws IllegalArgumentException If any of the parameters are null.
     */
    public static UUID addRunnable(Toggleable toggleable, TimerEventTypeEnum type, Runnable runnable) {
        if (toggleable == null)
            throw new IllegalArgumentException("Toggleable cannot be null.");
        if (type == null)
            throw new IllegalArgumentException("Type cannot be null.");
        if (runnable == null)
            throw new IllegalArgumentException("Runnable cannot be null.");
        UUID uuid = UUID.randomUUID();
        switch (type) {
            case ON -> onRunnables.put(uuid, new ToggleableRecord(toggleable, runnable));
            case TICK -> tickRunnables.put(uuid, new ToggleableRecord(toggleable, runnable));
            case OFF -> offRunnables.put(uuid, new ToggleableRecord(toggleable, runnable));
        }
        return uuid;
    }

    /**
     * Removes the specified runnable using its UUID that was generated when it was added.
     * @param uuid The UUID which was generated when the Runnable was added.
     */
    public static void removeRunnable(UUID uuid) {
        onRunnables.remove(uuid);
        tickRunnables.remove(uuid);
        offRunnables.remove(uuid);
    }

    /**
     * Gets a copy of Runnables that should be run upon the specified event.
     * @param toggleable The Toggleable the events belong to
     * @param type The timer event type
     * @return A list of Runnables.
     */
    public static List<Runnable> getRunnables(Toggleable toggleable, TimerEventTypeEnum type) {
        if (toggleable == null)
            throw new IllegalArgumentException("Toggleable cannot be null.");
        if (type == null)
            throw new IllegalArgumentException("Type cannot be null.");

        Map<UUID, ToggleableRecord> eventMap = switch (type) {
            case ON -> onRunnables;
            case TICK -> tickRunnables;
            case OFF -> offRunnables;
        };

        return eventMap.values()
                .stream()
                .filter(x -> x.toggleable().equals(toggleable))
                .map(ToggleableRecord::runnable)
                .toList();
    }
}
