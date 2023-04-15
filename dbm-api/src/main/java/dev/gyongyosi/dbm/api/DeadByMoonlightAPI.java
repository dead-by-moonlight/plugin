package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.language.LanguageManager;

import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.logging.Level;

public class DeadByMoonlightAPI {
    private static final Set<ComponentOwner> registeredComponentOwners = new HashSet<>();
    private static final Set<Class<? extends Perk>> perks = new HashSet<>();
    private static final List<Class<? extends Item>> items = new ArrayList<>();
    private static final Set<Class<? extends GameComponent>> gameComponents = new HashSet<>();
    private static final Set<Class<? extends StatusEffect>> statusEffects = new HashSet<>();
    private static final Set<Class<? extends WorldObject>> worldObjects = new HashSet<>();

    private static final Map<Class<?>, ComponentOwner> componentOwnerMap = new HashMap<>();


    private DeadByMoonlightAPI() {

    }

    private static void addPerk(ComponentOwner owner, PerkConfig perkConfig) throws ConstructorException {
        try {
            Class<Perk> perkClass = (Class<Perk>) Class.forName(perkConfig.getClassPath());
            perkClass.getConstructor();
            perks.add(perkClass);
            componentOwnerMap.put(perkClass, owner);
            owner.getLogger().log(Level.INFO, "Perk successfully loaded: " + perkConfig.getDisplayName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(perkConfig.getClassPath() + "'s empty constructor was not found.", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void addItem(ComponentOwner owner, ItemConfig itemConfig) throws ConstructorException{
        try {
            Class<Item> itemClass = (Class<Item>) Class.forName(itemConfig.getClassPath());
            itemClass.getConstructor();
            items.add(itemClass);
            componentOwnerMap.put(itemClass, owner);
            owner.getLogger().log(Level.INFO, "Item successfully loaded: " + itemClass.getSimpleName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(itemConfig.getClassPath() + "'s empty constructor was not found.", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void addGameComponent(ComponentOwner owner, GameComponentConfig gameComponentConfig) throws ConstructorException{
        try {
            Class<GameComponent> gameComponentClass = (Class<GameComponent>) Class.forName(gameComponentConfig.getClassPath());
            gameComponentClass.getConstructor();
            gameComponents.add(gameComponentClass);
            componentOwnerMap.put(gameComponentClass, owner);
            owner.getLogger().log(Level.INFO, "Game Component successfully loaded: " + gameComponentConfig.getDisplayName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(gameComponentConfig.getClassPath() + "'s empty constructor was not found.", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds your custom Status Effect to the game.
     * @param statusEffectClass Your Status Effect's class.
     */
    private static void addStatusEffect(ComponentOwner owner, Class<StatusEffect> statusEffectClass) throws ConstructorException{
        try {
            statusEffectClass.getConstructor();
            statusEffects.add(statusEffectClass);
            componentOwnerMap.put(statusEffectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(statusEffectClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
    }

    private static void addWorldObject(ComponentOwner owner, WorldObjectConfig worldObjectConfig) throws ConstructorException{
        try {
            Class<WorldObject> worldObjectClass = (Class<WorldObject>) Class.forName(worldObjectConfig.getClassPath());
            worldObjectClass.getConstructor();
            worldObjects.add(worldObjectClass);
            componentOwnerMap.put(worldObjectClass, owner);
            owner.getLogger().log(Level.INFO, "World Object successfully loaded: " + worldObjectConfig.getDisplayName());
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(worldObjectConfig.getClassPath() + "'s empty constructor was not found.", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static void registerComponentOwner(ComponentOwner owner) {
        if (registeredComponentOwners.contains(owner))
            throw new IllegalStateException("This ComponentOwner has already been registered.");

        owner.getLanguageFileList().forEach(LanguageManager::addLanguageFile);

        List<PerkConfig> perkList = owner.getPerkConfigList();
        if (perkList != null) {
            perkList.forEach(c -> {
                try {
                    addPerk(owner, c);
                } catch (ConstructorException e) {
                    owner.getLogger().log(Level.SEVERE, "There was an error while trying to load '" + c.getConfigName() + "'.", e);
                }
            });
        }

        List<ItemConfig> itemList = owner.getItemConfigList();
        if (itemList != null) {
            itemList.forEach(c -> {
                try {
                    addItem(owner, c);
                } catch (ConstructorException e) {
                    owner.getLogger().log(Level.SEVERE, "There was an error while trying to load '" + c.getConfigName() + "'.", e);
                }
            });
        }

        List<GameComponentConfig> gameComponentList = owner.getGameComponentConfigList();
        if (gameComponentList != null) {
            gameComponentList.forEach(c -> {
                try {
                    addGameComponent(owner, c);
                } catch (ConstructorException e) {
                    owner.getLogger().log(Level.SEVERE, "There was an error while trying to load '" + c.getConfigName() + "'.", e);
                }
            });
        }

        List<WorldObjectConfig> worldObjectList = owner.getWorldObjectConfigList();
        if (worldObjectList != null) {
            worldObjectList.forEach(c -> {
                try {
                    addWorldObject(owner, c);
                } catch (ConstructorException e) {
                    owner.getLogger().log(Level.SEVERE, "There was an error while trying to load '" + c.getConfigName() + "'.", e);
                }
            });
        }

        registeredComponentOwners.add(owner);
    }

    public static Optional<ComponentOwner> getOwner(Class<?> clazz) {
        return Optional.ofNullable(componentOwnerMap.get(clazz));
    }

    /**
     * Gets the list of Perks.
     * @return A copy of the Perk list.
     */
    public static List<Class<? extends Perk>> getPerks(){
        return new ArrayList<>(perks);
    }

    /**
     * Gets the list of Items.
     * @return A copy of the Item list.
     */
    public static List<Class<? extends Item>> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Gets the list of Game Components.
     * @return A copy of the Game Component list.
     */
    public static List<Class<? extends GameComponent>> getGameComponents(){
        return new ArrayList<>(gameComponents);
    }

    public static List<Class<? extends StatusEffect>> getStatusEffects() {
        return new ArrayList<>(statusEffects);
    }

    public static List<Class<? extends WorldObject>> getWorldObjects() {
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
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException("Couldn't instantiate class '" + clazz.getSimpleName() + "'.", e);
        }
    }
}
