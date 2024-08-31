package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.extension.Extension;

public class SingleThreadApiInstance extends AbstractApiInstance {
    public SingleThreadApiInstance(Version apiVersion) {
        super(apiVersion);
    }

    @Override
    public void registerExtension(Extension extension) {
        if (finalized)
            throw new IllegalStateException("Dead by Moonlight API has been finalized, " +
                    "try calling this method sooner in the initialization process.");
        if (REGISTERED_EXTENSION.contains(extension))
            throw new IllegalArgumentException("This ComponentOwner has already been registered.");

        if (extension.getLanguageFileList() != null)
            extension.getLanguageFileList().forEach(LANGUAGE_MANAGER::addLanguageFile);

        AVAILABLE_CONFIG_CLASSES.forEach(c -> loadComponentsOfType(extension, c));

        REGISTERED_EXTENSION.add(extension);
    }

    @Override
    public void setFinalized() {
        finalized = true;
    }
}
