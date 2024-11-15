package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

public class ComponentImpl<T extends ComponentCore> implements Component<T> {
    private final Extension extension;
    private final ComponentConfig config;
    private final T core;

    public ComponentImpl(Class<T> clazz) {
        this.core = ReflectionHelper.instantiateCore(clazz);
        this.extension = ApiHolder.getApi().getExtensionOf(clazz).orElseThrow();
        this.config = ApiHolder.getApi().getConfigOfCore(clazz).orElseThrow();
    }

    @Override
    public final Extension getExtension() {
        return extension;
    }

    @Override
    public final String getId() {
        return config.getConfigName();
    }

    @Override
    public final String getDisplayName() {
        return config.getDisplayName();
    }

    @Override
    public final String getDescription() {
        return config.getDescription();
    }

    @Override
    public T getCore() {
        return core;
    }

    protected ComponentConfig getConfig() {
        return config;
    }

    @Override
    public int compareTo(Component<?> other) {
        return getId().compareTo(other.getId());
    }
}
