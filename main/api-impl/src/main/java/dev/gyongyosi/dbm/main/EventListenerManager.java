package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.event.WorldObjectEvent;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.exception.AnnotationException;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

final class EventListenerManager {
    private EventListenerManager() {}

    static List<EventListener> inspect(Logger logger, Class<? extends ComponentCore> coreClass)
            throws AnnotationException {
        var listeners = new ArrayList<EventListener>();
        for (var method : coreClass.getMethods()) {
            if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                continue;
            }
            var eventType = method.getParameterTypes()[0].asSubclass(Event.class);
            var handler = method.getAnnotation(EventHandler.class);
            if (handler == null) {
                logger.warning("Method '" + method.getName() + "' on " + coreClass.getName()
                        + " accepts an event but has no @EventHandler annotation.");
                continue;
            }
            var filter = method.getAnnotation(EventFilter.class);
            if (filter != null && filter.target() != TargetEnum.ALL
                    && !PlayerEvent.class.isAssignableFrom(eventType)
                    && !WorldObjectEvent.class.isAssignableFrom(eventType)) {
                throw new AnnotationException("Method '" + method.getName() + "': Event '"
                        + eventType.getName() + "' has no target to filter.");
            }
            listeners.add(new EventListener(logger, eventType, coreClass, method, handler, filter));
        }
        return List.copyOf(listeners);
    }
}
