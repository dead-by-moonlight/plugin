package dev.gyongyosi.dbm.api.interfaces.reflect;

import dev.gyongyosi.dbm.api.util.ComponentTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Into({ComponentTypeEnum.PERK, ComponentTypeEnum.STATUS_EFFECT})
public @interface InjectDbmPlayer {
    boolean isKiller() default false;

    boolean isSurvivor() default false;
}
