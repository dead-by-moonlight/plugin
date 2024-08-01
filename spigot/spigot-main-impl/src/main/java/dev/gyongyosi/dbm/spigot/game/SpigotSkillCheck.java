package dev.gyongyosi.dbm.spigot.game;

import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.main.game.SkillCheckImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.UUID;

public class SpigotSkillCheck extends SkillCheckImpl {
    private final dev.gyongyosi.dbm.spigot.DbmPlugin dbmPlugin;

    public SpigotSkillCheck(DbmPlugin dbmPlugin, UUID uuid, int goodSize, SkillCheckSpeedEnum speed, Toggleable skillCheckTimer) {
        super(uuid, goodSize, speed, skillCheckTimer);
        this.dbmPlugin = dbmPlugin;
    }

    @Override
    protected void executeRunnables(List<Runnable> runnables) {
        Bukkit.getScheduler().runTaskLater(dbmPlugin, () -> runnables.forEach(Runnable::run), 3);
    }

    @Override
    public void start() {
        super.start();
        Player p = Bukkit.getPlayer(getUuid());
        p.playSound(p.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1, 1);
    }
}

