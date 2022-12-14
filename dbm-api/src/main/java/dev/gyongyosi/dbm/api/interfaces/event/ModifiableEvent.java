package dev.gyongyosi.dbm.api.interfaces.event;

public interface ModifiableEvent<T> {
    T getValue();
    void setValue(T value);
}
