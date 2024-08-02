package dev.gyongyosi.dbm.main.event.player.killer;

import dev.gyongyosi.dbm.api.event.player.killer.KillerAboutToHitEvent;
import dev.gyongyosi.dbm.api.game.player.AttackTypeEnum;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class KillerAboutToHitEventImpl extends CancellablePlayerEventImpl implements KillerAboutToHitEvent {
    private final Survivor survivor;
    private final AttackTypeEnum attackType;

    public KillerAboutToHitEventImpl(Killer killer, Survivor survivor, AttackTypeEnum attackType) {
        super(killer);
        this.survivor = survivor;
        this.attackType = attackType;
    }

    @Override
    public Survivor getSurvivor() {
        return survivor;
    }

    @Override
    public AttackTypeEnum getAttackType() {
        return attackType;
    }
}
