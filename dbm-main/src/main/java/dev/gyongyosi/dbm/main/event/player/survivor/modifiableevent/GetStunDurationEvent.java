package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.ModifiableEvent;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.PlayerEvent;
import dev.gyongyosi.dbm.main.game.player.Survivor;

public class GetStunDurationEvent extends PlayerEvent implements ModifiableEvent<Integer> {

    private int duration;
    public GetStunDurationEvent(Survivor survivor, int duration) {
        super(survivor);
        this.duration = duration;
    }

    @Override
    public Integer getValue() {
        return duration;
    }

    @Override
    public void setValue(Integer value) {
        duration = value;
    }
}
