package dev.gyongyosi.dbm.main.game.perk;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.perk.PerkItem;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;

public class PerkImpl<T extends PerkCore> extends ComponentImpl implements Perk<T> {
    private final T perkCore;
    private PerkItem perkItem;
    private DbmPlayerImpl dbmPlayerImpl;

    public PerkImpl(Class<T> perkCore) {
        super(DeadByMoonlightApi.getApiInstance().getOwnerOf(perkCore).orElseThrow(), DeadByMoonlightApi.getApiInstance().getConfigOfCore(perkCore).orElseThrow());
        this.perkCore = DeadByMoonlightApi.getApiInstance().instantiateCore(perkCore);
    }

    @Override
    public T getCore() {
        return perkCore;
    }

    @Override
    public DbmPlayer getDbmPlayer() {
        return dbmPlayerImpl;
    }

    @Override
    public PerkConfig getConfig() {
        return (PerkConfig) super.getConfig();
    }

    @Override
    public PerkItem getPerkItem() {
        return perkItem;
    }

    public void setDbmPlayer(DbmPlayerImpl dbmPlayerImpl) {
        this.dbmPlayerImpl = dbmPlayerImpl;
    }

    public void setPerkItem(PerkItem perkItem) {
        if (this.perkItem == null)
            this.perkItem = perkItem;
        else
            throw new IllegalStateException("PerkItem is already set.");
    }
}
