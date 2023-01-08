package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;

public class EventListener implements Comparable<EventListener> {
    private final Class<? extends Event> event;
    private final Object object;
    private final Method method;

    public EventListener(Class<? extends Event> event, Object object, Method method) {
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

    public void execute(Event event){
        if (this.event.getName().equals(event.getClass().getName())) {
            try {
                method.invoke(object, event);
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
            }
        }
    }

    public void execute(Object object, Event event){
        if (this.event.getName().equals(event.getClass().getName())) {
            try {
                method.invoke(object, event);
            } catch (IllegalAccessException | InvocationTargetException e) {
                e.printStackTrace();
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
        if (obj instanceof EventListener){
            EventListener other = (EventListener) obj;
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
