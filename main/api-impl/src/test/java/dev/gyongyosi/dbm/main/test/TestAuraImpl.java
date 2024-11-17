package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.AuraImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;

public class TestAuraImpl extends AuraImpl {

    public TestAuraImpl(DbmPlayer owner) {
        super(owner);
    }

    public TestAuraImpl(WorldObjectImpl<?> owner) {
        super(owner);
    }

    @Override
    protected void showAuraToPlayer(DbmPlayer player) {

    }

    @Override
    protected void hideAuraFromPlayer(DbmPlayer player) {

    }
}
