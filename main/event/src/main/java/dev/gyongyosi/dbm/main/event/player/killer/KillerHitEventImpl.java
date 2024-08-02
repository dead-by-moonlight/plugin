package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerHitEvent;
import dev.gyongyosi.dbm.api.game.player.AttackTypeEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class KillerHitEventImpl extends PlayerEventImpl implements KillerHitEvent {
    private final Survivor hitSurvivor;
    private final AttackTypeEnum attackType;

    public KillerHitEventImpl(Killer killer, Survivor hitSurvivor, AttackTypeEnum attackType) {
        super(killer);
        this.hitSurvivor = hitSurvivor;
        this.attackType = attackType;
    }

    @Override
    public Survivor getHitSurvivor() {
        return hitSurvivor;
    }

    @Override
    public AttackTypeEnum getAttackType() {
        return attackType;
    }
}
