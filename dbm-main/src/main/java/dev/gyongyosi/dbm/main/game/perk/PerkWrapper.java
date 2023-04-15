package dev.gyongyosi.dbm.main.game.perk;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;

public class PerkWrapper implements ComponentWrapper {
    private final ComponentOwner componentOwner;
    private final Perk perk;
    private final PerkConfig config;

    public PerkWrapper(ComponentOwner componentOwner, Perk perk, DbmPlayer dbmPlayer) {
        this.componentOwner = componentOwner;
        this.perk = perk;
        this.perk.setPlayer(dbmPlayer);
        this.config = componentOwner.getPerkConfigList().stream().filter(c -> perk.getClass().getName().equals(c.getClassPath())).findFirst().orElseThrow();
        perk.setConfiguration(config);
    }

    public Perk getPerk() {
        return perk;
    }

    @Override
    public ComponentOwner getOwner() {
        return componentOwner;
    }

    @Override
    public String getId() {
        return config.getConfigName();
    }

    @Override
    public String getDisplayName() {
        return config.getDisplayName();
    }

    @Override
    public String getDescription() {
        return config.getDescription();
    }

    public void init() {
        // TODO
    }
}
