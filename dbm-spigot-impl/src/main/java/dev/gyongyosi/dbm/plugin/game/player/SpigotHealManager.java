package dev.gyongyosi.dbm.plugin.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.SkillCheck;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.HealManager;
import dev.gyongyosi.dbm.plugin.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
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
    protected void showFailRunnableEffect(Survivor s) throws ImplementationException {
        Player p = Bukkit.getPlayer(s.getId());
        if (p == null)
            throw new PlayerNotFoundException(s.getId());
        p.spawnParticle(Particle.CRIT, ConvertUtil.toLocation(survivor.getLocation()), 1);
        p.playSound(ConvertUtil.toLocation(survivor.getLocation()), Sound.ENTITY_PLAYER_ATTACK_CRIT, 1, 1);
    }

    @Override
    protected void kickHealers() {
        super.kickHealers();
        for (var sc : skillChecks) {
            sc.stop();
        }
    }
}
