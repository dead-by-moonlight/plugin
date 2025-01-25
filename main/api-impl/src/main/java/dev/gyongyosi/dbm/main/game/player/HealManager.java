package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.ReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Endurance;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.event.player.survivor.HealFinishedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.HookRescueEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetAttemptChanceEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetHealProgressEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetRecoverMaxPercentageEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetSkillCheckChanceEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuProcessImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class HealManager {
    protected static final int MAX_HEAL_PROGRESS = 16;
    private static final int MAX_UNHOOK_PROGRESS = 3;
    private static final int MAX_MEND_PROGRESS = 8;
    private static final double HEAL_SKILL_CHECK_CHANCE = 0.07;
    private static final Set<HealthStateEnum> INTERRUPT_STATES = EnumSet.of(HealthStateEnum.DYING, HealthStateEnum.ON_HOOK);
    private static final Set<HealthStateEnum> CANT_BE_HEALED = EnumSet.of(HealthStateEnum.HEALTHY, HealthStateEnum.DEAD, HealthStateEnum.ESCAPED, HealthStateEnum.DEEP_WOUND);
    private final SurvivorImpl survivorImpl;
    final Healers healers = new Healers();
    private final Toggleable timer;
    protected double progress = 0;
    private double attemptProgress = 0;
    private final MenuImpl menuImpl;
    private final MenuProcessImpl menuProcessImpl;
    private final Random r = new Random();
    private final Logger logger;

    protected HealManager(Logger logger, SurvivorImpl survivorImpl) {
        this.logger = Objects.requireNonNull(logger);
        this.survivorImpl = Objects.requireNonNull(survivorImpl);
        this.timer = survivorImpl.getTrial().createToggleableTimer(0, 10);
        this.timer.addRunnable(ToggleableEventTypeEnum.TICK, this::cooldownTickEvent);
        menuImpl = new MenuImpl(MenuSizeEnum.ROW.getSize(), survivorImpl.getDisplayName());
        menuProcessImpl = new MenuProcessImpl(menuImpl, s -> removeSurvivor((SurvivorImpl) s));
        timer.on();
        resetInventory();
    }

    public void addSurvivor(SurvivorImpl healer) {
        HealthStateEnum state = survivorImpl.getHealth().getState();
        if (!healers.contains(healer)) {
            int limit = switch (state) {
                case INJURED, DYING, DEEP_WOUND -> 2;
                case ON_HOOK, ON_KILLER -> 1;
                default -> 0;
            };
            if (healers.size() < limit) {
                if (healer.equals(survivorImpl) && healers.size() > 0 && !healers.contains(survivorImpl)) {
                    healer.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_HEAL_FAILSELF));
                    return;
                } else if (!healer.equals(survivorImpl) && healers.contains(survivorImpl) && !INTERRUPT_STATES.contains(state)) {
                    healer.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_HEAL_SELF));
                    return;
                }
                if (!healer.equals(survivorImpl)) {
                    if (INTERRUPT_STATES.contains(state)) {
                        healers.remove(survivorImpl);
                    }
                    healers.add(healer);
                    healer.getMenuManager().addProcess(menuProcessImpl);
                } else if (state == HealthStateEnum.ON_KILLER || state == HealthStateEnum.ON_HOOK || state == HealthStateEnum.INJURED || state == HealthStateEnum.DYING || state == HealthStateEnum.DEEP_WOUND) {
                    healers.add(healer);
                }
            } else {
                healer.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_HEAL_FULL));
            }
        }
    }

    public void removeSurvivor(SurvivorImpl healer) {
        healers.remove(healer);
    }

    private void resetInventory() {
        for (int i = 0; i < 9; i++) {
            menuImpl.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.RED_STAINED_GLASS_PANE));
        }
    }

    protected void updateInventory() {
        resetInventory();
        int maxProgress = getMaxProgress();
        double percent = progress / maxProgress * 100;
        for (int i = 0; i < 9; i++) {
            if ((i + 1) * 10 < percent) {
                menuImpl.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.GREEN_STAINED_GLASS_PANE));
            } else
                break;
        }
    }

    protected int getMaxProgress() {
        return switch (survivorImpl.getHealth().getState()) {
            case INJURED, DYING, ON_KILLER -> MAX_HEAL_PROGRESS;
            case ON_HOOK -> MAX_UNHOOK_PROGRESS;
            case DEEP_WOUND -> MAX_MEND_PROGRESS;
            default -> 0;
        };
    }

    private void cooldownTickEvent() {
        heal();
        if (survivorImpl.getHealth().getState() == HealthStateEnum.ON_KILLER)
            healers.remove(survivorImpl);
        else if (healers.contains(survivorImpl) && survivorImpl.getHealth().getState() == HealthStateEnum.DYING && progress >= getRecoveryProgress()) {
            healers.remove(survivorImpl);
            survivorImpl.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_TIP_RECOVER));
        }
    }

    private double getRecoveryProgress() {
        var e = new GetRecoverMaxPercentageEventImpl(survivorImpl);
        survivorImpl.getTrial().runEvent(e);
        double maxRecoveryPercentage = Math.clamp(e.calculateResult(), 0.0, 1.0);
        return MAX_HEAL_PROGRESS * maxRecoveryPercentage;
    }

    private void heal() {
        HealthStateEnum state = survivorImpl.getHealth().getState();
        //Regular healing
        if (!CANT_BE_HEALED.contains(state) && healers.size() > 0 && (state != HealthStateEnum.ON_HOOK || !healers.contains(survivorImpl))) {
            double healAmount = 0;
            int maxProgress = getMaxProgress();
            for (SurvivorImpl s : healers) {
                GetHealProgressEventImpl event = new GetHealProgressEventImpl(s, survivorImpl);
                if (s.equals(survivorImpl) && state == HealthStateEnum.DYING)
                    event.addOperation(MathOperationEnum.DIVIDE, 2);
                s.getTrial().runEvent(event);
                double thisHealAmount = event.calculateResult();
                if (event.isSelfHeal() && state == HealthStateEnum.DYING) {
                    var recoveryProgress = getRecoveryProgress();
                    if (progress + thisHealAmount > recoveryProgress) {
                        thisHealAmount = recoveryProgress - progress;
                    }
                }
                if (s.equals(survivorImpl)) {
                    switch (state) {
                        case INJURED ->
                                s.addPoints(PointCategoryEnum.SURVIVAL, (thisHealAmount / HealManager.MAX_HEAL_PROGRESS) * 300.0, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HEAL), false);
                        case ON_KILLER ->
                                s.addPoints(PointCategoryEnum.SURVIVAL, (thisHealAmount / HealManager.MAX_HEAL_PROGRESS) * 400.0, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_WIGGLE), false);
                        case DYING ->
                                s.addPoints(PointCategoryEnum.SURVIVAL, (thisHealAmount / HealManager.MAX_HEAL_PROGRESS) * 316.0, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_RECOVERY), false);
                        default -> {
                            // No progress points for the rest of health states
                        }
                    }
                } else {
                    switch (state) {
                        case INJURED, DYING ->
                                s.addPoints(PointCategoryEnum.SURVIVAL, (thisHealAmount / HealManager.MAX_HEAL_PROGRESS) * (moreHealPoints() ? 700.0 : 500.0), LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HEAL), false);
                        default -> {
                            // No progress points for the rest of health states
                        }
                    }
                }
                if (state != HealthStateEnum.ON_KILLER && state != HealthStateEnum.ON_HOOK && (state != HealthStateEnum.DYING || !survivorImpl.equals(s))) {
                    double chance = r.nextDouble();
                    GetSkillCheckChanceEventImpl event2 = new GetSkillCheckChanceEventImpl(s, new SkillCheckReasonBuilder().setHealing(true).setDbmPlayer(s).build(), HEAL_SKILL_CHECK_CHANCE);
                    s.getTrial().runEvent(event2);
                    if (!event2.isCancelled() && chance < event2.calculateResult() && s.getSkillCheck().isEmpty()) {
                        var optional = survivorImpl.getTrial().createSkillCheck(s, new SkillCheckReasonBuilder().setHealing(true).setDbmPlayer(survivorImpl).build());
                        if (optional.isEmpty())
                            return;

                        SkillCheck sc = optional.get();
                        sc.addGreatRunnable(() -> {
                            s.addPoints(PointCategoryEnum.ALTRUISM, 150, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GREATSKILL), true);
                            progress += HealManager.MAX_HEAL_PROGRESS * 0.05;
                            updateInventory();
                        });
                        sc.addGoodRunnable(() -> {
                            s.addPoints(PointCategoryEnum.ALTRUISM, 50, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GOODSKILL), true);
                            updateInventory();
                        });
                        sc.addFailRunnable(() -> {
                            this.progress = Math.max(0, this.progress - getMaxProgress() * 0.4);
                            survivorImpl.getTrial().getKiller().ifPresent(killer -> killer.alert(new AlertReasonBuilder().setSkillCheckFail().setDbmPlayer(s).build(), survivorImpl.getLocation()));
                            for (var s2 : copyHealers()) {
                                s2.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_HEAL_FAIL, s.getDisplayName()));
                            }
                            for (Survivor s2 : survivorImpl.getTrial().getSurvivors()) {
                                try {
                                    showFailRunnableEffect(s2);
                                } catch (ImplementationException e) {
                                    logger.log(Level.WARNING, "There was an error while trying to show heal fail skill check effects.", e);
                                    s2.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                                }
                            }
                            updateInventory();
                            var players = new ArrayList<DbmPlayer>(survivorImpl.getTrial().getSurvivors());
                            survivorImpl.getTrial().getKiller().ifPresent(players::add);
                            var sound = survivorImpl.getTrial().createSoundSource(SoundEffectTypeEnum.HEAL_SKILL_CHECK_FAIL, players, survivorImpl.getLocation(), 32, 1, 0);
                            sound.on();
                        });
                        s.showSkillCheck(sc);
                    }
                }
                healAmount += thisHealAmount;
            }
            progress += healAmount;
            if (progress > maxProgress)
                progress = maxProgress;
            updateInventory();
            showHealEffect();
            if (state != HealthStateEnum.ON_HOOK)
                survivorImpl.updateBars();
            if (progress == maxProgress) {
                healFinished();
            } else if (state == HealthStateEnum.ON_KILLER) {
                healers.remove(survivorImpl);
            }
        }

        // Attempt to unhook
        else if (state == HealthStateEnum.ON_HOOK && healers.contains(survivorImpl) && ((HealthImpl) survivorImpl.getHealth()).isFirstStage()) {
            attemptProgress++;
            if (attemptProgress == HealManager.MAX_UNHOOK_PROGRESS) {
                attemptProgress = 0;
                attempt();
                healers.remove(survivorImpl);
            } else
                survivorImpl.sendMessage("[" + attemptProgress + "/3]");
        }

        // Mending
        else if (state == HealthStateEnum.DEEP_WOUND && healers.size() > 0) {
            int maxProgress = getMaxProgress();
            double healProgress = 0;
            for (var s : healers) {
                double thisHealProgress;
                if (s.equals(survivorImpl))
                    thisHealProgress = 8d / 12d / 2d;
                else
                    thisHealProgress = 1d / 2d;

                if (healers.size() > 1)
                    thisHealProgress *= 0.75d;

                healProgress += thisHealProgress;
            }
            progress += healProgress;
            if (progress > maxProgress)
                progress = maxProgress;
            updateInventory();
            showMendEffect();
            survivorImpl.updateBars();
            if (progress == maxProgress)
                healFinished();
        }
    }

    protected abstract void showHealEffect();
    protected abstract void showMendEffect();

    private boolean moreHealPoints() {
        return survivorImpl.getTrial().isEndgame() || survivorImpl.getTrial().getExitGatesPowered();
    }

    protected void setHealProgress(double progress) {
        var maxProgress = getMaxProgress();
        this.progress = progress;
        if (this.progress > maxProgress)
            this.progress = maxProgress;
        updateInventory();
        if (progress == maxProgress)
            healFinished();
    }

    protected abstract void showFailRunnableEffect(Survivor survivor) throws ImplementationException;

    private void healFinished() {
        HealthStateEnum state = survivorImpl.getHealth().getState();
        switch (state) {
            case INJURED -> {
                survivorImpl.getHealth().setHealthy();
                if (survivorImpl.getTrial().isEndgame())
                    for (var s : healers) {
                        if (!s.equals(survivorImpl))
                            s.addPoints(PointCategoryEnum.ALTRUISM, 750, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_LATEHEAL), true);
                    }
            }
            case DEEP_WOUND -> {
                survivorImpl.getHealth().setInjured(false);
                for (SurvivorImpl s : healers) {
                    s.addPoints(s.equals(survivorImpl) ? PointCategoryEnum.SURVIVAL : PointCategoryEnum.ALTRUISM, 100, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_FULLY_MENDED), true);
                }
                kickHealers();
            }
            case DYING -> {
                survivorImpl.getHealth().setInjured(false);
                for (SurvivorImpl s : healers) {
                    if (!s.equals(survivorImpl))
                        s.addPoints(PointCategoryEnum.ALTRUISM, 750, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_LATEHEAL), true);
                }
            }
            case ON_KILLER -> {
                survivorImpl.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_WIGGLED));
                survivorImpl.stun(60, new ReasonBuilder().setDbmPlayer(survivorImpl).build());
                var optK = survivorImpl.getTrial().getKiller();
                if (optK.isPresent()) {
                    var k = (KillerImpl) optK.get();
                    try {
                        k.dropSurvivor();
                        k.removeCarryingSurvivor();
                    } catch (ImplementationException e) {
                        logger.log(Level.WARNING, "There was an error while trying to drop Survivor from the Killer.", e);
                        survivorImpl.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                    }
                }
                survivorImpl.addPoints(PointCategoryEnum.SURVIVAL, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GRASPESCAPE), true);
            }
            case ON_HOOK -> {
                var unhooker = healers.iterator().next();
                if (survivorImpl.getTrial().isEndgame())
                    unhooker.addPoints(PointCategoryEnum.ALTRUISM, 2000, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_LATERESCUE), true);
                else
                    unhooker.addPoints(PointCategoryEnum.ALTRUISM, moreHealPoints() ? 1500 : 1000, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_UNHOOK), true);
                survivorImpl.getHealth().setInjured(false);
                ((HealthImpl) survivorImpl.getHealth()).getHookManager().setUnhooker(unhooker);
                var hook = survivorImpl.getTrial().getArena().getHookList().stream()
                        .filter(h -> h.getSurvivor().isPresent())
                        .filter(h -> h.getSurvivor().get().equals(survivorImpl))
                        .findFirst().orElseThrow();
                ((HookImpl) hook).setSurvivor(null);
                survivorImpl.getTrial().runEvent(new HookRescueEventImpl(survivorImpl, unhooker));
                survivorImpl.getStatusEffectOfType(Endurance.class).ifPresent(e -> e.on(200));
                survivorImpl.getStatusEffectOfType(Haste.class).ifPresent(h -> {
                    h.getCore().addBoost(0.1, 200);
                    h.on(200);
                });

            }
            default -> {
                // Do nothing
            }
        }
        var newState = survivorImpl.getHealth().getState();
        if (newState == HealthStateEnum.HEALTHY) {
            kickHealers();
        }
        survivorImpl.getTrial().runEvent(new HealFinishedEventImpl(survivorImpl, healers.copy(), state, newState));
    }

    public void resetProgress() {
        progress = 0;
        resetInventory();
    }

    void damage() {
        kickHealers();
    }

    protected Set<Survivor> copyHealers() {
        return healers.copy();
    }

    protected void kickHealers() {
        healers.clear();
    }

    private void attempt() {
        double chance = r.nextDouble();
        GetAttemptChanceEventImpl event = new GetAttemptChanceEventImpl(survivorImpl);
        survivorImpl.getTrial().runEvent(event);
        double requiredChance = event.calculateResult();
        if (chance <= requiredChance) {
            survivorImpl.addPoints(PointCategoryEnum.SURVIVAL, 1500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HOOKESCAPE), true);
            survivorImpl.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_UNHOOKED));
            healFinished();
        } else {
            survivorImpl.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_ATTEMPTFAIL));
            ((HealthImpl) survivorImpl.getHealth()).getHookManager().attemptFailed();
        }
    }

    public boolean isBeingHealed() {
        return !healers.healerSet.isEmpty();
    }

    class Healers implements Iterable<SurvivorImpl> {
        private final Set<SurvivorImpl> healerSet = new HashSet<>();

        public void add(SurvivorImpl healer) {
            healer.setActivity("❤");
            healerSet.add(healer);
        }

        public void remove(SurvivorImpl healer) {
            healerSet.remove(healer);
            healer.setActivity(null);
        }

        public boolean contains(SurvivorImpl survivorImpl) {
            return healerSet.contains(survivorImpl);
        }

        public int size() {
            return healerSet.size();
        }

        public void clear() {
            List<SurvivorImpl> copy = new ArrayList<>(healerSet);
            copy.forEach(this::remove);
            copy.forEach(s -> s.getMenuManager().removeProcess(menuProcessImpl));
            attemptProgress = 0;
        }

        public Set<Survivor> copy() {
            return new HashSet<>(healerSet);
        }

        @Override
        public Iterator<SurvivorImpl> iterator() {
            return healerSet.iterator();
        }

        @Override
        public void forEach(Consumer<? super SurvivorImpl> action) {
            healerSet.forEach(action);
        }

        @Override
        public Spliterator<SurvivorImpl> spliterator() {
            return healerSet.spliterator();
        }
    }
}