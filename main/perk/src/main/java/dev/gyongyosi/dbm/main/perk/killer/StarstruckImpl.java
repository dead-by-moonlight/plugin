package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.Starstruck;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class StarstruckImpl implements Starstruck {
    @Inject
    private Perk<Starstruck> perk;

    @Inject
    private Killer killer;

    private long seconds = 30;
    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        long cooldown = ((Number) perk.getConfig().get("cooldown")).longValue();
        toggleable = e.getTrial().createToggleable(cooldown * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.ON, () -> perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED));
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, () -> perk.getPerkItem().setStatus(PerkStatusEnum.READY));
    }

    @EventHandler
    public void onPickup(HealthStateChangedEvent e) {
        if (e.getTo() == HealthStateEnum.ON_KILLER && perk.getPerkItem().getStatus() == PerkStatusEnum.READY) {
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        } else if (e.getFrom() == HealthStateEnum.ON_KILLER && perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            toggleable.on();
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (perk.getPerkItem().getStatus() == PerkStatusEnum.ENABLED) {
            if (!e.getDbmPlayer().equals(killer))
                processPlayer(e.getDbmPlayer(), e.getTo());
            else
                e.getTrial().getSurvivors().forEach(s -> processPlayer(s, s.getLocation()));
        }
    }

    private void processPlayer(DbmPlayer player, Position position) {
        if (killer.isInTerrorRadius(position) && player instanceof Survivor s && s.getHealth().getState().isInGame()) {
            player.getStatusEffectOfType(Exposed.class).ifPresent(ex -> ex.on(seconds * 20));
        }
    }
}
