package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetPlayerAuraVisibilityRemovalDelayEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.CorruptIntervention;
import dev.gyongyosi.dbm.api.game.perk.killer.LethalPursuer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("unused")
public class LethalPursuerImpl implements LethalPursuer {
    private final Map<UUID, Survivor> auras = new HashMap<>();

    @Inject
    private Perk<CorruptIntervention> perk;

    private long seconds = 9;
    private long delay = 2;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        delay = ((Number) perk.getConfig().get("delay")).longValue();
        start();
    }

    @EventHandler
    public void onRemoval(GetPlayerAuraVisibilityRemovalDelayEvent e) {
        if (e.getSeer().equals(perk.getDbmPlayer()) && e.getDbmPlayer() instanceof Survivor) {
            e.addOperation(MathOperationEnum.ADD, delay * 20);
        }
    }

    private void start() {
        for (Survivor survivor : perk.getDbmPlayer().getTrial().getSurvivors()) {
            var reason = createReason();
            var optId = survivor.getAura().setVisibility(reason);
            optId.ifPresent(uuid -> auras.put(uuid, survivor));
        }
        var t = perk.getDbmPlayer().getTrial().createToggleable(seconds * 20);
        t.addRunnable(ToggleableEventTypeEnum.OFF, this::end);
        t.on();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    private void end() {
        for (var e : auras.entrySet()) {
            e.getValue().getAura().removeVisibility(e.getKey());
        }
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    private AuraReason createReason() {
        return new AuraReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).build();
    }
}
