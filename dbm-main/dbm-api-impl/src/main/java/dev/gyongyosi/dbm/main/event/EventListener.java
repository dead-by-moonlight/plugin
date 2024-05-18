package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EventListener implements Comparable<EventListener> {
    private final Logger logger;
    private final Class<? extends Event> event;
    private final Object object;
    private final Method method;

    private static final String EXECUTE_ERROR = "There was an error while {0} was trying to handle {1}.";

    public EventListener(Logger logger, Class<? extends Event> event, Object object, Method method) {
        this.logger = logger;
        this.event = event;
        this.object = object;
        this.method = method;
        method.setAccessible(true);
    }

    Class<? extends Event> getEvent() {
        return event;
    }

    public Object getObject() {
        return object;
    }

    Method getMethod() {
        return method;
    }

    public void execute(Event event) {
        if (this.event.isAssignableFrom(event.getClass())) {
            try {
                method.invoke(object, event);
            } catch (IllegalAccessException | InvocationTargetException e) {
                logger.log(Level.SEVERE, String.format(EXECUTE_ERROR, object.getClass().getSimpleName(), event.getClass().getSimpleName()), e);
            }
        }
    }

    public void execute(Object object, Event event) {
        if (this.event.isAssignableFrom(event.getClass())) {
            try {
                method.invoke(object, event);
            } catch (IllegalAccessException | InvocationTargetException e) {
                logger.log(Level.SEVERE, String.format(EXECUTE_ERROR, object.getClass().getSimpleName(), event.getClass().getSimpleName()), e);
            }
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(object, method);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof EventListener other) {
            return object.equals(other.object) && method.equals(other.method);
        }
        return false;
    }

    @Override
    public int compareTo(EventListener o) {
        EventHandler thisHandler = method.getAnnotation(EventHandler.class);
        EventHandler otherHandler = o.getMethod().getAnnotation(EventHandler.class);
        return thisHandler.priority() - otherHandler.priority();
    }
}
