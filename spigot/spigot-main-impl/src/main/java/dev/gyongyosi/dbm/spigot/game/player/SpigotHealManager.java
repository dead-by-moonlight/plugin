package dev.gyongyosi.dbm.spigot.game.player;

import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.HealManager;
import dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class SpigotHealManager extends HealManager {
    private final SpigotSurvivor survivor;
    private final List<SkillCheck> skillChecks = new ArrayList<>();

    SpigotHealManager(Logger logger, SpigotSurvivor survivor) {
        super(logger, survivor);
        this.survivor = survivor;
    }

    @Override
    protected void showHealEffect() {
        var effectLoc = SpigotConverter.getInstance().toLocation(survivor.getLocation()).clone().add(0, 1.25, 0);
        effectLoc.getWorld().spawnParticle(Particle.HEART, effectLoc, 1, 0.5, 0.2, 0.5);
    }

    @Override
    protected void showMendEffect() {
        showHealEffect();
    }

    @Override
    protected void showFailRunnableEffect(Survivor s) throws ImplementationException {
        Player p = Bukkit.getPlayer(s.getId());
        if (p == null)
            throw new PlayerNotFoundException(s.getId());
        p.spawnParticle(Particle.CRIT, SpigotConverter.getInstance().toLocation(survivor.getLocation()), 1);
        p.playSound(SpigotConverter.getInstance().toLocation(survivor.getLocation()), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1, 1);
    }

    @Override
    protected void kickHealers() {
        super.kickHealers();
        for (var sc : skillChecks) {
            sc.stop();
        }
    }
}
