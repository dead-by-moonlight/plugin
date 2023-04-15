package dev.gyongyosi.dbm.plugin.timer.effect;

import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.util.Position;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Objects;

public final class KillerAlertEffect extends TickableBukkitTimer {
    private final Location locationTo;
    private final Killer killer;

    private final static int RANGE = 5;

    private int current = 0;
    private int distance;

    public KillerAlertEffect(DbmPlugin dbmPlugin, Killer killer, Position to){
        super(dbmPlugin, 0, 5);
        this.killer = Objects.requireNonNull(killer);
        locationTo = ConvertUtil.toLocation(killer.getLocation());
        Player p = Bukkit.getPlayer(killer.getId());
        distance = (int) Math.floor(killer.getLocation().distance(to));
        if (distance > KillerAlertEffect.RANGE) {
            p.playSound(locationTo, Sound.ENTITY_GENERIC_EXPLODE, SoundCategory.MASTER, 10, 1);
            p.spawnParticle(Particle.EXPLOSION_LARGE, locationTo, 5);
        }
    }
    @Override
    protected void tick() {
        Location location = ConvertUtil.toLocation(killer.getLocation());
        if (location.distance(location) > KillerAlertEffect.RANGE) {
            Vector target = locationTo.clone().toVector();
            location.setDirection(target.subtract(location.toVector()));
            Vector increase = location.getDirection();
            Particle.DustOptions o = new Particle.DustOptions(Color.RED, 3);
            Location loc = location.clone();
            int i = 0;
            while (i < current && loc.distance(locationTo) > 1){
                loc = location.add(increase);
                Bukkit.getPlayer(killer.getId()).spawnParticle(Particle.REDSTONE, loc, 1, o);
                // TODO: Spawn particle for Spectators
                i++;
            }
            current++;
            if (current == distance)
                getTimer().off();
        }
        else
            getTimer().off();
    }
}