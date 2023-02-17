package dev.gyongyosi.dbm.api.interfaces;

import dev.gyongyosi.dbm.api.config.ComponentOwner;

public interface ComponentWrapper extends Comparable<ComponentWrapper> {
    ComponentOwner getOwner();
    String getId();
    String getDisplayName();
    String getDescription();

    @Override
    default int compareTo(ComponentWrapper other) {
        return getId().compareTo(other.getId());
    }
}
