package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.exception.AnnotationException;
import dev.gyongyosi.dbm.main.game.player.PerkCache;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.main.reflect.InjectableTypeEnum;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class AbstractApi implements DeadByMoonlightApi {
    private static final List<Class<? extends ComponentConfig>> CONFIG_TYPES =
            List.of(PerkConfig.class, ItemConfig.class, GameComponentConfig.class,
                    WorldObjectConfig.class, StatusEffectConfig.class);

    private final Object registrationLock = new Object();
    private final List<Extension> pendingExtensions = new ArrayList<>();
    private boolean acceptingRegistrations = true;
    private volatile Registry registry = new Registry(List.of(), Map.of(), List.of(), Map.of());

    private final LanguageManagerImpl languageManager = new LanguageManagerImpl(() -> registry.languageFiles());
    private final Version apiVersion;
    private final PerkCache perkCache;
    private final boolean parallel;

    protected AbstractApi(Version apiVersion, PerkCache perkCache, boolean parallel) {
        this.apiVersion = apiVersion;
        this.perkCache = perkCache;
        this.parallel = parallel;
    }

    @Override
    public final void registerExtension(Extension extension) {
        synchronized (registrationLock) {
            if (!acceptingRegistrations) {
                throw new IllegalStateException("Dead by Moonlight API has been finalized, "
                        + "try calling this method sooner in the initialization process.");
            }
            if (pendingExtensions.contains(extension) || registry.extensions().contains(extension)) {
                throw new IllegalArgumentException("This ComponentOwner has already been registered.");
            }
            pendingExtensions.add(extension);
        }

        Logger logger;
        List<RegistrationFailure> failures;
        try {
            logger = extension.getLogger();
            var languageFiles = collectLanguageFiles(extension);
            var results = validate(extension, logger);
            failures = publish(extension, results, languageFiles);
        } finally {
            synchronized (registrationLock) {
                pendingExtensions.removeIf(pending -> pending == extension);
                registrationLock.notifyAll();
            }
        }
        for (var failure : failures) {
            logger.log(Level.SEVERE, "Could not register " + failure.config().getConfigName(), failure.cause());
        }
    }

    public final void setFinalized() {
        boolean interrupted = false;
        synchronized (registrationLock) {
            acceptingRegistrations = false;
            while (!pendingExtensions.isEmpty()) {
                try {
                    registrationLock.wait();
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
        }
        if (interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static Map<Locale, List<LanguageFile>> collectLanguageFiles(Extension extension) {
        var filesByLocale = new LinkedHashMap<Locale, List<LanguageFile>>();
        var files = extension.getLanguageFileList();
        if (files != null) {
            for (var file : List.copyOf(files)) {
                filesByLocale.computeIfAbsent(file.getLanguage(), locale -> new ArrayList<>()).add(file);
            }
        }
        return filesByLocale;
    }

    private List<ValidationResult> validate(Extension extension, Logger logger) {
        var configsByType = new ArrayList<List<? extends ComponentConfig>>();
        for (var type : CONFIG_TYPES) {
            var configs = extension.getConfigsOfType(type);
            configsByType.add(configs == null ? List.of() : List.copyOf(configs));
        }
        if (!parallel) {
            return configsByType.stream().flatMap(configs -> configs.stream().map(config -> validate(config, logger))).toList();
        }
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var tasks = configsByType.stream()
                    .map(configs -> CompletableFuture.supplyAsync(
                            () -> configs.stream().map(config -> validate(config, logger)).toList(), executor))
                    .toList();
            return tasks.stream().flatMap(task -> task.join().stream()).toList();
        }
    }

    private static ValidationResult validate(ComponentConfig config, Logger logger) {
        try {
            if (!config.isEnabled()) {
                return new ValidationResult(config, null, null);
            }
            var coreClass = Class.forName(config.getClassPath(), false, AbstractApi.class.getClassLoader())
                    .asSubclass(config.getCoreType());
            coreClass.getConstructor();
            var totemFields = new ArrayList<Field>();
            for (var field : coreClass.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Inject.class)) {
                    continue;
                }
                var injectableType = ReflectionHelper.getInjectableType(field);
                if (!injectableType.getInjectable().contains(ReflectionHelper.getTypeFromConfig(config.getClass()))) {
                    throw new AnnotationException(injectableType + " is not allowed in " + config.getConfigName());
                }
                if (injectableType == InjectableTypeEnum.TOTEM) {
                    totemFields.add(field);
                }
            }
            var handlers = EventListenerManager.inspect(logger, coreClass);
            return new ValidationResult(config,
                    new ComponentMetadata(coreClass, List.copyOf(totemFields), handlers), null);
        } catch (Exception | LinkageError e) {
            return new ValidationResult(config, null, e);
        }
    }

    private List<RegistrationFailure> publish(Extension extension, List<ValidationResult> results,
                                               Map<Locale, List<LanguageFile>> languageFiles) {
        var failures = new ArrayList<RegistrationFailure>();
        synchronized (registrationLock) {
            var components = new LinkedHashMap<>(registry.components());
            var configs = new ArrayList<>(registry.configs());
            for (var result : results) {
                var metadata = result.metadata();
                var failure = result.failure();
                if (metadata != null) {
                    var existing = components.putIfAbsent(metadata.coreClass(),
                            new RegisteredComponent(extension, result.config(), metadata));
                    if (existing != null) {
                        failure = new IllegalStateException(metadata.coreClass().getName() + " is already registered.");
                    }
                }
                if (failure == null) {
                    configs.add(result.config());
                } else {
                    configs.add(disabledCopy(result.config()));
                    failures.add(new RegistrationFailure(result.config(), failure));
                }
            }
            var extensions = new ArrayList<>(registry.extensions());
            extensions.add(extension);
            var files = new LinkedHashMap<>(registry.languageFiles());
            languageFiles.forEach((locale, additions) -> {
                var combined = new ArrayList<>(files.getOrDefault(locale, List.of()));
                combined.addAll(additions);
                files.put(locale, List.copyOf(combined));
            });
            registry = new Registry(List.copyOf(extensions), Collections.unmodifiableMap(components),
                    List.copyOf(configs), Collections.unmodifiableMap(files));
        }
        return failures;
    }

    // Keep diagnostics disabled without mutating a config another API instance might accept.
    private static ComponentConfig disabledCopy(ComponentConfig config) {
        try {
            var configMap = ComponentConfig.class.getDeclaredField("configMap");
            configMap.setAccessible(true);
            var name = config.getConfigName();
            var copy = config.getClass().getConstructor(String.class, Map.class)
                    .newInstance(name.substring(name.indexOf('.') + 1), configMap.get(config));
            var isLoaded = ComponentConfig.class.getDeclaredField("isLoaded");
            isLoaded.setAccessible(true);
            isLoaded.set(copy, false);
            return copy;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not retain disabled configuration " + config.getConfigName(), e);
        }
    }

    @Override
    public final LanguageManagerImpl getLanguageManager() {
        return languageManager;
    }

    private Optional<RegisteredComponent> findComponent(Class<? extends ComponentCore> coreClass) {
        var components = registry.components();
        var exact = components.get(coreClass);
        if (exact != null) {
            return Optional.of(exact);
        }
        return components.entrySet().stream()
                .filter(entry -> coreClass.isAssignableFrom(entry.getKey()))
                .map(Map.Entry::getValue)
                .findFirst();
    }

    @Override
    public Optional<Extension> getExtensionOf(Class<? extends ComponentCore> coreClass) {
        return findComponent(coreClass).map(RegisteredComponent::owner);
    }

    @Override
    public Optional<ComponentConfig> getConfigOfCore(Class<? extends ComponentCore> coreClass) {
        return findComponent(coreClass).map(RegisteredComponent::config);
    }

    @Override
    public List<Class<ComponentCore>> getComponents() {
        return getComponentsOfType(ComponentCore.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends ComponentCore> List<Class<T>> getComponentsOfType(Class<T> type) {
        var result = new ArrayList<Class<T>>();
        for (var coreClass : registry.components().keySet()) {
            if (type.isAssignableFrom(coreClass)) {
                result.add((Class<T>) coreClass);
            }
        }
        return result;
    }

    @Override
    public <T extends ComponentConfig> List<T> getConfigsOfType(Class<T> type) {
        var result = new ArrayList<T>();
        for (var config : registry.configs()) {
            if (type.isInstance(config)) {
                result.add(type.cast(config));
            }
        }
        return result;
    }

    public <T extends ComponentConfig> List<T> getRegisteredConfigsOfType(Class<T> type) {
        return registry.components().values().stream()
                .map(RegisteredComponent::config)
                .filter(type::isInstance)
                .map(type::cast)
                .toList();
    }

    public List<Field> getTotemFields(Class<? extends PerkCore> coreClass) {
        var component = registry.components().get(coreClass);
        return component == null ? List.of() : component.metadata().totemFields();
    }

    public List<EventListener> getListeners(Class<? extends ComponentCore> coreClass) {
        var component = registry.components().get(coreClass);
        return component == null ? List.of() : component.metadata().listeners();
    }

    @Override
    public Version getApiVersion() {
        return apiVersion;
    }

    public PerkCache getPerkCache() {
        return perkCache;
    }

    private record Registry(List<Extension> extensions,
                            Map<Class<? extends ComponentCore>, RegisteredComponent> components,
                            List<ComponentConfig> configs, Map<Locale, List<LanguageFile>> languageFiles) {}

    private record RegisteredComponent(Extension owner, ComponentConfig config, ComponentMetadata metadata) {}

    private record ComponentMetadata(Class<? extends ComponentCore> coreClass, List<Field> totemFields,
                                     List<EventListener> listeners) {}

    private record ValidationResult(ComponentConfig config, ComponentMetadata metadata, Throwable failure) {}

    private record RegistrationFailure(ComponentConfig config, Throwable cause) {}
}
