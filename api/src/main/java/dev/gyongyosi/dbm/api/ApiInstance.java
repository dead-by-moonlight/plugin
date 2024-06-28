package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.game.ComponentCore;

import java.util.List;
import java.util.Optional;

public interface ApiInstance {
    void registerComponentOwner(ComponentOwner owner);
    Optional<ComponentOwner> getOwnerOf(Class<? extends ComponentCore> coreClass);

    Optional<ComponentConfig> getConfigOfCore(Class<? extends ComponentCore> coreClass);

    List<Class<ComponentCore>> getComponents();
    <T extends ComponentCore> List<Class<T>> getComponentsOfType(Class<T> clazz);
    <T extends ComponentConfig> List<T> getConfigsOfType(Class<T> clazz);

    <T extends ComponentCore> T instantiateCore(Class<T> clazz);
}
