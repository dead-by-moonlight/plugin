package dev.gyongyosi.dbm.main.test;

import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.main.game.AuraImpl;

public class TestAuraImpl extends AuraImpl {

    public TestAuraImpl(DbmPlayer owner) {
        super(owner);
    }

    public TestAuraImpl(WorldObjectCore owner) {
        super(owner);
    }

    @Override
    protected void showAuraToPlayer(DbmPlayer player) {

    }

    @Override
    protected void hideAuraFromPlayer(DbmPlayer player) {

    }
}
