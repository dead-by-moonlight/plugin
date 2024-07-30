package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.config.ComponentOwner;

public class ComponentImpl implements Component {
    private final ComponentOwner owner;
    private final ComponentConfig config;

    public ComponentImpl(ComponentOwner owner, ComponentConfig config) {
        this.owner = owner;
        this.config = config;
    }

    @Override
    public final ComponentOwner getOwner() {
        return owner;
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
