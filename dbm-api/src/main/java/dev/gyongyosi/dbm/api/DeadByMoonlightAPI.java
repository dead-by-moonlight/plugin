package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.exception.AnnotationException;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.interfaces.reflect.*;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.ComponentTypeEnum;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.logging.Level;

public class DeadByMoonlightAPI {
    private static final Set<Class<? extends Annotation>> annotationSet = new LinkedHashSet<>();
    private static final Set<ComponentOwner> registeredComponentOwners = new HashSet<>();
    private static final Set<Class<? extends PerkCore>> perks = new HashSet<>();
    private static final List<Class<? extends Item>> items = new ArrayList<>();
    private static final Set<Class<? extends GameComponentCore>> gameComponents = new HashSet<>();
    private static final Set<Class<? extends StatusEffect>> statusEffects = new HashSet<>();
    private static final Set<Class<? extends WorldObjectCore>> worldObjects = new HashSet<>();

    private static final Map<Class<?>, ComponentOwner> componentOwnerMap = new HashMap<>();

    private static final String EMPTY_CONSTRUCTOR_WAS_NOT_FOUND = "'s empty constructor was not found.";

    static {
        annotationSet.add(InjectDbmPlayer.class);
        annotationSet.add(InjectGame.class);
        annotationSet.add(InjectPerk.class);
        annotationSet.add(InjectWorldObject.class);
        annotationSet.add(InjectLogger.class);
    }

    private DeadByMoonlightAPI() {

    }

