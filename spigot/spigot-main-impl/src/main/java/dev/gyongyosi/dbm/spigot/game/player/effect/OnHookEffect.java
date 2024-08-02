package dev.gyongyosi.dbm.spigot.game.player.effect;

import org.bukkit.Particle;

public class OnHookEffect extends AbstractEffect {
    private static final OnHookEffect instance = new OnHookEffect();

    private OnHookEffect() {}

    public static OnHookEffect getInstance() {
        return instance;
    }

    @Override
    protected Particle getParticle() {
        return Particle.DAMAGE_INDICATOR;
    }
}
