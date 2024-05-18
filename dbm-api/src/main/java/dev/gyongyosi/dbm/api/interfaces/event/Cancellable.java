package dev.gyongyosi.dbm.api.interfaces.event;

public interface Cancellable {
    boolean isCancelled();

    void setCancelled(boolean isCancelled);
}
