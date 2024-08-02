package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetMissedAttackCooldownEvent;
import dev.gyongyosi.dbm.api.game.player.AttackTypeEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

import java.util.EnumMap;
import java.util.Map;

public class GetMissedAttackCooldownEventImpl extends ModifiablePlayerEventImpl implements GetMissedAttackCooldownEvent {
    private static final Map<AttackTypeEnum, Integer> COOLDOWN_MAP = new EnumMap<>(AttackTypeEnum.class);

    private final AttackTypeEnum attackType;

    static {
        COOLDOWN_MAP.put(AttackTypeEnum.QUICK, 30);
        COOLDOWN_MAP.put(AttackTypeEnum.LUNGE, 60);
    }

    public GetMissedAttackCooldownEventImpl(Killer killer, AttackTypeEnum attackType) {
        super(killer, COOLDOWN_MAP.get(attackType));
        this.attackType = attackType;
    }

    @Override
    public AttackTypeEnum getAttackType() {
        return attackType;
    }
}
