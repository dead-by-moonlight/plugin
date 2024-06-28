package dev.gyongyosi.dbm.main.util;

import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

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
            f.setAccessible(true);
            if (injectAnnotation.value() == injectableType) {
                try {
                    f.set(holder, injectable);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(e);
                }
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
}
