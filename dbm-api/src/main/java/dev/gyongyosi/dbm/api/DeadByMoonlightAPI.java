package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;

import java.util.*;

public class DeadByMoonlightAPI {
    private static final Set<Class<? extends Perk>> perks = new HashSet<>();
    private static final List<Class<? extends Item>> items = new ArrayList<>();
    private static final Set<Class<? extends GameComponent>> gameComponents = new HashSet<>();
    private static final Set<Class<? extends StatusEffect>> statusEffects = new HashSet<>();
    private static final Set<Class<? extends WorldObject>> worldObjects = new HashSet<>();

    private static final Map<Class<?>, ComponentOwner> componentOwnerMap = new HashMap<>();


    private DeadByMoonlightAPI() {

    }

    /**
     * Adds your awesome Perk to the mix!
     * @param perkClass Your Perk's class.
     */
    public static void addPerk(ComponentOwner owner, Class<Perk> perkClass) throws ConstructorException {
        try {
            perkClass.getConstructor();
            perks.add(perkClass);
            componentOwnerMap.put(perkClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(perkClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
    }

    /**
     * Adds your super useful Item to the game.
     * @param itemClass Your Item's class.
     */
    public static void addItem(ComponentOwner owner, Class<Item> itemClass) throws ConstructorException{
        try {
            itemClass.getConstructor();
            items.add(itemClass);
            componentOwnerMap.put(itemClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(itemClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
    }

    /**
     * Adds your game-changing Game Component to the game.
     * @param gameComponentClass Your Game Component's class.
     */
    public static void addGameComponent(ComponentOwner owner, Class<GameComponent> gameComponentClass) throws ConstructorException{
        try {
            gameComponentClass.getConstructor();
            gameComponents.add(gameComponentClass);
            componentOwnerMap.put(gameComponentClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(gameComponentClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
    }

    /**
     * Adds your custom Status Effect to the game.
     * @param statusEffectClass Your Status Effect's class.
     */
    public static void addStatusEffect(ComponentOwner owner, Class<StatusEffect> statusEffectClass) throws ConstructorException{
        try {
            statusEffectClass.getConstructor();
            statusEffects.add(statusEffectClass);
            componentOwnerMap.put(statusEffectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(statusEffectClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
    }

    /**
     * Adds your Arena-altering World Object to the game.
     * @param worldObjectClass Your WorldObject's class.
     */
    public static void addWorldObject(ComponentOwner owner, Class<? extends WorldObject> worldObjectClass) throws ConstructorException{
        try {
            worldObjectClass.getConstructor();
            worldObjects.add(worldObjectClass);
            componentOwnerMap.put(worldObjectClass, owner);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(worldObjectClass.getSimpleName() + "'s empty constructor was not found.", e);
        }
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
}
