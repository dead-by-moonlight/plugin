package dev.gyongyosi.dbm.main.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetPointsEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetPointsEventImpl extends ModifiablePlayerEventImpl implements GetPointsEvent {

    private final PointCategoryEnum category;

    public GetPointsEventImpl(DbmPlayer dbmPlayer, PointCategoryEnum category, double value) {
        super(dbmPlayer, value);
        this.category = category;
    }

    @Override
    public PointCategoryEnum getCategory() {
        return category;
    }
}
