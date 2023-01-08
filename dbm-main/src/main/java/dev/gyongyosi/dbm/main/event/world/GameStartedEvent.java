package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.main.event.EventImpl;
import dev.gyongyosi.dbm.main.util.GameStartTypeEnum;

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
