package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.world.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class TotemPerkRemovedEventImpl extends EventImpl implements TotemPerkRemovedEvent {
    private final Perk<PerkCore> perk;
    private final WorldObject<Totem> totem;

    public TotemPerkRemovedEventImpl(Game game, Perk<PerkCore> perk, WorldObject<Totem> totem) {
        super(game);
        this.perk = perk;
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
