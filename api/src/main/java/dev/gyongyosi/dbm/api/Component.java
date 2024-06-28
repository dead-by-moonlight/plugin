package dev.gyongyosi.dbm.api;

import dev.gyongyosi.dbm.api.config.ComponentOwner;

public interface Component extends Comparable<Component> {
    ComponentOwner getOwner();

    String getId();

    String getDisplayName();

    String getDescription();

    @Override
    default int compareTo(Component other) {
        return getId().compareTo(other.getId());
    }
}
