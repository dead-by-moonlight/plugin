package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.Trial;

import java.util.Objects;

public class EventImpl implements Event, Comparable<Event> {

    private final Trial trial;
    private static long lastId = Long.MIN_VALUE;
    private final long id;

    public EventImpl(Trial trial) {
        this.trial = trial;
        id = lastId++;
    }

    @Override
    public final Trial getTrial() {
        return trial;
    }

    @Override
    public final long getId() {
        return id;
    }

    @Override
    public final boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof Event other) {
            return id == other.getId() && trial.equals(other.getTrial());
        }
        return false;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id, trial);
    }

    @Override
    public int compareTo(Event o) {
        return Long.compare(getId(), o.getId());
    }
}
