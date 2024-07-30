package dev.gyongyosi.dbm.main.event.player.both.modifiableevent;

import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetPlayerAuraVisibilityRemovalDelayEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetPlayerAuraVisibilityRemovalDelayEventImpl extends ModifiablePlayerEventImpl implements GetPlayerAuraVisibilityRemovalDelayEvent {
    private final DbmPlayer seer;

    public GetPlayerAuraVisibilityRemovalDelayEventImpl(DbmPlayer dbmPlayer, DbmPlayer seer) {
        super(dbmPlayer, 0);
        this.seer = seer;
    }

    @Override
    public DbmPlayer getSeer() {
        return seer;
    }
}
