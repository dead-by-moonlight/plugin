package dev.gyongyosi.dbm.api.interfaces.reflect;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface InjectDbmPlayer {
    boolean isKiller() default false;

    boolean isSurvivor() default false;
}
