package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.main.game.player.PerkCache;

import java.util.ArrayList;
import java.util.List;

public class ParallelApi extends AbstractApi {

    private static final List<Thread> THREADS = new ArrayList<>();

    public ParallelApi(Version apiVersion, PerkCache perkCache) {
        super(apiVersion, perkCache);
    }

    @Override
    public void registerExtension(Extension owner) {
        if (finalized)
            throw new IllegalStateException("Dead by Moonlight API has been finalized, " +
                    "try calling this method sooner in the initialization process.");
        if (REGISTERED_EXTENSION.contains(owner))
            throw new IllegalArgumentException("This ComponentOwner has already been registered.");

        if (owner.getLanguageFileList() != null)
            owner.getLanguageFileList()
                    .forEach(LANGUAGE_MANAGER::addLanguageFile);

        AVAILABLE_CONFIG_CLASSES.stream()
                .map(c -> Thread.startVirtualThread(() -> loadComponentsOfType(owner, c)))
                .forEach(THREADS::add);

        REGISTERED_EXTENSION.add(owner);
    }

    @Override
    public void setFinalized() {
        for (var t : THREADS) {
            try {
                t.join();
            } catch (InterruptedException e) {
                t.interrupt();
            }
        }
        finalized = true;
    }
}
