package dev.gyongyosi.dbm.main.event.player.killer.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetSuccessfulAttackCooldownEvent;
import dev.gyongyosi.dbm.api.game.player.AttackTypeEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

import java.util.EnumMap;
import java.util.Map;

public class GetSuccessfulAttackCooldownEventImpl extends ModifiablePlayerEventImpl implements GetSuccessfulAttackCooldownEvent {
    private static final Map<AttackTypeEnum, Integer> COOLDOWN_MAP = new EnumMap<>(AttackTypeEnum.class);

    static {
        COOLDOWN_MAP.put(AttackTypeEnum.QUICK, 40);
        COOLDOWN_MAP.put(AttackTypeEnum.LUNGE, 80);
    }

    private final Survivor survivor;
    private final AttackTypeEnum attackType;


    public GetSuccessfulAttackCooldownEventImpl(Killer killer, Survivor survivor, AttackTypeEnum attackType) {
        super(killer, COOLDOWN_MAP.get(attackType));
        this.survivor = survivor;
        this.attackType = attackType;
    }

    @Override
    public Survivor getDamagedSurvivor() {
        return survivor;
    }

    @Override
    public AttackTypeEnum getAttackType() {
        return attackType;
    }
}
