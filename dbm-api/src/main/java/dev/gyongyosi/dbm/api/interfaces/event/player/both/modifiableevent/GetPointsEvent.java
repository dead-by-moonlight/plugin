package dev.gyongyosi.dbm.api.interfaces.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.ModifiableEvent;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;

public interface GetPointsEvent extends Event, ModifiableEvent<Double> {
    PointCategoryEnum getCategory();
}
