package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.killer.modifiableevent.GetKickDamageEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetKickDamageEventImpl extends ModifiablePlayerEventImpl implements GetKickDamageEvent {
    private static final double DAMAGE = 1;
    private final Generator generator;

    public GetKickDamageEventImpl(Killer killer, Generator generator) {
        super(killer, DAMAGE);
        this.generator = generator;
    }

    @Override
    public Generator getGenerator() {
        return generator;
    }
}
