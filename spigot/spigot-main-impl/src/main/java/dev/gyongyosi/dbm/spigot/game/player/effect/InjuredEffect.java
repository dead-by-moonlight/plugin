package dev.gyongyosi.dbm.spigot.game.player.effect;

import org.bukkit.Particle;

public class InjuredEffect extends AbstractEffect {
    private static final InjuredEffect INSTANCE = new InjuredEffect();

    private InjuredEffect() {}

    public static InjuredEffect getInstance() {
        return INSTANCE;
    }

    @Override
    protected Particle getParticle() {
        return Particle.ANGRY_VILLAGER;
    }
}
