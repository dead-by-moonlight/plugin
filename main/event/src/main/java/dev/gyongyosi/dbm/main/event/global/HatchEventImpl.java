package dev.gyongyosi.dbm.main.event.global;

import dev.gyongyosi.dbm.api.event.global.HatchEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.main.event.EventImpl;

public class HatchEventImpl extends EventImpl implements HatchEvent {
    private final WorldObject<Hatch> hatch;

    public HatchEventImpl(Trial trial, WorldObject<Hatch> hatch) {
        super(trial);
        this.hatch = hatch;
    }

    @Override
    public WorldObject<Hatch> getWorldObject() {
        return hatch;
    }
}
