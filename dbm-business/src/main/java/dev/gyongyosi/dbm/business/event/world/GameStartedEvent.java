package dev.gyongyosi.dbm.business.event.world;

import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.business.event.EventImpl;
import dev.gyongyosi.dbm.business.util.GameStartTypeEnum;

public final class GameStartedEvent extends EventImpl {

    private final GameStartTypeEnum startType;

    public GameStartedEvent(Game game, GameStartTypeEnum startType) {
        super(game);
        this.startType = startType;
    }

    public GameStartTypeEnum getStartType() {
        return startType;
    }
}
