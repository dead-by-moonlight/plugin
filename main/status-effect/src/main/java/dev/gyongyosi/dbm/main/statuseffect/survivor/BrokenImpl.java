package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.player.survivor.CanBeHealedEvent;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Broken;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;
import dev.gyongyosi.dbm.main.language.StatusEffectLanguageTextEnum;

public class BrokenImpl implements Broken {

    @Inject(InjectableTypeEnum.DBM_PLAYER)
    private Survivor survivor;

    @Inject(InjectableTypeEnum.STATUS_EFFECT)
    private StatusEffect<Broken> statusEffect;

    @EventHandler
    public void getHeal(CanBeHealedEvent event) {
        if (event.getDbmPlayer().equals(survivor) && survivor.getHealth().getState() == HealthStateEnum.INJURED && statusEffect.isActive()) {
            event.setCancelled(true);
            event.getHealer().sendMessage(LanguageManager.getString(StatusEffectLanguageTextEnum.STATUS_EFFECTS_BROKEN_HEALER_MESSAGE));
        }
    }

    @Override
    public void turnedOn(long delay) {
        if (survivor.getHealth().getState() == HealthStateEnum.HEALTHY)
            survivor.getHealth().setInjured(false);
        survivor.getGame().announce(LanguageManager.getString(StatusEffectLanguageTextEnum.STATUS_EFFECTS_BROKEN_ANNOUNCEMENT_ON, survivor.getDisplayName()));
    }

    @Override
    public void turnedOff() {
        survivor.getGame().announce(LanguageManager.getString(StatusEffectLanguageTextEnum.STATUS_EFFECTS_BROKEN_ANNOUNCEMENT_OFF, survivor.getDisplayName()));
    }
}
