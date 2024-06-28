package dev.gyongyosi.dbm.api.event;

public interface Cancellable {
    boolean isCancelled();

    void setCancelled(boolean isCancelled);
}
