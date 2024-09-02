package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.ConspicuousEvent;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.ExitGatesPoweredEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HealthStateChangedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.HookRescueEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatus;
import dev.gyongyosi.dbm.api.game.perk.survivor.DecisiveStrike;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.Reason;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class DecisiveStrikeImpl implements DecisiveStrike {

    @Inject
    private Perk<DecisiveStrike> perk;

    private Toggleable toggleable = null;

    private int stunSeconds = 4;
    private boolean disabled = false;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        long seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        stunSeconds = ((Number) perk.getConfig().get("stunSeconds")).intValue();
        perk.getPerkItem().setStatus(PerkStatus.DISABLED);
        toggleable = e.getTrial().createToggleable(seconds * 20);
        toggleable.addRunnable(ToggleableEventTypeEnum.ON, () -> perk.getPerkItem().setStatus(PerkStatus.ENABLED));
        toggleable.addRunnable(ToggleableEventTypeEnum.OFF, () -> perk.getPerkItem().setStatus(PerkStatus.DISABLED));
    }

    @EventHandler
    public void onUnhook(HookRescueEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && !disabled) {
            toggleable.on();
        }
    }

    @EventHandler
    public void onPickUp(HealthStateChangedEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer()) && toggleable.isOn()) {
            activate();
        }
    }

    private void activate() {
        var survivor = (Survivor) perk.getDbmPlayer();
        var optSC = perk.getDbmPlayer().getTrial().createSkillCheck(survivor, createSkillCheckReason(), 1, SkillCheckSpeedEnum.NORMAL);
        if (optSC.isPresent()) {
            var skillCheck = optSC.get();
            skillCheck.addGreatRunnable(this::stun);
            skillCheck.addGoodRunnable(this::stun);
            survivor.showSkillCheck(skillCheck);
            disabled = true;
            toggleable.off();
        }
    }

    private void stun() {
        var survivor = (Survivor) perk.getDbmPlayer();
        survivor.stun(stunSeconds * 20, createStunReason());
        survivor.getTrial().setObsession(survivor);
    }

    private SkillCheckReason createSkillCheckReason() {
        return new SkillCheckReasonBuilder().setDbmPlayer(perk.getDbmPlayer()).setPerk(perk).build();
    }

    private Reason createStunReason() {
        return createSkillCheckReason();
    }

    @EventHandler
    public void onExitGates(ExitGatesPoweredEvent e) {
        disabled = true;
        toggleable.off();
    }

    @EventHandler
    public void onConspicuous(ConspicuousEvent e) {
        if (e.getConspicuousPlayer().equals(perk.getDbmPlayer()) && toggleable.isOn()) {
            disabled = true;
            toggleable.off();
            e.getConspicuousPlayer().addPoints(PointCategoryEnum.SURVIVAL, 50, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_CONSPICUOUSACTION), true);
        }
    }
}
