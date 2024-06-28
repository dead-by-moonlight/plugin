package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.game.ComponentCore;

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

    private static final String EXECUTE_ERROR = "There was an error while %s was trying to handle %s.";

    public EventListener(Logger logger, Class<? extends Event> event, Class<? extends ComponentCore> clazz, Method method, EventHandler annotation) {
        this.logger = logger;
        this.event = event;
        this.clazz = clazz;
        this.method = method;
        this.annotation = annotation;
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

    public void execute(Object object, Event event) {
        try {
            method.invoke(object, event);
        } catch (IllegalAccessException e) {
            logger.log(Level.SEVERE, "An unexpected exception occurred when trying to invoke an event handler method.", e);
        } catch (InvocationTargetException e) {
            logger.log(Level.SEVERE, String.format(EXECUTE_ERROR, object.getClass().getSimpleName(), event.getClass().getSimpleName()), e.getCause());
        }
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
        return annotation.priority() - o.annotation.priority();
    }
}
