package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TotemPerkAddedEvent;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRecoverMaxPercentageEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.BoonExponential;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class BoonExponentialImpl implements BoonExponential {
    @Inject
    private Perk<BoonExponential> perk;

    private double percentage = 1;

    private Totem totem = null;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
    }

    @EventHandler
    public void onAddTotem(TotemPerkAddedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = e.getTotem().getCore();
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onRemoveTotem(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            totem = null;
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }

    @EventHandler
    public void onHeal(GetHealProgressEvent e) {
        if (totem != null  && e.getHealed().getHealth().getState() == HealthStateEnum.DYING && e.isSelfHeal() && totem.isInBoonRange(e.getDbmPlayer().getLocation()))
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
    }

    @EventHandler
    public void onRecover(GetRecoverMaxPercentageEvent e) {
        if (totem != null && totem.isInBoonRange(e.getDbmPlayer().getLocation()))
            e.addOperation(MathOperationEnum.MULTIPLY, 1.053);
    }
}
