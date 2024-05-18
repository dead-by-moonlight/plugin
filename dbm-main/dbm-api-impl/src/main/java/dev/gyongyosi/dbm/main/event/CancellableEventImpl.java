package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.Cancellable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;

public class CancellableEventImpl extends EventImpl implements Cancellable {
    private boolean isCancelled = false;

    public CancellableEventImpl(Game game) {
        super(game);
    }

    @Override
    public final boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public final void setCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }
}
