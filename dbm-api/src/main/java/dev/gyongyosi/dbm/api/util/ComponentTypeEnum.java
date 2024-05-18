package dev.gyongyosi.dbm.api.util;

import dev.gyongyosi.dbm.api.interfaces.reflect.*;

import java.lang.annotation.Annotation;
import java.util.List;

public enum ComponentTypeEnum {
    WORLD_OBJECT(List.of(InjectGame.class, InjectWorldObject.class, InjectLogger.class)),
    PERK(List.of(InjectGame.class, InjectPerk.class, InjectDbmPlayer.class, InjectLogger.class)),
    ITEM(List.of(InjectGame.class, InjectDbmPlayer.class, InjectLogger.class)),
    GAME_COMPONENT(List.of(InjectGame.class, InjectLogger.class)),
    STATUS_EFFECT(List.of(InjectGame.class, InjectDbmPlayer.class, InjectLogger.class));

    private final List<Class<? extends Annotation>> allowedAnnotations;

    ComponentTypeEnum(List<Class<? extends Annotation>> allowedAnnotations) {
        this.allowedAnnotations = allowedAnnotations;
    }

    public List<Class<? extends Annotation>> getAllowedAnnotations() {
        return allowedAnnotations;
    }
}
