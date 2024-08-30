package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.config.ComponentOwner;

public class SingleThreadApiInstance extends AbstractApiInstance {
    public SingleThreadApiInstance(Version apiVersion) {
        super(apiVersion);
    }

    @Override
    public void registerComponentOwner(ComponentOwner owner) {
        if (finalized)
            throw new IllegalStateException("Dead by Moonlight API has been finalized, " +
                    "try calling this method sooner in the initialization process.");
        if (REGISTERED_COMPONENT_OWNERS.contains(owner))
            throw new IllegalArgumentException("This ComponentOwner has already been registered.");

        if (owner.getLanguageFileList() != null)
            owner.getLanguageFileList().forEach(LANGUAGE_MANAGER::addLanguageFile);

        AVAILABLE_CONFIG_CLASSES.forEach(c -> loadComponentsOfType(owner, c));

        REGISTERED_COMPONENT_OWNERS.add(owner);
    }

    @Override
    public void setFinalized() {
        finalized = true;
    }
}
