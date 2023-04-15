package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.player.Aura;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.api.util.reason.AlertReason;
import dev.gyongyosi.dbm.main.event.player.killer.KillerAlertEvent;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetKillerTerrorRadiusEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public abstract class Killer extends DbmPlayer implements dev.gyongyosi.dbm.api.interfaces.player.Killer {
    private static final float MOVEMENT_SPEED = 0.2875f;
    private Survivor carryingSurvivor;

    public Killer(UUID uuid, Game game, Aura aura, Toggleable pointTimer) {
        super(uuid, game, aura, pointTimer);
    }

    @Override
    public boolean isInTerrorRadius(BlockCoordinate blockCoordinate) {
        GetKillerTerrorRadiusEvent event = new GetKillerTerrorRadiusEvent(this);
        getGame().runEvent(event);
        Position blockPos = blockCoordinate.toPosition();
        return (blockPos.distance(getLocation()) <= event.getValue());
    }

    @Override
    public boolean isInTerrorRadius(Position position) {
        GetKillerTerrorRadiusEvent event = new GetKillerTerrorRadiusEvent(this);
        getGame().runEvent(event);
        return (position.distance(getLocation()) <= event.getValue());
    }

    @Override
    public Optional<Survivor> getCarrying() {
        return Optional.ofNullable(carryingSurvivor);
    }

    @Override
    public void alert(AlertReason reason, Position position){
        KillerAlertEvent event = new KillerAlertEvent(this, reason);
        getGame().runEvent(event);
        if (!event.isCancelled())
            showAlertEffect(position);
    }

    public abstract void stun(int duration);
    protected abstract void showAlertEffect(Position position);
    protected void removeCarryingSurvivor() {
        carryingSurvivor = null;
    }
}
