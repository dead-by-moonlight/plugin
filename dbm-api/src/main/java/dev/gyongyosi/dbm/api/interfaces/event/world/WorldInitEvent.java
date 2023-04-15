package dev.gyongyosi.dbm.api.interfaces.event.world;

import dev.gyongyosi.dbm.api.interfaces.event.Event;

/**
 * Called after the Arena's World Objects were generated, but the PerkUsers have not been initialized nor teleported in yet. PerkUser's initialization includes initializing their Perks.
 */
public interface WorldInitEvent extends Event {
}
