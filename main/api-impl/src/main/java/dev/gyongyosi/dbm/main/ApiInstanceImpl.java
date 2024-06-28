package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.ApiInstance;
import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.exception.AnnotationException;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.exception.InterfaceImplementationException;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ApiInstanceImpl implements ApiInstance {
    private static final Set<Class<? extends ComponentConfig>> AVAILABLE_CONFIG_CLASSES = Set.of(PerkConfig.class, ItemConfig.class, GameComponentConfig.class, WorldObjectConfig.class, StatusEffectConfig.class);
    private static final Set<ComponentOwner> REGISTERED_COMPONENT_OWNERS = new HashSet<>();
    private static final Map<ComponentOwner, List<Class<? extends ComponentCore>>> REGISTERED_COMPONENTS = new HashMap<>();
    private static final Map<Class<? extends ComponentCore>, ComponentOwner> COMPONENT_OWNER_MAP = new HashMap<>();
    private static final Map<Class<? extends ComponentCore>, ComponentConfig> COMPONENT_CONFIGS = new HashMap<>();
    private static final Map<Class<? extends ComponentConfig>, String> NAME_MAP = new HashMap<>();

    private static final String EMPTY_CONSTRUCTOR_WAS_NOT_FOUND = "'s empty constructor was not found.";
    private static boolean finalized = false;

    static {
        NAME_MAP.put(PerkConfig.class, "Perks");
        NAME_MAP.put(ItemConfig.class, "Items");
        NAME_MAP.put(GameComponentConfig.class, "Game Components");
        NAME_MAP.put(WorldObjectConfig.class, "World Objects");
        NAME_MAP.put(StatusEffectConfig.class, "Status Effects");
    }

    @Override
    public void registerComponentOwner(ComponentOwner owner) {
        if (finalized)
            throw new IllegalStateException("Dead by Moonlight API has been finalized, " +
                    "try calling this method sooner in the initialization process.");
        if (REGISTERED_COMPONENT_OWNERS.contains(owner))
            throw new IllegalStateException("This ComponentOwner has already been registered.");

        if (owner.getLanguageFileList() != null)
            owner.getLanguageFileList().forEach(LanguageManager::addLanguageFile);

        AVAILABLE_CONFIG_CLASSES.forEach(c -> loadComponentsOfType(owner, c));

        REGISTERED_COMPONENT_OWNERS.add(owner);
    }

    public void setFinalized() {
        finalized = true;
    }

    private <T extends ComponentConfig> void loadComponentsOfType(ComponentOwner owner, Class<T> clazz) {
        final var errorMsg = "There was an error while trying to load '%s'.";
        List<String> loaded = new ArrayList<>();
        List<String> notLoaded = new ArrayList<>();
        List<T> configs = owner.getConfigsOfType(clazz);
        if (configs != null) {
            for (T c : configs) {
                if (c.isEnabled()) {
                    try {
                        addComponent(owner, c);
                        loaded.add(c.getDisplayName());
                    } catch (Exception e) {
                        owner.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
                        try {
                            var field = clazz.getSuperclass().getDeclaredField("isLoaded");
                            field.setAccessible(true);
                            field.set(c, false);
                        } catch (IllegalAccessException | NoSuchFieldException ex) {
                            throw new IllegalStateException(ex);
                        } finally {
                            notLoaded.add(c.getDisplayName());
                        }
                    }
                }
            }
        }
        logLoaded(owner.getLogger(), clazz, loaded);
        logNotLoaded(owner.getLogger(), clazz, notLoaded);
    }

    private void logLoaded(Logger logger, Class<? extends ComponentConfig> clazz, List<String> loaded) {
        String objectClass = NAME_MAP.get(clazz);
        if (loaded.isEmpty()) {
            logger.log(Level.INFO, "No " + objectClass + " were loaded.");
        } else {
            StringBuilder msg = new StringBuilder(objectClass + " successfully loaded: ");
            for (var c : loaded)
                msg.append(c).append(", ");
            logger.log(Level.INFO, msg.substring(0, msg.length() - 2));
        }
    }

    private void logNotLoaded(Logger logger, Class<? extends ComponentConfig> clazz, List<String> notLoaded) {
        if (notLoaded.isEmpty()) {
            return;
        }
        String objectClass = NAME_MAP.get(clazz);
        StringBuilder msg = new StringBuilder(objectClass + " loading failed: ");
        for (var c : notLoaded)
            msg.append(c).append(", ");
        logger.log(Level.WARNING, msg.substring(0, msg.length() - 2));
    }

    @Override
    public Optional<ComponentOwner> getOwnerOf(Class<? extends ComponentCore> coreClass) {
        var owner = COMPONENT_OWNER_MAP.get(coreClass);
        if (owner != null)
            return Optional.of(owner);
        var implementation = COMPONENT_OWNER_MAP.keySet().stream()
                .filter(coreClass::isAssignableFrom)
                .findFirst();
        return implementation.map(COMPONENT_OWNER_MAP::get);
    }

    @Override
    public Optional<ComponentConfig> getConfigOfCore(Class<? extends ComponentCore> coreClass) {
        var c = COMPONENT_CONFIGS.get(coreClass);
        if (c != null)
            return Optional.of(c);
        var implementation = COMPONENT_CONFIGS.keySet().stream()
                .filter(coreClass::isAssignableFrom)
                .findFirst();
        return implementation.map(COMPONENT_CONFIGS::get);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Class<ComponentCore>> getComponents() {
        List<Class<ComponentCore>> result = new ArrayList<>();
        for (var owner : REGISTERED_COMPONENT_OWNERS) {
            var components = REGISTERED_COMPONENTS.get(owner);
            if (components != null) {
                for (var component : components) {
                    result.add((Class<ComponentCore>) component);
                }
            }
        }
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentCore> List<Class<T>> getComponentsOfType(Class<T> clazz) {
        List<Class<T>> result = new ArrayList<>();
        for (var owner : REGISTERED_COMPONENT_OWNERS) {
            var components = REGISTERED_COMPONENTS.get(owner);
            if (components != null) {
                for (var component : components) {
                    if (clazz.isAssignableFrom(component)) {
                        result.add((Class<T>) component);
                    }
                }
            }
        }
        return result;
    }

    @Override
    public <T extends ComponentConfig> List<T> getConfigsOfType(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (var owner : REGISTERED_COMPONENT_OWNERS) {
            result.addAll(owner.getConfigsOfType(clazz));
        }
        return result;
    }

    @Override
    public <T extends ComponentCore> T instantiateCore(Class<T> clazz) {
        try {
            return clazz.getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            throw new IllegalStateException("Couldn't instantiate class '" + clazz.getSimpleName() + "'.", e);
        }
    }

    private <T extends ComponentConfig> void addComponent(ComponentOwner owner, T config) throws ConstructorException,
            AnnotationException, InterfaceImplementationException {
        try {
            var coreClazz = getClassForName(config.getClassPath(), config.getCoreType());
            if (getComponentsOfType(config.getCoreType()).contains(coreClazz)) {
                throw new IllegalStateException(coreClazz.getName() + " is already registered.");
            }
            coreClazz.getConstructor();
            checkAnnotations(config, coreClazz);
            var list = REGISTERED_COMPONENTS.computeIfAbsent(owner, k -> new ArrayList<>());
            list.add(coreClazz);
            COMPONENT_OWNER_MAP.put(coreClazz, owner);
            COMPONENT_CONFIGS.put(coreClazz, config);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(config.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        } catch (ClassCastException e) {
            throw new InterfaceImplementationException(config.getClassPath() + " does not implement the required Core interface.", e);
        }
    }

    private void checkAnnotations(ComponentConfig config, Class<?> clazz) throws AnnotationException {
        for (Field f : clazz.getDeclaredFields()) {
            var injectAnnotation = f.getAnnotation(Inject.class);
            if (injectAnnotation == null)
                continue;

            if (!injectAnnotation.value().getInjectable().contains(config.getComponentType()))
                throw new AnnotationException(injectAnnotation.value() + " is not allowed in class type of " + config.getComponentType());
        }
    }

    @SuppressWarnings("unchecked")
    private <T> Class<T> getClassForName(String className, Class<T> type) throws ClassNotFoundException {
        Class<?> rawClass = Class.forName(className);

        if (!type.isAssignableFrom(rawClass)) {
            throw new ClassCastException("Cannot cast " + rawClass.getName() + " to " + type.getName());
        }

        return (Class<T>) rawClass;
    }
}
