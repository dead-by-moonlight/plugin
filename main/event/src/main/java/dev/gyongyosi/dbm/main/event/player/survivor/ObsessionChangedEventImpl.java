package dev.gyongyosi.dbm.main.event.player.survivor;

import dev.gyongyosi.dbm.api.event.player.survivor.ObsessionChangedEvent;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.PlayerEventImpl;

public class ObsessionChangedEventImpl extends PlayerEventImpl implements ObsessionChangedEvent {
    private final Survivor oldObsession;

    public ObsessionChangedEventImpl(DbmPlayer dbmPlayer, Survivor oldObsession) {
        super(dbmPlayer);
        this.oldObsession = oldObsession;
    }

    @Override
    public Survivor getOldObsession() {
        return oldObsession;
    }
}
