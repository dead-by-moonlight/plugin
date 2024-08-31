package dev.gyongyosi.dbm.spigot.game.worldobject;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.worldobject.GeneratorImpl;
import org.bukkit.*;

import java.util.ArrayList;
import java.util.List;

public class SpigotGenerator extends GeneratorImpl {

    private Toggleable regressionTimer = null;
    private Toggleable completedTimer = null;
    private Toggleable blockedTimer = null;
    private Toggleable progressTimer = null;
    private Location effectLocation = null;

    @Override
    protected void showRegression() {
        setEffectLocation();
        if (regressionTimer == null) {
            regressionTimer = trial.createToggleableTimer(0, 5);
            regressionTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::regressionEffectTick);
        }
        regressionTimer.on();
        if (blockedTimer != null)
            blockedTimer.off();
        if (progressTimer != null)
            progressTimer.off();
    }

    private void regressionEffectTick() {
        for (var p : getPlayers()) {
            var player = Bukkit.getPlayer(p.getId());
            if (player != null) {
                player.spawnParticle(Particle.EXPLOSION, effectLocation, 1);
            }
        }
    }

    @Override
    protected void showCompleted() {
        setEffectLocation();
        if (completedTimer == null) {
            completedTimer = trial.createToggleableTimer(0, 10);
            completedTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::completedEffectTick);
        }
        completedTimer.on();
        if (regressionTimer != null)
            regressionTimer.off();
        if (blockedTimer != null)
            blockedTimer.off();
        if (progressTimer != null)
            progressTimer.off();
    }

    private void completedEffectTick() {
        for (var p : getPlayers()) {
            var player = Bukkit.getPlayer(p.getId());
            if (player != null) {
                player.spawnParticle(Particle.DRAGON_BREATH, effectLocation, 50, 0.5, 0.5, 0.5);
            }
        }
    }

    @Override
    protected void showBlocked() {
        setEffectLocation();
        if (blockedTimer == null) {
            blockedTimer = trial.createToggleableTimer(0, 1);
            blockedTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::blockedEffectTick);
        }
        if (regressionTimer != null)
            regressionTimer.off();
        blockedTimer.on();
        if (progressTimer != null)
            progressTimer.off();
    }

    private void blockedEffectTick() {
        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB((105), 105, 105), 10f);
        for (var p : getPlayers()) {
            var player = Bukkit.getPlayer(p.getId());
            if (player != null) {
                player.spawnParticle(Particle.DUST, effectLocation, 1, dustOptions);
            }
        }
    }

    @Override
    protected void showProgress() {
        setEffectLocation();
        if (progressTimer == null) {
            progressTimer = trial.createToggleableTimer(0, 1);
            progressTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::progressEffectTick);
        }
        if (regressionTimer != null)
            regressionTimer.off();
        if (blockedTimer != null)
            blockedTimer.off();
        progressTimer.on();
    }

    private void progressEffectTick() {
        int convertedProgress = (int) Math.round(progress / getMaxProgress() * 255);
        if (convertedProgress > 255)
            convertedProgress = 255;
        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB((255 - convertedProgress), convertedProgress, 0), (float) (progress / getMaxProgress()) * 3);
        for (var p : getPlayers()) {
            var player = Bukkit.getPlayer(p.getId());
            if (player != null) {
                player.spawnParticle(Particle.DUST, effectLocation, 1, dustOptions);
            }
        }
    }

    @Override
    protected void showFailedSkillCheck() {
        for (var s : trial.getSurvivors()) {
            var player = Bukkit.getPlayer(s.getId());
            if (player != null) {
                var location = SpigotConverter.getInstance().toLocation(worldObject.getBlockCoordinate().toPosition());
                player.spawnParticle(Particle.LARGE_SMOKE, location, 1);
                player.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
            }
        }
    }

    private void setEffectLocation() {
        if (effectLocation == null) {
            var p = worldObject.getBlockCoordinate().toPosition();
            effectLocation = SpigotConverter.getInstance().toLocation(new Position(p.getWorldName(), p.getX().doubleValue(), p.getY().doubleValue() + 1, p.getZ().doubleValue(), p.getYaw(), p.getPitch()));
        }
    }

    private List<DbmPlayer> getPlayers() {
        List<DbmPlayer> dbmPlayerList = new ArrayList<>(trial.getSurvivors());
        trial.getKiller().ifPresent(dbmPlayerList::add);
        return dbmPlayerList;
    }
}
