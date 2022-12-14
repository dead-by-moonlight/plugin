package dev.gyongyosi.dbm.api.interfaces.player;

import dev.gyongyosi.dbm.api.interfaces.Aura;
import dev.gyongyosi.dbm.api.interfaces.Game;

public interface DbmPlayer {
    Game getGame();
    Aura getAura();

}
