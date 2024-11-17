package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.SafeHookRescueEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetAttemptChanceEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Deliverance;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Broken;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class DeliveranceImpl implements Deliverance {

    @Inject
    private Perk<Deliverance> perk;

    @Inject
    private long seconds = 60;

    private boolean active = false;
    private boolean used = false;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
    }

    @EventHandler
    public void onSafe(SafeHookRescueEvent e) {
        if (e.getRescuer().equals(perk.getDbmPlayer()) && !used) {
            active = true;
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onGetChange(GetAttemptChanceEvent e) {
        if (active) {
            e.addOperation(MathOperationEnum.ADD, 100);
            active = false;
            used = true;
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
            var optBroken = e.getDbmPlayer().getStatusEffectOfType(Broken.class);
            optBroken.ifPresent(b -> b.on(seconds * 20));
        }
    }
}
