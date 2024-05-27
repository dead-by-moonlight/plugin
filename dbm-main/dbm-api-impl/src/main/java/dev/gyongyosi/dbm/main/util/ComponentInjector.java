package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.interfaces.reflect.*;
import dev.gyongyosi.dbm.main.game.GameImpl;
import dev.gyongyosi.dbm.main.game.ItemImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public class ComponentInjector {
    private ComponentInjector() {

    }

    public static void injectComponent(Object component, GameImpl gameImpl, DbmPlayerImpl dbmPlayerImpl, PerkImpl<?> perkImpl, WorldObjectImpl<?> worldObjectImpl, ItemImpl<?> itemImpl, Logger logger) {
        for (Field f : getAllFields(new ArrayList<>(), component.getClass())) {
            var annList = DeadByMoonlightAPI.getInjectAnnotationSet().stream().filter(f::isAnnotationPresent).toList();
            if (annList.isEmpty())
                continue;
            f.setAccessible(true);
            var annClass = annList.get(0);
            var annotation = f.getAnnotation(annClass);
            try {
                if (annClass.equals(InjectDbmPlayer.class)) {
                    injectDbmPlayer(component, f, (InjectDbmPlayer) annotation, dbmPlayerImpl);
                } else if (annClass.equals(InjectPerk.class)) {
                    f.set(component, perkImpl);
                } else if (annClass.equals(InjectWorldObject.class)) {
                    f.set(component, worldObjectImpl);
                } else if (annClass.equals(InjectGame.class)) {
                    f.set(component, gameImpl);
                } else if (annClass.equals(InjectLogger.class)) {
                    f.set(component, logger);
                } else if (annClass.equals(InjectItem.class)) {
                    f.set(component, itemImpl);
                } else throw new IllegalArgumentException("Unknown annotation: " + annClass.getSimpleName());
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static List<Field> getAllFields(List<Field> fields, Class<?> type) {
        fields.addAll(Arrays.asList(type.getDeclaredFields()));

        if (type.getSuperclass() != null) {
            getAllFields(fields, type.getSuperclass());
        }

        return fields;
    }

    private static void injectDbmPlayer(Object component, Field field, InjectDbmPlayer annotation, DbmPlayerImpl dbmPlayerImpl) throws IllegalAccessException {
        if ((annotation.isKiller() && dbmPlayerImpl instanceof KillerImpl) || (annotation.isSurvivor() && dbmPlayerImpl instanceof SurvivorImpl))
            field.set(component, dbmPlayerImpl);
    }
}
