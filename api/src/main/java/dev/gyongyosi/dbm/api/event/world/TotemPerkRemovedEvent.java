package dev.gyongyosi.dbm.api.event.world;

import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;

public interface TotemPerkRemovedEvent extends Event {
    Perk<PerkCore> getPerk();

    WorldObject<Totem> getTotem();
}
