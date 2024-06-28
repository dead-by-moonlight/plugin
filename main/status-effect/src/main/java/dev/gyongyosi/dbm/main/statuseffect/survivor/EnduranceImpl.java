package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.survivor.DamageToStateEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;
import dev.gyongyosi.dbm.main.language.StatusEffectLanguageTextEnum;

public class EnduranceImpl implements Endurance {

    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Endurance> effect;

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Survivor survivor;

    @EventHandler
    public void onDamage(DamageToStateEvent e) {
        if (e.getDbmPlayer().equals(survivor) && effect.isActive() && survivor.getHealth().getState() != HealthStateEnum.DEEP_WOUND) {
            e.setTo(HealthStateEnum.DEEP_WOUND);
            effect.off();
            if (e.getFrom() == HealthStateEnum.INJURED)
                survivor.getGame().getKiller().ifPresent(k -> k.sendMessage(LanguageManager.getString(StatusEffectLanguageTextEnum.STATUS_EFFECTS_ENDURANCE_KILLER_MESSAGE)));
        }
    }

    @EventHandler
    public void onConspicuousAction(ConspicuousEvent e) {
        if (effect.isActive() && e.getConspicuousPlayer().equals(survivor)) {
            effect.off();
            e.getConspicuousPlayer().addPoints(PointCategoryEnum.SURVIVAL, 50, LanguageManager.getString(LanguageTextEnum.POINTS_CONSPICUOUSACTION), true);
        }
    }
}
