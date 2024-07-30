package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRecoverMaxPercentageEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetRecoverMaxPercentageEventImpl extends ModifiablePlayerEventImpl implements GetRecoverMaxPercentageEvent {
    public GetRecoverMaxPercentageEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer, 0.95);
    }
}
