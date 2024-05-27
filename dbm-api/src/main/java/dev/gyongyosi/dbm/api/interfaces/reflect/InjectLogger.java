package dev.gyongyosi.dbm.api.interfaces.reflect;

import dev.gyongyosi.dbm.api.util.ComponentTypeEnum;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@Into({ComponentTypeEnum.GAME_COMPONENT, ComponentTypeEnum.WORLD_OBJECT, ComponentTypeEnum.PERK, ComponentTypeEnum.ITEM, ComponentTypeEnum.STATUS_EFFECT})
public @interface InjectLogger {
}
