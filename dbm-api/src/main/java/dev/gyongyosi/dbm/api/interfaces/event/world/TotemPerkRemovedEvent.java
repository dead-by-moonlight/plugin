package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;

public interface TotemPerkRemovedEvent extends Event {
    Perk<PerkCore> getPerk();

    WorldObject<Totem> getTotem();
}
