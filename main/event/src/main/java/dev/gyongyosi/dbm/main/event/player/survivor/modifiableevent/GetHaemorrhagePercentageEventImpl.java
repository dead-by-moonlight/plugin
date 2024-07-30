package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHaemorrhagePercentageEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetHaemorrhagePercentageEventImpl extends ModifiablePlayerEventImpl implements GetHaemorrhagePercentageEvent {
    public GetHaemorrhagePercentageEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer, 0.07);
    }
}
