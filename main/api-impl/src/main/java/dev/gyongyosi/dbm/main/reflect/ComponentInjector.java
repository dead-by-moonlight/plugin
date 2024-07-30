package dev.gyongyosi.dbm.main.reflect;

import dev.gyongyosi.dbm.api.reflect.Inject;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ComponentInjector {
    private ComponentInjector() {

    }

    public static void injectComponent(Object holder, Object injectable, InjectableTypeEnum injectableType) {
        for (Field f : getAllFields(new ArrayList<>(), holder.getClass())) {
            var injectAnnotation = f.getAnnotation(Inject.class);
            if (injectAnnotation == null)
                continue;
            var injectableTypeFromField = ReflectionHelper.getInjectableType(f);
            if (injectableTypeFromField == injectableType || (injectableTypeFromField == InjectableTypeEnum.DBM_PLAYER && injectableType.isPlayer())) {
                injectComponent(holder, injectable, f);
            }
        }
    }

    public static void injectComponent(Object holder, Object injectable, Field f) {
        try {
            f.setAccessible(true);
            f.set(holder, injectable);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<Field> getAllFields(List<Field> fields, Class<?> type) {
        fields.addAll(Arrays.asList(type.getDeclaredFields()));

        if (type.getSuperclass() != null) {
            getAllFields(fields, type.getSuperclass());
        }

        return fields;
    }
}
