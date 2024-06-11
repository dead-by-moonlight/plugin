package dev.gyongyosi.dbm.api.interfaces.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Used to identify methods that handle Dead by Moonlight events. These methods must be public void methods that only take the Event object as the parameter.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EventHandler {
    /**
     * Defines the priority of the event.
     * The lower this number is,
     * the later it is going to be executed.
     *
     * @return the priority
     */
    int priority() default 0;

    // TODO: use
    boolean ignoreCancelled() default false;
}