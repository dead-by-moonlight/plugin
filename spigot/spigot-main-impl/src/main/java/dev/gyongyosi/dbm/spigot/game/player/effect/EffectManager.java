package dev.gyongyosi.dbm.spigot.game.player.effect;

import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;

import java.util.EnumMap;
import java.util.Map;

public class EffectManager {
    private static final Map<HealthStateEnum, Effect> EFFECT_MAP = new EnumMap<>(HealthStateEnum.class);

    private EffectManager() {}
    
    static {
        EFFECT_MAP.put(HealthStateEnum.INJURED, InjuredEffect.getInstance());
        EFFECT_MAP.put(HealthStateEnum.DEEP_WOUND, DeepWoundEffect.getInstance());
        EFFECT_MAP.put(HealthStateEnum.ON_HOOK, OnHookEffect.getInstance());
    }

    public static Effect getEffect(final HealthStateEnum state) {
        return EFFECT_MAP.get(state);
    }
}
