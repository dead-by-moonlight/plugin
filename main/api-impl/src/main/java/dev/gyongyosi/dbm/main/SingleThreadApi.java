package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

public class SingleThreadApi extends AbstractApi {
    public SingleThreadApi(Version apiVersion, PerkCache perkCache) {
        super(apiVersion, perkCache);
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
