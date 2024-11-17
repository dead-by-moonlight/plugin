package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetScratchMarkDurationEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.Lightweight;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class LightweightImpl implements Lightweight {

    @Inject
    private Perk<Lightweight> perk;

    @Inject
    private long seconds = 5;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onScratch(GetScratchMarkDurationEvent event){
        event.addOperation(MathOperationEnum.SUBTRACT, (seconds * 20));
    }
}
