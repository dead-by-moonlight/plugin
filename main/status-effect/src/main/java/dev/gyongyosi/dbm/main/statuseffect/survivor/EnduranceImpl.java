package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.DamageToStateEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.language.StatusEffectLanguageTextEnum;

@SuppressWarnings("unused")
public class EnduranceImpl implements Endurance {

    @Inject
    private StatusEffect<Endurance> effect;

    @Inject
    private Survivor survivor;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onDamage(DamageToStateEvent e) {
        if (effect.isActive() && survivor.getHealth().getState() != HealthStateEnum.DEEP_WOUND) {
            e.setTo(HealthStateEnum.DEEP_WOUND);
            effect.off();
            if (e.getFrom() == HealthStateEnum.INJURED)
                survivor.getTrial().getKiller().ifPresent(k -> k.sendMessage(LanguageManager.getInstance().getString(StatusEffectLanguageTextEnum.STATUS_EFFECTS_ENDURANCE_KILLER_MESSAGE)));
        }
    }

    @EventHandler
    public void onConspicuousAction(ConspicuousEvent e) {
        if (effect.isActive() && e.getConspicuousPlayer().equals(survivor)) {
            effect.off();
            e.getConspicuousPlayer().addPoints(PointCategoryEnum.SURVIVAL, 50, LanguageManager.getInstance().getString("core.points.conspicuousAction", "Conspicuous Action"), true);
        }
    }
}
