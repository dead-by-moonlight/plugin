package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.killer.OverwhelmingPresence;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.OverwhelmingPresenceEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class OverwhelmingPresenceEffectImpl implements OverwhelmingPresenceEffect {

    @Inject
    private StatusEffect<OverwhelmingPresenceEffect> effect;

    private double percentage = 1;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        var perkConfig = DeadByMoonlightApi.getApiInstance().getConfigOfCore(OverwhelmingPresence.class).orElseThrow();
        percentage = ((Number) perkConfig.get("percentage")).doubleValue();
    }

    @EventHandler
    public void onItemUsage(GetItemUsageEvent e) {
        if (effect.isActive() && e.getDbmPlayer().equals(effect.getDbmPlayer())) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
        }
    }
}
