package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.exception.AnnotationException;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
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
import java.util.logging.Logger;

public class DeadByMoonlightAPI {
    private static final Set<Class<? extends Annotation>> INJECT_ANNOTATION_SET = new LinkedHashSet<>();
    private static final Set<ComponentOwner> REGISTERED_COMPONENT_OWNERS = new HashSet<>();
    private static final Set<Class<? extends PerkCore>> PERKS = new HashSet<>();
    private static final Set<Class<? extends ItemCore>> ITEMS = new HashSet<>();
    private static final Set<Class<? extends GameComponentCore>> GAME_COMPONENTS = new HashSet<>();
    private static final Set<Class<? extends StatusEffect>> STATUS_EFFECTS = new HashSet<>();
    private static final Set<Class<? extends WorldObjectCore>> WORLD_OBJECTS = new HashSet<>();

    private static final Map<Class<?>, ComponentOwner> componentOwnerMap = new HashMap<>();

    private static final String EMPTY_CONSTRUCTOR_WAS_NOT_FOUND = "'s empty constructor was not found.";

    static {
        INJECT_ANNOTATION_SET.add(InjectDbmPlayer.class);
        INJECT_ANNOTATION_SET.add(InjectGame.class);
        INJECT_ANNOTATION_SET.add(InjectPerk.class);
        INJECT_ANNOTATION_SET.add(InjectWorldObject.class);
        INJECT_ANNOTATION_SET.add(InjectLogger.class);
        INJECT_ANNOTATION_SET.add(InjectItem.class);
    }

    private DeadByMoonlightAPI() {

    }

    public static Set<Class<? extends Annotation>> getInjectAnnotationSet() {
        return Collections.unmodifiableSet(INJECT_ANNOTATION_SET);
    }

