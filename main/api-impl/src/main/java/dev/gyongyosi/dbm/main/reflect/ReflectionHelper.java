package dev.gyongyosi.dbm.main.reflect;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkItemImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;

public class ReflectionHelper {

    private ReflectionHelper() {
    }

    public static InjectableTypeEnum getInjectableType(Field f) {
        if (f.getType().isArray() || f.getType().isEnum() || f.getType().isRecord()) {
            throw new IllegalArgumentException("Arrays, enums and records are not supported. " +
                    "(" + f.getType().getName() + ")");
        }
        if (f.getType().isAssignableFrom(Logger.class)) {
            return InjectableTypeEnum.LOGGER;
        } else if (f.getType().isAssignableFrom(Trial.class)) {
            return InjectableTypeEnum.GAME;
        } else if (f.getType().isAssignableFrom(Killer.class)) {
            return InjectableTypeEnum.KILLER;
        } else if (f.getType().isAssignableFrom(Survivor.class)) {
            return InjectableTypeEnum.SURVIVOR;
        } else if (f.getType().isAssignableFrom(DbmPlayer.class)) {
            return InjectableTypeEnum.DBM_PLAYER;
        } else if (f.getType().isAssignableFrom(Perk.class)) {
            return InjectableTypeEnum.PERK;
        } else if (f.getType().isAssignableFrom(Item.class)) {
            return InjectableTypeEnum.ITEM;
        } else if (f.getType().isAssignableFrom(WorldObject.class)) {
            return InjectableTypeEnum.WORLD_OBJECT;
        } else if (f.getType().isAssignableFrom(GameComponent.class)) {
            return InjectableTypeEnum.GAME_COMPONENT;
        } else if (f.getType().isAssignableFrom(StatusEffect.class)) {
            return InjectableTypeEnum.STATUS_EFFECT;
        } else if (f.getType().isAssignableFrom(Totem.class)) {
            return InjectableTypeEnum.TOTEM;
        } else if (f.getType().isAssignableFrom(String.class) || f.getType().isAssignableFrom(Number.class)
                || f.getType().isAssignableFrom(Boolean.class) || f.getType().isPrimitive()) {
            return InjectableTypeEnum.CONFIGURATION;
        } else throw new IllegalArgumentException("Unknown type: " + f.getType().getName());
    }

    public static ComponentTypeEnum getTypeFromConfig(Class<? extends ComponentConfig> clazz) {
        if (ItemConfig.class.isAssignableFrom(clazz)) {
            return ComponentTypeEnum.ITEM;
        } else if (PerkConfig.class.isAssignableFrom(clazz)) {
            return ComponentTypeEnum.PERK;
        } else if (StatusEffectConfig.class.isAssignableFrom(clazz)) {
            return ComponentTypeEnum.STATUS_EFFECT;
        } else if (WorldObjectConfig.class.isAssignableFrom(clazz)) {
            return ComponentTypeEnum.WORLD_OBJECT;
        } else if (GameComponentConfig.class.isAssignableFrom(clazz)) {
            return ComponentTypeEnum.GAME_COMPONENT;
        } else throw new IllegalArgumentException("Could not determine ComponentTypeEnum from class " + clazz.getName());
    }

    public static <T extends PerkCore> PerkImpl<T> createPerk(Class<T> perkClass, DbmPlayerImpl user) {
        var perk = new PerkImpl<>(perkClass);
        perk.setPerkItem(new PerkItemImpl(perk.getDisplayName()));
        perk.setDbmPlayer(user);
        return perk;
    }

    public static <T extends ComponentCore> T instantiateCore(Class<T> clazz) {
        try {
            return clazz.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new IllegalStateException("Couldn't instantiate class '" + clazz.getSimpleName() + "'.", e);
        }
    }

    public static List<Field> getAllFields(List<Field> fields, Class<?> type) {
        fields.addAll(Arrays.asList(type.getDeclaredFields()));

        if (type.getSuperclass() != null) {
            getAllFields(fields, type.getSuperclass());
        }

        return fields;
    }
}
