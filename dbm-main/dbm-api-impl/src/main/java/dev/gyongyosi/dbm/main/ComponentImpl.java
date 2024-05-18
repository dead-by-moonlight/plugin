package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.config.CommonConfig;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.interfaces.Component;

public class ComponentImpl implements Component {
    private final ComponentOwner owner;
    private final CommonConfig config;

    public ComponentImpl(ComponentOwner owner, CommonConfig config) {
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

    protected CommonConfig getConfig() {
        return config;
    }
}
