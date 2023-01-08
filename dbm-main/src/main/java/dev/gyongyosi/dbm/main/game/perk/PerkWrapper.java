package dev.gyongyosi.dbm.main.game.perk;

import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;

public class PerkWrapper implements ComponentWrapper {
    private final ComponentOwner componentOwner;
    private final Perk perk;
    private final PerkConfig config;

    public PerkWrapper(ComponentOwner componentOwner, Perk perk) {
        this.componentOwner = componentOwner;
        this.perk = perk;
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
        return null;
    }

    @Override
    public String getDisplayName() {
        return null;
    }

    @Override
    public String getDescription() {
        return null;
    }

    @Override
    public boolean isEnabled() {
        return false;
    }
}
