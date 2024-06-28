package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetMissedAttackCooldownEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetMissedAttackCooldownEventImpl extends ModifiablePlayerEventImpl implements GetMissedAttackCooldownEvent {
    private static final int COOLDOWN = 40;

    public GetMissedAttackCooldownEventImpl(Killer killer) {
        super(killer, COOLDOWN);
    }
}
