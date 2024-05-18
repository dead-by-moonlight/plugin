package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetVaultSlownessEvent;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;

public class GetVaultSlownessEventImpl extends ModifiablePlayerEventImpl implements GetVaultSlownessEvent {
    public GetVaultSlownessEventImpl(KillerImpl killerImpl) {
        super(killerImpl, 4);
    }

    @Override
    public BlockCoordinate getBlockCoordinate() {
        return null;
    }
}
