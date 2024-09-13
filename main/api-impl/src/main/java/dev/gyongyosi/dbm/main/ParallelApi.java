package dev.gyongyosi.dbm.main;

import dev.gyongyosi.dbm.api.Version;
import dev.gyongyosi.dbm.api.extension.Extension;

import java.util.ArrayList;
import java.util.List;

public class ParallelApi extends AbstractApi {

    private static final List<Thread> THREADS = new ArrayList<>();

    public ParallelApi(Version apiVersion) {
        super(apiVersion);
    }

    @Override
    public void registerExtension(Extension owner) {
        if (finalized)
            throw new IllegalStateException("Dead by Moonlight API has been finalized, " +
                    "try calling this method sooner in the initialization process.");
        if (REGISTERED_EXTENSION.contains(owner))
            throw new IllegalArgumentException("This ComponentOwner has already been registered.");

        var languageThreads = new ArrayList<Thread>();
        if (owner.getLanguageFileList() != null)
            owner.getLanguageFileList().stream()
                    .map(lf -> Thread.startVirtualThread(() -> LANGUAGE_MANAGER.addLanguageFile(lf)))
                    .forEach(languageThreads::add);

        for (var t : languageThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                t.interrupt();
            }
        }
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
