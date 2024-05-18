package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.Game;

import java.util.Objects;

public class EventImpl implements Event, Comparable<Event> {

    private final Game game;
    private static long lastId = Long.MIN_VALUE;
    private final long id;

    public EventImpl(Game game) {
        this.game = game;
        id = lastId++;
    }

    @Override
    public final Game getGame() {
        return game;
    }

    @Override
    public final long getId() {
        return id;
    }

    @Override
    public final boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof dev.gyongyosi.dbm.api.interfaces.event.Event other) {
            return id == other.getId() && game.equals(other.getGame());
        }
        return false;
    }

    @Override
    public final int hashCode() {
        return Objects.hash(id, game);
    }

    @Override
    public int compareTo(dev.gyongyosi.dbm.api.interfaces.event.Event o) {
        return Long.compare(getId(), o.getId());
    }
}
