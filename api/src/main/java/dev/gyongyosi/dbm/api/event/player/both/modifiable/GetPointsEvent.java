package dev.gyongyosi.dbm.api.event.player.both.modifiable;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;

public interface GetPointsEvent extends Event, Modifiable, Cancellable {
    PointCategoryEnum getCategory();
}
