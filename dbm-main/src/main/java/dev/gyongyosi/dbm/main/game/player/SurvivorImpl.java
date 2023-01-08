package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.player.Aura;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.util.SurvivorStateEnum;

import java.util.Optional;
import java.util.UUID;

public abstract class SurvivorImpl extends DbmPlayerImpl implements Survivor {

    private SurvivorStateEnum state = SurvivorStateEnum.HEALTHY;
    private Item item;

    public SurvivorImpl(UUID uuid, Game game, Aura aura, Toggleable pointTimer) {
        super(uuid, game, aura, pointTimer);
    }

    @Override
    public final Optional<Item> getItem() {
        return Optional.ofNullable(item);
    }

    @Override
    public final SurvivorStateEnum getState() {
        return state;
    }

    @Override
    public void escape() {
        // TODO
    }
}
