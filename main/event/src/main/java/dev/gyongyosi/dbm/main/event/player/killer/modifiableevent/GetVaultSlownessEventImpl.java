package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetVaultSlownessEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetVaultSlownessEventImpl extends ModifiablePlayerEventImpl implements GetVaultSlownessEvent {
    public GetVaultSlownessEventImpl(Killer killer) {
        super(killer, 4);
    }

    @Override
    public BlockCoordinate getBlockCoordinate() {
        return null;
    }
}
