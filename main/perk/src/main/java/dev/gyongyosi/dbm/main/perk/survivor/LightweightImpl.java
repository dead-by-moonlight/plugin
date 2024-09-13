package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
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

    private long seconds = 5;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onScratch(GetScratchMarkDurationEvent event){
        if (event.getDbmPlayer().equals(perk.getDbmPlayer()))
            event.addOperation(MathOperationEnum.SUBTRACT, (seconds * 20));
    }
}
