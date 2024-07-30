package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.game.Game;

public class CancellableEventImpl extends EventImpl implements Cancellable {
    private boolean isCancelled = false;

    public CancellableEventImpl(Game game) {
        super(game);
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }
}
