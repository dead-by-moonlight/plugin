package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.player.Aura;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;

import java.util.UUID;

public abstract class KillerImpl extends DbmPlayerImpl implements Killer {
    private static final float MOVEMENT_SPEED = 0.2875f;

    public KillerImpl(UUID uuid, Game game, Aura aura, Toggleable pointTimer) {
        super(uuid, game, aura, pointTimer);
    }

}
