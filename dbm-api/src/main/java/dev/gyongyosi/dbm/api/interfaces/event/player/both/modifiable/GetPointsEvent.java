package dev.gyongyosi.dbm.api.interfaces.event.player.both.modifiable;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;

public interface GetPointsEvent extends Event, Modifiable, Cancellable {
    PointCategoryEnum getCategory();
}
