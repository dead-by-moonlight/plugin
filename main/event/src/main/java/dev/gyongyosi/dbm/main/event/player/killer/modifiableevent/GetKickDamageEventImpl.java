package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetKickDamageEvent;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetKickDamageEventImpl extends ModifiablePlayerEventImpl implements GetKickDamageEvent {
    private final WorldObject<Generator> generator;

    public GetKickDamageEventImpl(Killer killer, WorldObject<Generator> generator) {
        super(killer, 1);
        this.generator = generator;
    }

    @Override
    public WorldObject<Generator> getGenerator() {
        return generator;
    }
}
