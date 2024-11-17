package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.event.WorldObjectEvent;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.exception.AnnotationException;
import dev.gyongyosi.dbm.main.exception.ConstructorException;
import dev.gyongyosi.dbm.main.exception.InterfaceImplementationException;
import dev.gyongyosi.dbm.main.game.player.PerkCache;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.main.reflect.ComponentTypeEnum;
import dev.gyongyosi.dbm.main.reflect.InjectableTypeEnum;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class AbstractApi implements DeadByMoonlightApi {
    protected static final LanguageManagerImpl LANGUAGE_MANAGER = new LanguageManagerImpl();
    protected static final Set<Class<? extends ComponentConfig>> AVAILABLE_CONFIG_CLASSES = Set.of(PerkConfig.class, ItemConfig.class, GameComponentConfig.class, WorldObjectConfig.class, StatusEffectConfig.class);
    protected static final Set<Extension> REGISTERED_EXTENSION = new HashSet<>();
    private static final Map<Extension, Queue<Class<? extends ComponentCore>>> REGISTERED_COMPONENTS = new ConcurrentHashMap<>();
    private static final Map<Class<? extends ComponentCore>, Extension> COMPONENT_EXTENSION_MAP = new ConcurrentHashMap<>();
    private static final Map<Class<? extends ComponentCore>, ComponentConfig> COMPONENT_CONFIGS = new ConcurrentHashMap<>();
    private static final Map<Class<? extends ComponentConfig>, String> NAME_MAP = new HashMap<>();
    private static final Map<Class<? extends PerkCore>, List<Field>> PERK_TOTEM_MAP = new ConcurrentHashMap<>();

    private static final String EMPTY_CONSTRUCTOR_WAS_NOT_FOUND = "'s empty constructor was not found.";
    protected boolean finalized = false;
    private final Version apiVersion;
    private final PerkCache perkCache;

    static {
        NAME_MAP.put(PerkConfig.class, "Perks");
        NAME_MAP.put(ItemConfig.class, "Items");
        NAME_MAP.put(GameComponentConfig.class, "Game Components");
        NAME_MAP.put(WorldObjectConfig.class, "World Objects");
        NAME_MAP.put(StatusEffectConfig.class, "Status Effects");
    }

    protected AbstractApi(Version apiVersion, PerkCache perkCache) {
        this.apiVersion = apiVersion;
        this.perkCache = perkCache;
    }

    public abstract void setFinalized();

    @Override
    public LanguageManager getLanguageManager() {
        return LANGUAGE_MANAGER;
    }

    protected  <T extends ComponentConfig> void loadComponentsOfType(Extension extension, Class<T> clazz) {
        final var errorMsg = "There was an error while trying to load '%s'.";
        List<String> loaded = new ArrayList<>();
        List<String> notLoaded = new ArrayList<>();
        List<T> configs = extension.getConfigsOfType(clazz);
        if (configs != null) {
            for (T c : configs) {
                if (c.isEnabled()) {
                    try {
                        addComponent(extension, c);
                        loaded.add(c.getDisplayName());
                    } catch (Exception e) {
                        extension.getLogger().log(Level.SEVERE, String.format(errorMsg, c.getConfigName()), e);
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
        logLoaded(extension.getLogger(), clazz, loaded);
        logNotLoaded(extension.getLogger(), clazz, notLoaded);
    }

    private void logLoaded(Logger logger, Class<? extends ComponentConfig> clazz, List<String> loaded) {
        String objectClass = NAME_MAP.get(clazz);
        if (loaded.isEmpty()) {
            logger.log(Level.INFO, "No {0} were loaded.", objectClass);
        } else {
            StringBuilder msg = new StringBuilder(objectClass + " successfully loaded: ");
            for (var c : loaded)
                msg.append(c).append(", ");
            logger.log(Level.INFO, "{0}", msg.substring(0, msg.length() - 2));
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
        logger.log(Level.WARNING, "{0}", msg.substring(0, msg.length() - 2));
    }

    @Override
    public Optional<Extension> getExtensionOf(Class<? extends ComponentCore> coreClass) {
        var owner = COMPONENT_EXTENSION_MAP.get(coreClass);
        if (owner != null)
            return Optional.of(owner);
        var implementation = COMPONENT_EXTENSION_MAP.keySet().stream()
                .filter(coreClass::isAssignableFrom)
                .findFirst();
        return implementation.map(COMPONENT_EXTENSION_MAP::get);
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
        for (var owner : REGISTERED_EXTENSION) {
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
        for (var owner : REGISTERED_EXTENSION) {
            var components = REGISTERED_COMPONENTS.get(owner);
            if (components != null) {
                components.stream().filter(clazz::isAssignableFrom)
                        .map(c -> (Class<T>)c)
                        .forEach(result::add);
            }
        }
        return result;
    }

    @Override
    public <T extends ComponentConfig> List<T> getConfigsOfType(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (var owner : REGISTERED_EXTENSION) {
            result.addAll(owner.getConfigsOfType(clazz));
        }
        return result;
    }

    @Override
    public Version getApiVersion() {
        return apiVersion;
    }

    public List<Field> getTotemFields(Class<? extends PerkCore> clazz) {
        if (PERK_TOTEM_MAP.containsKey(clazz))
            return new ArrayList<>(PERK_TOTEM_MAP.get(clazz));
        else return List.of();
    }

    private <T extends ComponentConfig> void addComponent(Extension owner, T config) throws ConstructorException,
            AnnotationException, InterfaceImplementationException {
        try {
            var coreClazz = getClassForName(config.getClassPath(), config.getCoreType());
            if (getComponentsOfType(config.getCoreType()).contains(coreClazz)) {
                throw new IllegalStateException(coreClazz.getName() + " is already registered.");
            }
            coreClazz.getConstructor();
            checkAnnotations(owner.getLogger(), config, coreClazz);
            analyze(coreClazz);
            var list = REGISTERED_COMPONENTS.computeIfAbsent(owner, k -> new ConcurrentLinkedQueue<>());
            list.add(coreClazz);
            COMPONENT_EXTENSION_MAP.put(coreClazz, owner);
            COMPONENT_CONFIGS.put(coreClazz, config);
        } catch (NoSuchMethodException e) {
            throw new ConstructorException(config.getClassPath() + EMPTY_CONSTRUCTOR_WAS_NOT_FOUND, e);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(e);
        } catch (ClassCastException e) {
            throw new InterfaceImplementationException(config.getClassPath() + " does not implement the required Core interface.", e);
        }
    }

    private void checkAnnotations(Logger logger, ComponentConfig config, Class<?> clazz) throws AnnotationException {
        for (Field f : clazz.getDeclaredFields()) {
            var injectAnnotation = f.getAnnotation(Inject.class);
            if (injectAnnotation == null)
                continue;

            var injectableType = ReflectionHelper.getInjectableType(f);
            ComponentTypeEnum componentTypeEnum;
            try {
                componentTypeEnum = ReflectionHelper.getTypeFromConfig(config.getClass());
            } catch (Exception e) {
                throw new AnnotationException("Could not determine component type.", e);
            }
            if (!injectableType.getInjectable().contains(componentTypeEnum))
                throw new AnnotationException(injectableType + " is not allowed in class type of " + componentTypeEnum);
        }

        for (Method m : clazz.getMethods()) {
            if (m.getParameterCount() == 1) {
                final var paramClass = m.getParameterTypes()[0];
                if (Event.class.isAssignableFrom(paramClass)) {
                    final var handlerAnnotation = m.getAnnotation(EventHandler.class);
                    if (handlerAnnotation == null) {
                        logger.warning("Method '" + m.getName() + "' seems like an event handler method, but it "
                        + "does not have the @dev.gyongyosi.dbm.api.event.EventHandler annotation, therefore it will not handle the Event.");
                    } else {
                        final var filterAnnotation = m.getAnnotation(EventFilter.class);
                        if (filterAnnotation != null && filterAnnotation.target() != TargetEnum.ALL
                                && !PlayerEvent.class.isAssignableFrom(paramClass)
                                && !WorldObjectEvent.class.isAssignableFrom(paramClass)) {
                            throw new AnnotationException("Method '" + m.getName() + "': Event '"
                                    + paramClass.getName() + "' has no target, therefore you cannot filter by target.");
                        }
                    }
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private void analyze(Class<?> clazz) {
        if (PerkCore.class.isAssignableFrom(clazz)) {
            analyzePerk((Class<? extends PerkCore>) clazz);
        }
    }

    private void analyzePerk(Class<? extends PerkCore> clazz) {
        List<Field> totemFields = new ArrayList<>();
        for (Field f : clazz.getDeclaredFields()) {
            var injectAnnotation = f.getAnnotation(Inject.class);
            if (injectAnnotation == null)
                continue;

            var injectableType = ReflectionHelper.getInjectableType(f);
            if (injectableType == InjectableTypeEnum.TOTEM)
                totemFields.add(f);
        }
        if (!totemFields.isEmpty())
            PERK_TOTEM_MAP.put(clazz, totemFields);
    }

    @SuppressWarnings("unchecked")
    private <T> Class<T> getClassForName(String className, Class<T> type) throws ClassNotFoundException {
        Class<?> rawClass = Class.forName(className);

        if (!type.isAssignableFrom(rawClass)) {
            throw new ClassCastException("Cannot cast " + rawClass.getName() + " to " + type.getName());
        }

        return (Class<T>) rawClass;
    }

    public PerkCache getPerkCache() {
        return perkCache;
    }
}
