package dev.gyongyosi.dbm.main.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.both.modifiableevent.GetPointsEvent;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class GetPointsEventImpl extends PlayerEventImpl implements GetPointsEvent {

    private Double value;
    private final PointCategoryEnum category;

    public GetPointsEventImpl(DbmPlayer dbmPlayer, PointCategoryEnum category, double value) {
        super(dbmPlayer);
        this.value = value;
        this.category = category;
    }

    @Override
    public Double getValue() {
        return value;
    }

    @Override
    public void setValue(Double value) {
        this.value = value;
    }

    @Override
    public PointCategoryEnum getCategory() {
        return category;
    }
}
