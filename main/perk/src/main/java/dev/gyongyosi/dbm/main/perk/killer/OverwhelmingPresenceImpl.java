package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.OverwhelmingPresence;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.OverwhelmingPresenceEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class OverwhelmingPresenceImpl implements OverwhelmingPresence {
    @Inject
    private Perk<PerkCore> perk;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        processPlayer(e.getDbmPlayer());
    }

    private void processPlayer(DbmPlayer player) {
        if (player instanceof Survivor s && s.getHealth().getState().isInGame()) {
            if (player.equals(perk.getDbmPlayer())) {
                player.getTrial().getSurvivors().forEach(this::processPlayer);
            } else if (perk.getDbmPlayer() instanceof Killer k) {
                if (k.isInTerrorRadius(player.getLocation()))
                    player.getStatusEffectOfType(OverwhelmingPresenceEffect.class).ifPresent(StatusEffect::on);
                else
                    player.getStatusEffectOfType(OverwhelmingPresenceEffect.class).ifPresent(StatusEffect::off);
            }
        }
    }
}
