package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealFinishedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.ProtectionHitEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.SafeHookRescueEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.StunnedKillerEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.WeAreGonnaLiveForever;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.HashSet;
import java.util.Set;

@SuppressWarnings("unused")
public class WeAreGonnaLiveForeverImpl implements WeAreGonnaLiveForever {
    @Inject
    private Perk<WeAreGonnaLiveForever> perk;

    @Inject
    private Survivor survivor;

    private final Set<DbmPlayer> endurancedSurvivors = new HashSet<>();

    private double percentage = 1;
    private long seconds = 10;
    private int tokens = 0;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number)perk.getConfig().get("percentage")).doubleValue();
        seconds = ((Number)perk.getConfig().get("seconds")).longValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.READY);
    }

    @EventHandler
    public void onHeal(GetHealProgressEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && e.getHealed().getHealth().getState() == HealthStateEnum.DYING) {
            e.addOperation(MathOperationEnum.MULTIPLY, 1 + percentage);
        }
    }

    @EventHandler
    public void onSafeHook(SafeHookRescueEvent e) {
        if (e.getRescuer().equals(perk.getDbmPlayer())) {
            setTokens(tokens + 1);
        }
    }

    @EventHandler
    public void onProtection(ProtectionHitEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
            setTokens(tokens + 1);
        }
    }

    @EventHandler
    public void onStunRescue(StunnedKillerEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && e.isCarryingSurvivorRescued()) {
            setTokens(tokens + 1);
        }
    }

    @EventHandler
    public void onHealFinished(HealFinishedEvent e) {
        if (e.getBeforeState() == HealthStateEnum.DYING && e.getHealers().contains(survivor) && tokens > 0) {
            e.getDbmPlayer().getStatusEffectOfType(Endurance.class).ifPresent(end -> {
                end.on(seconds * 20);
                var toggleable = e.getTrial().createToggleable(seconds * 20);
                toggleable.addRunnable(ToggleableEventTypeEnum.OFF, () -> onOff(e.getDbmPlayer()));
                toggleable.on();
            });
            setTokens(tokens - 1);
        }
    }

    private void onOff(DbmPlayer player) {
        if (endurancedSurvivors.contains(player)) {
            player.getStatusEffectOfType(Endurance.class).ifPresent(StatusEffect::off);
            endurancedSurvivors.remove(player);
        }
    }

    @EventHandler
    public void onConspicuous(ConspicuousEvent e) {
        onOff(e.getConspicuousPlayer());
    }

    private void setTokens(int tokens) {
        this.tokens = tokens;
        perk.getPerkItem().setStatus(tokens == 0 ? PerkStatusEnum.READY : PerkStatusEnum.ENABLED);
        if (tokens > 0)
            perk.getPerkItem().setAmount(tokens);
    }
}
