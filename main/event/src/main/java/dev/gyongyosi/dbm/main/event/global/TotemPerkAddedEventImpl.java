package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.TotemPerkAddedEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class TotemPerkAddedEventImpl extends EventImpl implements TotemPerkAddedEvent {
    private final Perk<PerkCore> perk;
    private final WorldObject<Totem> totem;

    @SuppressWarnings("unchecked")
    public TotemPerkAddedEventImpl(Trial trial, Perk<?> perk, WorldObject<Totem> totem) {
        super(trial);
        this.perk = (Perk<PerkCore>) perk;
        this.totem = totem;
    }

    @Override
    public Perk<PerkCore> getPerk() {
        return perk;
    }

    @Override
    public WorldObject<Totem> getTotem() {
        return totem;
    }
}
