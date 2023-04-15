package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.main.game.player.Health;

public class SpigotHealth extends Health {
    public SpigotHealth(Toggleable healTimer, Toggleable bleedOutTimer) {
        super(healTimer, bleedOutTimer);
    }

    @Override
    protected void updatePlayer() {

    }

    @Override
    protected void setPlayerOnGround() {

    }
}
