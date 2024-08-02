package dev.gyongyosi.dbm.spigot.game.player.effect;

import org.bukkit.Particle;

public class DeepWoundEffect extends AbstractEffect {
    private static final DeepWoundEffect INSTANCE = new DeepWoundEffect();

    public static Effect getInstance() {
        return INSTANCE;
    }

    @Override
    protected Particle getParticle() {
        return Particle.ANGRY_VILLAGER;
    }

    @Override
    protected int getCount() {
        return 3;
    }

    @Override
    protected double getOffsetX() {
        return 0.5;
    }

    @Override
    protected double getOffsetY() {
        return 0.1;
    }

    @Override
    protected double getOffsetZ() {
        return 0.5;
    }
}
