package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.event.WorldObjectEvent;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.util.Pair;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventListener implements Comparable<EventListener> {
    private final Logger logger;
    private final Class<? extends Event> event;
    private final Class<? extends ComponentCore> clazz;
    private final Method method;
    private final EventHandler annotation;
    private final EventFilter filter;

    private static final String EXECUTE_ERROR = "There was an error while %s was trying to handle %s.";

    public EventListener(Logger logger, Class<? extends Event> event, Class<? extends ComponentCore> clazz,
                         Method method, EventHandler annotation, EventFilter filter) {
        this.logger = logger;
        this.event = event;
        this.clazz = clazz;
        this.method = method;
        this.annotation = annotation;
        this.filter = filter;
    }

    public Class<? extends Event> getEvent() {
        return event;
    }

    public Class<? extends ComponentCore> getClazz() {
        return clazz;
    }

    public EventHandler getAnnotation() {
        return annotation;
    }

    public void execute(Pair<Object, ? extends ComponentCore> ownerObjectPair, Event event) {
        try {
            if (filter == null || doFilter(ownerObjectPair, event)) {
                method.invoke(ownerObjectPair.second(), event);
            }
        } catch (IllegalAccessException e) {
            logger.log(Level.SEVERE, "An unexpected exception occurred when trying to invoke an event handler method.", e);
        } catch (InvocationTargetException e) {
            logger.log(Level.SEVERE, String.format(EXECUTE_ERROR, ownerObjectPair.second().getClass().getSimpleName(),
                    event.getClass().getSimpleName()), e.getCause());
        }
    }

    private boolean doFilter(Pair<Object, ? extends ComponentCore> ownerObjectPair, Event event) {
        if (filter.target() == TargetEnum.THIS) {
            final var owner = ownerObjectPair.first();
            final Object target;
            switch (event) {
                case PlayerEvent pe when owner instanceof DbmPlayer -> target = pe.getDbmPlayer();
                case WorldObjectEvent woe when owner instanceof WorldObject<?> -> target = woe.getWorldObject();
                default -> target = null;
            }
            return target == null || target.equals(ownerObjectPair.first());
        } else if (filter.target() == TargetEnum.OBSESSION) {
            final var obsession = event.getTrial().getObsession();
            return !(event instanceof PlayerEvent pe) || pe.getDbmPlayer().equals(obsession);
        } else if (filter.target() == TargetEnum.NOT_OBSESSION) {
            final var obsession = event.getTrial().getObsession();
            return !(event instanceof PlayerEvent pe) || !pe.getDbmPlayer().equals(obsession);
        }
        return true;
    }

    @Override
    public int hashCode() {
        return Objects.hash(clazz, method);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof EventListener other) {
            return clazz.equals(other.clazz) && method.equals(other.method);
        }
        return false;
    }

    @Override
    public int compareTo(EventListener o) {
        return Integer.compare(o.annotation.priority(), annotation.priority());
    }
}
