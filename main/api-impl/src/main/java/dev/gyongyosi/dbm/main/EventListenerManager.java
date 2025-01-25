package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.main.event.EventListener;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class EventListenerManager {
    private static final Map<Class<? extends ComponentCore>, List<EventListener>> listeners = new ConcurrentHashMap<>();
    private static final List<Thread> THREADS = new ArrayList<>();

    private EventListenerManager() {}

    public static void initializeEventListeners(Logger logger, AbstractApi api) {
        api.setFinalized();
        ApiHolder.getApi().getComponents().stream()
                .map(c -> Thread.startVirtualThread(() -> listeners.put(c, getEventListeners(logger, c))))
                .forEach(THREADS::add);

        for (var t : THREADS) {
            try {
                t.join();
            } catch (InterruptedException e) {
                t.interrupt();
            }
        }
    }

    private static List<EventListener> getEventListeners(Logger logger, Class<? extends ComponentCore> clazz) {
        List<EventListener> listeners = new ArrayList<>();
        for (Method method : clazz.getMethods()) {
            if (method.getParameterCount() == 1) {
                Class<?> param = method.getParameterTypes()[0];
                if (Event.class.isAssignableFrom(param)) {
                    Class<? extends Event> event = param.asSubclass(Event.class);
                    if (method.isAnnotationPresent(EventHandler.class)) {
                        listeners.add(new EventListener(logger, event, clazz, method,
                                method.getAnnotation(EventHandler.class), method.getAnnotation(EventFilter.class)));
                    }
                    else {
                        logger.warning("It seems " + clazz.getName() + " is trying to handle " + event.getName() + ", " +
                                "but it didn't have the @EventHander annotation on it, so it was skipped.");
                    }
                }
            }
        }
        return listeners;
    }

    public static List<EventListener> getListeners(Class<? extends ComponentCore> clazz) {
        return listeners.getOrDefault(clazz, new ArrayList<>());
    }
}
