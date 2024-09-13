package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HookRescueEvent;
import dev.gyongyosi.dbm.api.event.statuseffect.modifiableevent.GetStatusEffectLengthEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.BorrowedTime;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class BorrowedTimeImpl implements BorrowedTime {
    private long enduranceSeconds = 10;
    private long hasteSeconds = 10;

    @Inject
    private Perk<BorrowedTime> perk;

    private Survivor unhooked = null;
    private Toggleable toggleable = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        enduranceSeconds = ((Number) perk.getConfig().get("enduranceSeconds")).longValue();
        hasteSeconds = ((Number) perk.getConfig().get("hasteSeconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        toggleable = e.getTrial().createToggleable(5);
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, this::onOff);
    }

    private void onOff() {
        unhooked = null;
    }

    @EventHandler
    public void onUnhook(HookRescueEvent e) {
        if (e.getRescuer().equals(perk.getDbmPlayer())) {
            unhooked = (Survivor) e.getDbmPlayer();
            toggleable.on();
        }
    }

    @EventHandler
    public void onStatus(GetStatusEffectLengthEvent e) {
        if (e.getDbmPlayer().equals(unhooked)) {
            if (e.getStatusEffect().getCore() instanceof Endurance) {
                e.addOperation(MathOperationEnum.ADD, enduranceSeconds * 20D);
            } else if (e.getStatusEffect().getCore() instanceof Haste) {
                e.addOperation(MathOperationEnum.ADD, hasteSeconds * 20D);
            }
        }
    }
}
