package dev.gyongyosi.dbm.main.event.world;

import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.Game;
import dev.gyongyosi.dbm.api.game.GameStartTypeEnum;
import dev.gyongyosi.dbm.main.event.EventImpl;

public final class GameStartedEventImpl extends EventImpl implements GameStartedEvent {

    private final GameStartTypeEnum startType;

    public GameStartedEventImpl(Game game, GameStartTypeEnum startType) {
        super(game);
        this.startType = startType;
    }

    @Override
    public GameStartTypeEnum getStartType() {
        return startType;
    }
}
