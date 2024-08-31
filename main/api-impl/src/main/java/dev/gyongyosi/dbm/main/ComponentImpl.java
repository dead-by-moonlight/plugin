package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.extension.Extension;

public class ComponentImpl implements Component {
    private final Extension extension;
    private final ComponentConfig config;

    public ComponentImpl(Extension extension, ComponentConfig config) {
        this.extension = extension;
        this.config = config;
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

    protected ComponentConfig getConfig() {
        return config;
    }

    @Override
    public int compareTo(Component other) {
        return getDisplayName().compareTo(other.getDisplayName());
    }
}