    private static void addPerk(ComponentOwner owner, PerkConfig perkConfig) throws ConstructorException, AnnotationException {
        try {
            Class<PerkCore> perkClass = (Class<PerkCore>) Class.forName(perkConfig.getClassPath());
            perkClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.PERK, perkClass);
            perks.add(perkClass);
            componentOwnerMap.put(perkClass, owner);
            owner.getLogger().log(Level.INFO, "Perk successfully loaded: " + perkConfig.getDisplayName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(perkConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addItem(ComponentOwner owner, ItemConfig itemConfig) throws ConstructorException, AnnotationException {
        try {
            Class<Item> itemClass = (Class<Item>) Class.forName(itemConfig.getClassPath());
            itemClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.ITEM, itemClass);
            items.add(itemClass);
            componentOwnerMap.put(itemClass, owner);
            owner.getLogger().log(Level.INFO, "Item successfully loaded: " + itemClass.getSimpleName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(itemConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addGameComponent(ComponentOwner owner, GameComponentConfig gameComponentConfig) throws ConstructorException, AnnotationException {
        try {
            Class<GameComponentCore> gameComponentClass = (Class<GameComponentCore>) Class.forName(gameComponentConfig.getClassPath());
            gameComponentClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.GAME_COMPONENT, gameComponentClass);
            gameComponents.add(gameComponentClass);
            componentOwnerMap.put(gameComponentClass, owner);
            owner.getLogger().log(Level.INFO, "Game Component successfully loaded: " + gameComponentConfig.getDisplayName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(gameComponentConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Adds your custom Status Effect to the game.
     *
     * @param statusEffectClass Your Status Effect's class.
     */
    private static void addStatusEffect(ComponentOwner owner, Class<StatusEffect> statusEffectClass) throws ConstructorException, AnnotationException {
        try {
            statusEffectClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.STATUS_EFFECT, statusEffectClass);
            statusEffects.add(statusEffectClass);
            componentOwnerMap.put(statusEffectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(statusEffectClass.getSimpleName() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        }
    }

    private static void addWorldObject(ComponentOwner owner, WorldObjectConfig worldObjectConfig) throws ConstructorException, AnnotationException {
        try {
            Class<WorldObjectCore> worldObjectClass = (Class<WorldObjectCore>) Class.forName(worldObjectConfig.getClassPath());
            worldObjectClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.WORLD_OBJECT, worldObjectClass);
            worldObjects.add(worldObjectClass);
            componentOwnerMap.put(worldObjectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(worldObjectConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void checkAnnotations(ComponentTypeEnum type, Class<?> clazz) throws AnnotationException {
        var allowedAnnotationsList = type.getAllowedAnnotations();
        for (Field f : clazz.getDeclaredFields()) {
            var annList = annotationSet.stream().filter(f::isAnnotationPresent).toList();
            if (annList.isEmpty())
                continue;
            if (annList.size() > 1)
                throw new AnnotationException("Two annotations were found on one field: " + f.getName() + "; " + Arrays.toString(annList.toArray()));
            if (!allowedAnnotationsList.contains(annList.get(0)))
                throw new AnnotationException(annList.get(0).getName() + " is not allowed in class type of " + type);
        }
    }

    public static void registerComponentOwner(ComponentOwner owner) {
        if (registeredComponentOwners.contains(owner))
            throw new IllegalStateException("This ComponentOwner has already been registered.");

        owner.getLanguageFileList().forEach(LanguageManager::addLanguageFile);

        final var errorMsg = "There was an error while trying to load '{0}'.";

        List<PerkConfig> perkList = owner.getPerkConfigList();
        if (perkList != null) {
            perkList.forEach(c -> {
                try {
                    addPerk(owner, c);
                } catch (ConstructorException | AnnotationException e) {
                    owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                }
            });
        }

        List<ItemConfig> itemList = owner.getItemConfigList();
        if (itemList != null) {
            itemList.forEach(c -> {
                try {
                    addItem(owner, c);
                } catch (ConstructorException | AnnotationException e) {
                    owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                }
            });
        }

        List<GameComponentConfig> gameComponentList = owner.getGameComponentConfigList();
        if (gameComponentList != null) {
            gameComponentList.forEach(c -> {
                try {
                    addGameComponent(owner, c);
                } catch (ConstructorException | AnnotationException e) {
                    owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                }
            });
        }

        List<WorldObjectConfig> worldObjectList = owner.getWorldObjectConfigList();
        List<String> loaded = new ArrayList<>();
        if (worldObjectList != null) {
            worldObjectList.forEach(c -> {
                try {
                    addWorldObject(owner, c);
                    loaded.add(c.getDisplayName());
                } catch (ConstructorException | AnnotationException e) {
                    owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                }
            });
        }

        StringBuilder msg = new StringBuilder("World Objects successfully loaded: ");
        for (var wo : loaded)
            msg.append(wo).append(" ");
        owner.getLogger().log(Level.INFO, msg.toString());

        registeredComponentOwners.add(owner);
    }

    public static Optional<ComponentOwner> getOwner(Class<?> clazz) {
        return Optional.ofNullable(componentOwnerMap.get(clazz));
    }

    /**
     * Gets the list of Perks.
     *
     * @return A copy of the Perk list.
     */
    public static List<Class<? extends PerkCore>> getPerks() {
        return new ArrayList<>(perks);
    }

    /**
     * Gets the list of Items.
     *
     * @return A copy of the Item list.
     */
    public static List<Class<? extends Item>> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Gets the list of Game Components.
     *
     * @return A copy of the Game Component list.
     */
    public static List<Class<? extends GameComponentCore>> getGameComponents() {
        return new ArrayList<>(gameComponents);
    }

    public static List<Class<? extends StatusEffect>> getStatusEffects() {
        return new ArrayList<>(statusEffects);
    }

    public static List<Class<? extends WorldObjectCore>> getWorldObjects() {
        return new ArrayList<>(worldObjects);
    }

    public static List<PerkConfig> getPerkConfigs() {
        List<PerkConfig> list = new ArrayList<>();
        DeadByMoonlightAPI.getItems().stream()
                .map(DeadByMoonlightAPI::getOwner)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .map(ComponentOwner::getPerkConfigList)
                .forEach(list::addAll);
        return list;
    }

    public static List<ItemConfig> getItemConfigs() {
        List<ItemConfig> list = new ArrayList<>();
        DeadByMoonlightAPI.getItems().stream()
                .map(DeadByMoonlightAPI::getOwner)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .map(ComponentOwner::getItemConfigList)
                .forEach(list::addAll);
        return list;
    }

    public static List<WorldObjectConfig> getWorldObjectConfigs() {
        List<WorldObjectConfig> list = new ArrayList<>();
        DeadByMoonlightAPI.getWorldObjects().stream()
                .map(DeadByMoonlightAPI::getOwner)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .map(ComponentOwner::getWorldObjectConfigList)
                .forEach(list::addAll);
        return list;
    }

    public static List<GameComponentConfig> getGameComponentConfigs() {
        List<GameComponentConfig> list = new ArrayList<>();
        DeadByMoonlightAPI.getGameComponents().stream()
                .map(DeadByMoonlightAPI::getOwner)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .distinct()
                .map(ComponentOwner::getGameComponentConfigList)
                .forEach(list::addAll);
        return list;
    }

    public static List<String> getGlobalWorldObjectConfigKeys() {
        List<String> list = new ArrayList<>();
        DeadByMoonlightAPI.getWorldObjectConfigs().stream().map(WorldObjectConfig::getDefaultArenaGlobalConfig).map(Map::keySet).forEach(list::addAll);
        return list;
    }

    public static <T> T instantiateObject(Class<T> clazz) {
        try {
            return clazz.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new IllegalStateException("Couldn't instantiate class '" + clazz.getSimpleName() + "'.", e);
        }
    }
}
