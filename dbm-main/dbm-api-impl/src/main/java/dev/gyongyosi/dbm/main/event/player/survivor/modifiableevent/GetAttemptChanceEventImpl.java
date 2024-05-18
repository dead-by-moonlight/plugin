package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetAttemptChanceEvent;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;

public class GetAttemptChanceEventImpl extends ModifiablePlayerEventImpl implements GetAttemptChanceEvent {
    private static final double ATTEMPT_CHANCE = 0.04;

    public GetAttemptChanceEventImpl(SurvivorImpl survivorImpl) {
        super(survivorImpl, ATTEMPT_CHANCE);
    }
}
