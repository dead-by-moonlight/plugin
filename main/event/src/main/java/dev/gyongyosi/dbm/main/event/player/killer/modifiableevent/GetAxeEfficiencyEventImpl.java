package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetAxeEfficiencyEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetAxeEfficiencyEventImpl extends ModifiablePlayerEventImpl implements GetAxeEfficiencyEvent {
    public GetAxeEfficiencyEventImpl(DbmPlayer dbmPlayer) {
        super(dbmPlayer, 0);
    }
}
