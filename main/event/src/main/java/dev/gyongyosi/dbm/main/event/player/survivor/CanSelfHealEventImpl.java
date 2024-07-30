package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.CanSelfHealEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.CancellablePlayerEventImpl;

public class CanSelfHealEventImpl extends CancellablePlayerEventImpl implements CanSelfHealEvent {

    private boolean canSelfHeal;

    public CanSelfHealEventImpl(DbmPlayer dbmPlayer, boolean canSelfHeal) {
        super(dbmPlayer);
        this.canSelfHeal = canSelfHeal;
    }

    @Override
    public boolean canSelfHeal() {
        return canSelfHeal;
    }

    @Override
    public void setCanSelfHeal(boolean b) {
        canSelfHeal = b;
    }
}
