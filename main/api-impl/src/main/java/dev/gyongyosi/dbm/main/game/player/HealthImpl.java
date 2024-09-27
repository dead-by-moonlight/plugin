package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.Health;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.DeathReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.message.MessageBuilder;
import dev.gyongyosi.dbm.api.message.MessageColorEnum;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.main.event.player.survivor.*;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class HealthImpl implements Health {
    /**
     * Determines how many ticks does it take for Survivors to bleed out on the ground. This is the value of the bleed out progress at the beginning of the Game.
     * Equals 1200.
     */
    public static final int START_BLEED_OUT_VALUE = 1200;
    public static final int START_DEEP_WOUND_TIME = 80;
    private static final Set<HealthStateEnum> CAN_SELF_HEAL_STATES = EnumSet.of(HealthStateEnum.DEEP_WOUND, HealthStateEnum.DYING);
    private static final Set<HealthStateEnum> POSSIBLE_SELF_HEAL_STATES = EnumSet.of(HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND, HealthStateEnum.DYING);

    private final Logger logger;
    private final SurvivorImpl survivor;
    private HealthStateEnum state = HealthStateEnum.HEALTHY;
    private final Toggleable bleedOutTimer;
    private final Toggleable deepWoundTimer;
    private int bleedOutProgress = HealthImpl.START_BLEED_OUT_VALUE;
    private int deepWoundTimeLeft = START_DEEP_WOUND_TIME;
    private final List<Pair<UUID, DbmPlayerImpl>> auraList = new LinkedList<>();
    private int hookCount = 0;
    private HookManager hookManager;
    private HealManager healManager;

    protected HealthImpl(SurvivorImpl survivor) {
        this.survivor = survivor;
        this.logger = survivor.getLogger();
        this.bleedOutTimer = survivor.getTrial().createToggleableTimer(0, 5);
        bleedOutTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::bleed);
        this.deepWoundTimer = survivor.getTrial().createToggleableTimer(0, 5);
        deepWoundTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::deepWoundTick);
    }

    protected final void setHookManager(HookManager hookManager) {
        this.hookManager = hookManager;
    }

    protected final void setHealManager(HealManager healManager) {
        this.healManager = healManager;
    }

    @Override
    public final HealthStateEnum getState() {
        return state;
    }

    @Override
    public int getBleedOutTimeLeft() {
        return bleedOutProgress;
    }

    protected boolean isSelfHealAllowed() {
        if (POSSIBLE_SELF_HEAL_STATES.contains(state)) {
            var e = new CanSelfHealEventImpl(survivor, CAN_SELF_HEAL_STATES.contains(state));
            survivor.getTrial().runEvent(e);
            return !e.isCancelled() && e.canSelfHeal();
        }
        return false;
    }

    void damage() {
        HealthStateEnum to;
        switch (state) {
            case HealthStateEnum.HEALTHY -> to = HealthStateEnum.INJURED;
            case HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND -> to = HealthStateEnum.DYING;
            default -> {
                return;
            }
        }
        DamageToStateEventImpl e = new DamageToStateEventImpl(survivor, to);
        survivor.getTrial().runEvent(e);
        switch (e.getTo()) {
            case INJURED -> setInjured(true);
            case DEEP_WOUND -> setDeepWound(true);
            case DYING -> setDying();
            default -> throw new IllegalStateException("Illegal getTo state: " + e.getTo());
        }
        hookManager.safeHookRescueReset();
        healManager.damage();
        SurvivorDamagedEventImpl e2 = new SurvivorDamagedEventImpl(survivor);
        survivor.getTrial().runEvent(e2);
    }

    private void changeHealthState(HealthStateEnum to) {
        HealthStateEnum before = state;
        removeAuras();
        state = to;
        healManager.resetProgress();
        notifyPlayer();
        Trial trial = survivor.getTrial();
        try {
            updatePlayer();
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to update the player.", e);
            survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        HealthStateChangedEventImpl event = new HealthStateChangedEventImpl(survivor, before, to);
        trial.runEvent(event);
        if (trial.getInProgress()) {
            ((TrialImpl) trial).updateObjectivesDisplay();
            if (state == HealthStateEnum.DYING)
                try {
                    setPlayerOnGround();
                } catch (ImplementationException e) {
                    logger.log(Level.WARNING, "There was an error while trying to set player on the ground.", e);
                    survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                }
            switch (to) {
                case HEALTHY ->
                        trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_HEALTHY, survivor.getDisplayName()));
                case INJURED ->
                        trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_INJURED, survivor.getDisplayName()));
                case DEEP_WOUND ->
                        trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_DEEP_WOUND, survivor.getDisplayName()));
                case DYING ->
                        trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_DOWNED, survivor.getDisplayName()));
                default -> {
                    // Do nothing
                }
            }
            addAuras(to);
            if (to == HealthStateEnum.DEEP_WOUND) {
                deepWoundTimeLeft = START_DEEP_WOUND_TIME;
                deepWoundTimer.on();
            } else
                deepWoundTimer.off();

            if (to == HealthStateEnum.DYING) {
                bleedOutTimer.on();
            } else {
                bleedOutTimer.off();
            }
        }
    }

    private void notifyPlayer() {
        switch (state) {
            case HEALTHY ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_HEALTHY_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_HEALTHY_SUBTITLE), 5, 30, 5);
            case INJURED ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_INJURED_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_INJURED_SUBTITLE), 5, 40, 5);
            case DEEP_WOUND ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_DEEP_WOUND_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_DEEP_WOUND_SUBTITLE), 5, 60, 5);
            case DYING ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_DOWNED_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_DOWNED_SUBTITLE), 5, 60, 5);
            case ON_KILLER ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_PICKED_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_PICKED_SUBTITLE), 5, 40, 5);
            case ON_HOOK ->
                    survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_HOOKED_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_HOOKED_SUBTITLE), 5, 40, 5);
            default -> {
                // No notification required.
            }
        }
    }

    protected abstract void updatePlayer() throws ImplementationException;

    protected abstract void setPlayerOnGround() throws ImplementationException;

    @Override
    public final double getHealProgress() {
        return healManager.progress;
    }

    @Override
    public void setHealProgress(double progress) {
        if (progress < 0)
            throw new IllegalArgumentException("Progress cannot be a negative value.");
        healManager.setHealProgress(progress);
    }

    @Override
    public final void resetHealProgress() {
        healManager.resetProgress();
    }

    @Override
    public final int getMaxHealProgress() {
        return healManager.getMaxProgress();
    }

    public boolean isFirstStage() {
        return hookCount == 1;
    }

    @Override
    public void setHealthy() {
        changeHealthState(HealthStateEnum.HEALTHY);
    }

    @Override
    public void setInjured(boolean speedBoost) {
        boolean wasHealthy = getState() == HealthStateEnum.HEALTHY;
        changeHealthState(HealthStateEnum.INJURED);
        if (wasHealthy) {
            survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_INJURED));
        }
        if (speedBoost) {
            giveSpeedBoost();
        }
    }

    @Override
    public void setDeepWound(boolean speedBoost) {
        boolean wasInjured = getState() == HealthStateEnum.INJURED;
        changeHealthState(HealthStateEnum.DEEP_WOUND);
        if (wasInjured) {
            survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_DEEP_WOUNDS));
        }
        if (speedBoost) {
            giveSpeedBoost();
        }
    }

    private void giveSpeedBoost() {
        survivor.getStatusEffectOfType(Haste.class).ifPresent(h -> {
            h.getCore().addBoost(0.5, 40);
            h.on(40);
        });
    }

    @Override
    public void setDying() {
        changeHealthState(HealthStateEnum.DYING);
        survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_DOWNED));
    }

    private void bleed() {
        bleedOutProgress--;
        survivor.updateBars();
        survivor.getTrial().updateObjectives();
        if (bleedOutProgress <= 0) {
            setDead(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_BLED_OUT, survivor.getDisplayName()), DeathReasonEnum.BLED_OUT);
        }
    }

    private void deepWoundTick() {
        if (state == HealthStateEnum.DEEP_WOUND && !survivor.isSprinting() && survivor.getHealth().getHealers().isEmpty()) {
            deepWoundTimeLeft--;
            survivor.updateBars();
            survivor.getTrial().updateObjectives();
            if (deepWoundTimeLeft <= 0) {
                setDying();
            }
        }
    }

    protected void setOnKiller() {
        changeHealthState(HealthStateEnum.ON_KILLER);
        survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_PICKED));
    }

    @Override
    public void setOnHook(Hook hook) {
        if (getState() == HealthStateEnum.ON_KILLER && hook.isFree()) {
            Trial trial = survivor.getTrial();
            survivor.teleport(hook.getPlayerPosition());
            ((HookImpl) hook).setSurvivor(survivor);
            changeHealthState(HealthStateEnum.ON_HOOK);
            hookCount++;
            if (hookCount == 3) {
                hookManager.sacrifice();
            } else {
                trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_HOOKED, survivor.getDisplayName()));
                hookManager.onHook();
            }
        }
    }

    @Override
    public void setDead(String announcement, DeathReasonEnum reason) {
        var game = (TrialImpl) survivor.getTrial();
        game.runEvent(new SurvivorDiedEventImpl(survivor, reason));
        changeHealthState(HealthStateEnum.DEAD);
        if (announcement != null)
            game.announce(new MessageBuilder().setMessage(announcement).setColor(MessageColorEnum.YELLOW).toMessage());
        game.addSpectator(survivor);
        survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_DIED_TITLE),
                LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_DIED_SUBTITLE), 10, 60, 10);
        ((TrialImpl) survivor.getTrial()).tryEnd(false);
    }

    @Override
    public int getHookStage() {
        return hookCount;
    }

    @Override
    public int getDeepWoundTimeLeft() {
        return deepWoundTimeLeft;
    }

    @Override
    public Set<Survivor> getHealers() {
        return healManager.healers.copy();
    }

    void setEscaped(EscapeReasonEnum method) {
        survivor.addPoints(PointCategoryEnum.SURVIVAL, 5000, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_SURVIVED), true);
        survivor.getTrial().announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_ESCAPED, survivor.getDisplayName()));
        survivor.getTrial().runEvent(new SurvivorEscapedEventImpl(survivor, method));
        changeHealthState(HealthStateEnum.ESCAPED);
        survivor.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ESCAPED_TITLE),
                LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ESCAPED_SUBTITLE), 10, 60, 10);
        var game = (TrialImpl) survivor.getTrial();
        game.addSpectator(survivor);
        ((TrialImpl) survivor.getTrial()).tryEnd(false);
    }

    private void removeAuras() {
        auraList.forEach(p -> p.second().getAura().removeVisibility(p.first()));
        auraList.clear();
    }

    private void addAuras(HealthStateEnum newState) {
        var reasonBuilder = new AuraReasonBuilder().setDbmPlayer(survivor).setVisibility(true);
        switch (newState) {
            case DYING -> reasonBuilder.setDying(true);
            case ON_HOOK -> reasonBuilder.setOnHook(true);
            default -> {
                return;
            }
        }
        for (Survivor s : survivor.getTrial().getSurvivors()) {
            var optA = s.getAura().setVisibility(reasonBuilder.build());
            optA.ifPresent(uuid -> auraList.add(new Pair<>(uuid, (SurvivorImpl) s)));
        }
        if (newState == HealthStateEnum.ON_HOOK) {
            survivor.getTrial().getKiller().ifPresent(k -> {
                var opt = survivor.getAura().setVisibility(new AuraReasonBuilder().setDbmPlayer(k).setOnHook(true).setVisibility(true).build());
                opt.ifPresent(uuid -> auraList.add(new Pair<>(uuid, survivor)));
            });
            survivor.getTrial().getSurvivors().forEach(s ->
                    survivor.getAura().setVisibility(new AuraReasonBuilder().setDbmPlayer(s).setOnHook(true).setVisibility(true).build()).ifPresent(uuid ->
                            auraList.add(new Pair<>(uuid, survivor))));
        }
    }

    public void cleanUp() {
        bleedOutTimer.off();
        deepWoundTimer.off();
        hookManager.clear();
    }

    HookManager getHookManager() {
        return hookManager;
    }

    HealManager getHealManager() {
        return healManager;
    }

    protected abstract class HookManager {
        private static final int SAFE_HOOK_RESCUE_TIME = 40;
        public static final int MAX_PROGRESS = 480;

        private final Toggleable timer;
        private final Toggleable struggleTimer;
        private final Toggleable safeHookRescueBukkitTimer;

        private int sacrificeProgress = 0;
        private int skillCheckLength = 12;
        private SurvivorImpl unhooker;
        private int safeHookCountdown = HookManager.SAFE_HOOK_RESCUE_TIME;

        protected HookManager() {
            this.timer = survivor.getTrial().createToggleableTimer(0, 5);
            this.timer.addRunnable(ToggleableEventTypeEnum.TICK, this::cooldownTickEvent);
            this.struggleTimer = survivor.getTrial().createToggleableTimer(0, 109);
            this.struggleTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::struggleCooldownOnTick);
            this.safeHookRescueBukkitTimer = survivor.getTrial().createToggleableTimer(0, 5);
            this.safeHookRescueBukkitTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::safeHookRescueTimerTickEvent);
        }

        void onHook() {
            if (hookCount == 1) {
                survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_ATTEMPT));
                survivor.getTrial().getKiller().ifPresent(killer -> killer.addPoints(PointCategoryEnum.SACRIFICE, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_CAUGHT), true));
            } else if (hookCount == 2) {
                sacrificeProgress = HookManager.MAX_PROGRESS / 2;
                enterSecondState();
            }
            timer.on();
        }

        private int getSkillCheckLength() {
            int res = skillCheckLength;
            if (skillCheckLength > 1) {
                skillCheckLength--;
            }
            return res;
        }

        private void struggleCooldownOnTick() {
            var optS = survivor.getTrial().createSkillCheck(survivor, new SkillCheckReasonBuilder().setStruggling(true).build(), getSkillCheckLength(), SkillCheckSpeedEnum.NORMAL);
            if (optS.isPresent()) {
                var skillCheck = optS.get();
                skillCheck.addFailRunnable(this::failedStruggle);
                skillCheck.addGoodRunnable(this::struggleGood);
                skillCheck.addGreatRunnable(this::struggleGreat);
                survivor.showSkillCheck(skillCheck);
            }
        }

        private void failedStruggle() {
            sacrificeProgress += 80;
            simulateDamageHandled();
        }

        private void cooldownTickEvent() {
            if (state != HealthStateEnum.ON_HOOK) {
                timer.off();
                clear();
            } else {
                sacrificeProgress++;
                if (!((TrialImpl) survivor.getTrial()).areThereLivingSurvivors())
                    sacrificeProgress = HookManager.MAX_PROGRESS;
                if (sacrificeProgress < HookManager.MAX_PROGRESS) {
                    if (sacrificeProgress >= HookManager.MAX_PROGRESS / 2 && hookCount == 1) {
                        enterSecondState();
                        hookCount++;
                    }
                    try {
                        updateHealthBar();
                    } catch (ImplementationException e) {
                        logger.log(Level.WARNING, "There was an error while trying to update a player's health bar.", e);
                        survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                    }
                    // TODO Objective
                    //updateHookedInt(HookManager.MAX_PROGRESS - (int)Math.floor(sacrificeProgress));
                } else if (state != HealthStateEnum.DEAD) {
                    sacrifice();
                }
                survivor.getTrial().updateObjectives();
            }
        }

        private void enterSecondState() {
            hookCount = 2;
            survivor.getTrial().getKiller().ifPresent(killer -> killer.addPoints(PointCategoryEnum.SACRIFICE, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_ENTITY), true));
            survivor.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_HOOKED));
            struggleTimer.on();
        }

        private void sacrifice() {
            Trial trial = survivor.getTrial();
            timer.off();
            struggleTimer.off();
            trial.getKiller().ifPresent(killer -> killer.addPoints(PointCategoryEnum.SACRIFICE, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_SACRIFICE), true));
            if (trial.isEndgame())
                trial.getKiller().ifPresent(killer -> killer.addPoints(PointCategoryEnum.SACRIFICE, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_LATESACRIFICE), true));
            setDead(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_SACRIFICED, survivor.getDisplayName()), DeathReasonEnum.SACRIFICED);
            clear();
        }

        private void struggleGreat() {
            survivor.addPoints(PointCategoryEnum.SURVIVAL, 100, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GREATSKILL), true);
        }

        private void struggleGood() {
            survivor.addPoints(PointCategoryEnum.SURVIVAL, 50, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_STRUGGLE), true);
        }

        private void safeHookRescueTimerTickEvent() {
            safeHookCountdown--;
            if (safeHookCountdown <= 0)
                successfulSafeHookRescue();
        }

        private void safeHookRescueReset() {
            unhooker = null;
            safeHookCountdown = HookManager.SAFE_HOOK_RESCUE_TIME;
        }

        private void successfulSafeHookRescue() {
            if (unhooker != null) {
                unhooker.addPoints(PointCategoryEnum.ALTRUISM, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_SAFEHOOK), true);
                survivor.getTrial().runEvent(new SafeHookRescueEventImpl(survivor, unhooker));
            }
            safeHookRescueReset();
        }

        void setUnhooker(SurvivorImpl unhooker) {
            this.unhooker = unhooker;
            safeHookRescueBukkitTimer.on();
        }

        void clear() {
            struggleTimer.off();
            timer.off();
            if (unhooker == null)
                safeHookRescueBukkitTimer.off();
        }

        /**
         * Gets called whenever a Survivor's attempt to unhook themselves failed.
         */
        public void attemptFailed() {
            sacrificeProgress += 80;
            simulateDamageHandled();
        }

        public int getSacrificeProgress() {
            return sacrificeProgress;
        }

        public int getHookCount() {
            return hookCount;
        }

        private void simulateDamageHandled() {
            try {
                simulateDamage();
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to simulate damaging a player.", e);
                survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }
        }

        protected abstract void simulateDamage() throws ImplementationException;

        protected abstract void updateHealthBar() throws ImplementationException;
    }
}
