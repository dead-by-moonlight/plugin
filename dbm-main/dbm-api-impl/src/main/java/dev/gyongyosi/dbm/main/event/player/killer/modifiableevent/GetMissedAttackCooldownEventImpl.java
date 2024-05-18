package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetMissedAttackCooldownEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetMissedAttackCooldownEventImpl extends ModifiablePlayerEventImpl implements GetMissedAttackCooldownEvent {
    private static final int COOLDOWN = 40;

    public GetMissedAttackCooldownEventImpl(Killer killer) {
        super(killer, COOLDOWN);
    }
}
