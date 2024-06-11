package dev.gyongyosi.dbm.main.game.perk;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

public class PerkImpl<T extends PerkCore> extends ComponentImpl implements Perk<T> {
    private final T perkCore;
    private DbmPlayerImpl dbmPlayerImpl;

    public PerkImpl(ComponentOwner componentOwner, T perkCore) {
        super(componentOwner, componentOwner.getPerkConfigList().stream().filter(c -> perkCore.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow());
        this.perkCore = perkCore;
    }

    public void init() {
        // TODO
    }

    @Override
    public T getCore() {
        return perkCore;
    }

    @Override
    public DbmPlayer getPlayer() {
        return dbmPlayerImpl;
    }

    @Override
    public PerkConfig getConfig() {
        return (PerkConfig) super.getConfig();
    }

    public void setDbmPlayer(DbmPlayerImpl dbmPlayerImpl) {
        this.dbmPlayerImpl = dbmPlayerImpl;
    }
}
