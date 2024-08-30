package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.config.ComponentOwner;

import java.util.ArrayList;
import java.util.List;

public class ParallelApiInstance extends AbstractApiInstance {

    private static final List<Thread> THREADS = new ArrayList<>();

    public ParallelApiInstance(Version apiVersion) {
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
            owner.getLanguageFileList().stream()
                    .map(lf -> Thread.startVirtualThread(() -> LANGUAGE_MANAGER.addLanguageFile(lf)))
                    .forEach(THREADS::add);

        AVAILABLE_CONFIG_CLASSES.stream()
                .map(c -> Thread.startVirtualThread(() -> loadComponentsOfType(owner, c)))
                .forEach(THREADS::add);

        REGISTERED_COMPONENT_OWNERS.add(owner);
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
