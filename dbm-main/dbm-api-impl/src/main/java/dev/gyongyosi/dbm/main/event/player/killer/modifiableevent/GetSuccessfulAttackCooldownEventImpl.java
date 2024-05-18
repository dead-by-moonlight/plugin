package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetSuccessfulAttackCooldownEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetSuccessfulAttackCooldownEventImpl extends ModifiablePlayerEventImpl implements GetSuccessfulAttackCooldownEvent {
    private final Survivor survivor;
    private static final int COOLDOWN = 60;

    public GetSuccessfulAttackCooldownEventImpl(Killer killer, Survivor survivor) {
        super(killer, COOLDOWN);
        this.survivor = survivor;
    }

    @Override
    public Survivor getDamagedSurvivor() {
        return survivor;
    }
}
