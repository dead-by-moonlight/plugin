package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.Aura;
import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.Position;

import java.util.Optional;

public class HookImpl implements Hook {

    private final Position playerPosition;
    private Aura aura;
    private Survivor survivor;

    public HookImpl(Position playerPosition) {
        this.playerPosition = playerPosition;
    }

    @Override
    public Optional<Survivor> getSurvivor() {
        return Optional.ofNullable(survivor);
    }

    @Override
    public Aura getAura() {
        return aura;
    }

    @Override
    public Position getPlayerPosition() {
        return playerPosition;
    }

    public void setSurvivor(Survivor survivor) {
        if (this.survivor != null && survivor != null)
            throw new IllegalStateException("There is already a Survivor on this Hook.");
        this.survivor = survivor;
    }

    public void setAura(Aura aura) {
        if (this.aura != null)
            throw new IllegalStateException("There is already an Aura.");
        this.aura = aura;
    }
}