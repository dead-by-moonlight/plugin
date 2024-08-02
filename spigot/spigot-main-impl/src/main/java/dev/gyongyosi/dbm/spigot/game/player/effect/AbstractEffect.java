package dev.gyongyosi.dbm.spigot.game.player.effect;

import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import org.bukkit.Particle;

public abstract class AbstractEffect implements Effect {

    protected abstract Particle getParticle();

    protected int getCount() {
        return 1;
    }

    protected double getOffsetX() {
        return 0;
    }

    protected double getOffsetY() {
        return 0;
    }

    protected double getOffsetZ() {
        return 0;
    }

    @Override
    public void tick(Position position) {
        var loc = SpigotConverter.getInstance().toLocation(position);
        if (getOffsetX() != 0 || getOffsetY() != 0 || getOffsetZ() != 0) {
            loc.getWorld().spawnParticle(getParticle(), loc.clone().add(0, 1, 0), getCount(), getOffsetX(), getOffsetY(), getOffsetZ());
        } else {
            loc.getWorld().spawnParticle(getParticle(), loc.clone().add(0, 1, 0), getCount());
        }
    }
}