    private static void addPerk(ComponentOwner owner, PerkConfig perkConfig) throws ConstructorException, AnnotationException {
        try {
            Class<PerkCore> perkClass = (Class<PerkCore>) Class.forName(perkConfig.getClassPath());
            if (PERKS.contains(perkClass)) {
                throw new IllegalStateException(perkClass.getName() + " is already registered.");
            }
            perkClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.PERK, perkClass);
            PERKS.add(perkClass);
            componentOwnerMap.put(perkClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(perkConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addItem(ComponentOwner owner, ItemConfig itemConfig) throws ConstructorException, AnnotationException {
        try {
            Class<ItemCore> itemClass = (Class<ItemCore>) Class.forName(itemConfig.getClassPath());
            if (ITEMS.contains(itemClass)) {
                throw new IllegalStateException(itemClass.getName() + " is already registered.");
            }
            itemClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.ITEM, itemClass);
            ITEMS.add(itemClass);
            componentOwnerMap.put(itemClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(itemConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void addGameComponent(ComponentOwner owner, GameComponentConfig gameComponentConfig) throws ConstructorException, AnnotationException {
        try {
            Class<GameComponentCore> gameComponentClass = (Class<GameComponentCore>) Class.forName(gameComponentConfig.getClassPath());
            if (GAME_COMPONENTS.contains(gameComponentClass)) {
                throw new IllegalStateException(gameComponentClass.getName() + " is already registered.");
            }
            gameComponentClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.GAME_COMPONENT, gameComponentClass);
            GAME_COMPONENTS.add(gameComponentClass);
            componentOwnerMap.put(gameComponentClass, owner);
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
            STATUS_EFFECTS.add(statusEffectClass);
            componentOwnerMap.put(statusEffectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(statusEffectClass.getSimpleName() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        }
    }

    private static void addWorldObject(ComponentOwner owner, WorldObjectConfig worldObjectConfig) throws ConstructorException, AnnotationException {
        try {
            Class<WorldObjectCore> worldObjectClass = (Class<WorldObjectCore>) Class.forName(worldObjectConfig.getClassPath());
            if (WORLD_OBJECTS.contains(worldObjectClass)) {
                throw new IllegalStateException(worldObjectClass.getName() + " is already registered.");
            }
            worldObjectClass.getConstructor();
            checkAnnotations(ComponentTypeEnum.WORLD_OBJECT, worldObjectClass);
            WORLD_OBJECTS.add(worldObjectClass);
            componentOwnerMap.put(worldObjectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(worldObjectConfig.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void checkAnnotations(ComponentTypeEnum type, Class<?> clazz) throws AnnotationException {
        for (Field f : clazz.getDeclaredFields()) {
            var annList = INJECT_ANNOTATION_SET.stream().filter(f::isAnnotationPresent).toList();
            if (annList.isEmpty())
                continue;
            if (annList.size() > 1)
                throw new AnnotationException("Two annotations were found on one field: " + f.getName() + "; " + Arrays.toString(annList.toArray()));

            var ann = annList.get(0);
            var into = ann.getAnnotation(Into.class);
            boolean found = false;
            for (var e : into.value()) {
                if (e == type) {
                    found = true;
                    break;
                }
            }
            if (!found)
                throw new AnnotationException(ann.getName() + " is not allowed in class type of " + type);
        }
    }

    public static void registerComponentOwner(ComponentOwner owner) {
        if (REGISTERED_COMPONENT_OWNERS.contains(owner))
            throw new IllegalStateException("This ComponentOwner has already been registered.");

        if (owner.getLanguageFileList() != null)
            owner.getLanguageFileList().forEach(LanguageManager::addLanguageFile);

        final var errorMsg = "There was an error while trying to load '%s'.";

        List<String> loaded = new ArrayList<>();
        List<PerkConfig> perkList = owner.getPerkConfigList();
        if (perkList != null) {
            perkList.stream()
                    .filter(CommonConfig::isEnabled)
                    .forEach(c -> {
                        try {
                            addPerk(owner, c);
                            loaded.add(c.getDisplayName());
                        } catch (Exception e) {
                            owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                        }
                    });
        }
        logLoaded(owner.getLogger(), "Perks", loaded);
        loaded.clear();

        List<ItemConfig> itemList = owner.getItemConfigList();
        if (itemList != null) {
            itemList.stream()
                    .filter(CommonConfig::isEnabled)
                    .forEach(c -> {
                        try {
                            addItem(owner, c);
                            loaded.add(c.getDisplayName());
                        } catch (ConstructorException | AnnotationException e) {
                            owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                        }
                    });
        }
        logLoaded(owner.getLogger(), "Items", loaded);
        loaded.clear();

        List<GameComponentConfig> gameComponentList = owner.getGameComponentConfigList();
        if (gameComponentList != null) {
            gameComponentList.stream()
                    .filter(CommonConfig::isEnabled)
                    .forEach(c -> {
                        try {
                            addGameComponent(owner, c);
                        } catch (ConstructorException | AnnotationException e) {
                            owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                        }
                    });
        }
        logLoaded(owner.getLogger(), "Game Components", loaded);
        loaded.clear();

        List<WorldObjectConfig> worldObjectList = owner.getWorldObjectConfigList();
        if (worldObjectList != null) {
            worldObjectList.stream()
                    .filter(CommonConfig::isEnabled)
                    .forEach(c -> {
                        try {
                            addWorldObject(owner, c);
                            loaded.add(c.getDisplayName());
                        } catch (ConstructorException | AnnotationException e) {
                            owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                        }
                    });
        }
        logLoaded(owner.getLogger(), "World Objects", loaded);
        loaded.clear();

        REGISTERED_COMPONENT_OWNERS.add(owner);
    }

    private static void logLoaded(Logger logger, String objectClass, List<String> loaded) {
        if (loaded.isEmpty()) {
            logger.log(Level.INFO, "No " + objectClass.toLowerCase() + " were loaded.");
        } else {
            StringBuilder msg = new StringBuilder(objectClass + " successfully loaded: ");
            for (var wo : loaded)
                msg.append(wo).append(", ");
            logger.log(Level.INFO, msg.substring(0, msg.length() - 2));
        }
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
        return new ArrayList<>(PERKS);
    }

    /**
     * Gets the list of Items.
     *
     * @return A copy of the Item list.
     */
    public static List<Class<? extends ItemCore>> getItems() {
        return new ArrayList<>(ITEMS);
    }

    /**
     * Gets the list of Game Components.
     *
     * @return A copy of the Game Component list.
     */
    public static List<Class<? extends GameComponentCore>> getGameComponents() {
        return new ArrayList<>(GAME_COMPONENTS);
    }

    public static List<Class<? extends StatusEffect>> getStatusEffects() {
        return new ArrayList<>(STATUS_EFFECTS);
    }

    public static List<Class<? extends WorldObjectCore>> getWorldObjects() {
        return new ArrayList<>(WORLD_OBJECTS);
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
