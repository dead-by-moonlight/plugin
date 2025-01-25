package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.game.GeneratingArena;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.menu.Menu;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectRecord;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.global.ExitGatesPoweredEventImpl;
import dev.gyongyosi.dbm.main.event.global.GeneratorCompletedEventImpl;
import dev.gyongyosi.dbm.main.event.global.GeneratorKickedEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.KillerKickGeneratorEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetKickDamageEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetKickProgressEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetRepairProgressEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetSkillCheckChanceEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.ExitGateImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class GeneratorImpl implements Generator {
    // TODO: Check worldObject.getConfig().getConfigName() instead of CONFIG_NAME
    private static final String CONFIG_NAME = "worldobjects.generator";
    private static final MenuSizeEnum SIZE = MenuSizeEnum.ROW;
    private static final int MAX_REPAIRING_SURVIVORS = 4;
    private static final double REPAIR_SKILL_CHECK_CHANCE = 0.003;
    private static final int MAX_KICK_PROGRESS = 1;
    private static final double NORMAL_REGRESSION_AMOUNT = 0.028125;
    private static final Map<Trial, UUID> OBJECTIVE_UUIDS = new HashMap<>();

    private final Map<DbmPlayer, Toggleable> timerMap = new HashMap<>();
    private final Map<DbmPlayer, MenuProcess> menuProcessMap = new HashMap<>();
    private final Random random = new Random();

    @Inject
    protected WorldObject<Generator> worldObject;

    @Inject
    protected Trial trial;

    @Inject
    @SuppressWarnings("unused")
    private Logger logger;

    private Menu repairMenu;
    private Menu kickMenu;
    protected double progress = 0;
    protected double kickProgress = 0;
    private boolean isBlocked = false;
    private UUID killerAuraVisibility = null;
    private Toggleable regressionTimer = null;
    private double regressionAmount = 0;

    private SoundSource runningSound;
    private final Map<DbmPlayer, SoundSource> repairSoundMap = new HashMap<>();
    private SoundSource failedSkillCheckSound;

    protected GeneratorImpl() {
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void gameStarted(WorldInitEvent e) {
        repairMenu = worldObject.createMenu(SIZE.getSize(), LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_DISPLAY_NAME));
        kickMenu = worldObject.createMenu(SIZE.getSize(), LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_KICK));
        var objectiveId = OBJECTIVE_UUIDS.get(e.getTrial());
        var repairAmount = (int) e.getTrial().getArena().getWorldObjectsOfType(Generator.class).stream().findFirst().orElseThrow().getGlobalConfigMap().get("repairAmount");
        if (objectiveId == null) {
            objectiveId = e.getTrial().createObjective("...");
            OBJECTIVE_UUIDS.put(e.getTrial(), objectiveId);
        }
        e.getTrial().updateObjective(objectiveId, LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_SCOREBOARD_GENERATOR) + ": " + repairAmount);
        Killer k = trial.getKiller().orElse(null);
        if (k != null) {
            var aura = new AuraReasonBuilder().setDbmPlayer(k).setVisibility(true).build();
            var id = worldObject.getAura().setVisibility(aura);
            id.ifPresent(uuid -> killerAuraVisibility = uuid);
        }
        addSound();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    @SuppressWarnings("unused")
    public void canInteract(CanInteractWithWorldObjectEvent e) {
        if ((e.getDbmPlayer() instanceof Survivor s && !canSurvivorInteract(s))
                || (e.getDbmPlayer() instanceof Killer k && (!canKillerInteract(k)))) {
            e.setCancelled(true);
        }
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        Toggleable timer = timerMap.get(player);
        Menu menu;
        switch (player) {
            case Survivor s -> {
                // Start repairing
                if (timer == null) {
                    timer = player.getTrial().createToggleableTimer(0, 1);
                    timer.addRunnable(ToggleableEventTypeEnum.TICK, () -> fix(s));
                }
                menu = repairMenu;
                updateRepairMenu();
                var repairSound = repairSoundMap.get(player);
                if (repairSound == null) {
                    var players = new ArrayList<DbmPlayer>(player.getTrial().getSurvivors());
                    player.getTrial().getKiller().ifPresent(players::add);
                    repairSound = player.getTrial().createSoundSource(SoundEffectTypeEnum.GENERATOR_REPAIR, players, worldObject.getBlockCoordinate().toPosition(), 12, 0.25, 40);
                    repairSoundMap.put(player, repairSound);
                }
                repairSound.on();
                s.setActivity("\uD83D\uDD27");
            }
            case Killer k -> {
                // Start kicking
                if (timer == null) {
                    timer = trial.createToggleableTimer(2, 5);
                    timer.addRunnable(ToggleableEventTypeEnum.TICK, () -> kick(k));
                }
                menu = kickMenu;
                updateKickMenu();
            }
            default -> throw new IllegalArgumentException("Unsupported player type: " + player);
        }
        timerMap.put(player, timer);
        var menuProcess = worldObject.createMenuProcess(menu);
        menuProcessMap.put(player, menuProcess);
        player.getMenuManager().addProcess(menuProcess);
        timer.on();
    }

    @Override
    public void stopInteraction(DbmPlayer player) {
        var timer = timerMap.remove(player);
        if (timer != null)
            timer.off();
        else
            logger.warning("Player has no timer: " + player.getDisplayName());
        var menuProcess = menuProcessMap.remove(player);
        if (menuProcess != null)
            player.getMenuManager().removeProcess(menuProcess);
        else
            logger.warning("Player has no menu process: " + player.getDisplayName());
        if (player instanceof Survivor s && timer != null) {
            repairSoundMap.get(player).off();
            s.setActivity(null);
        } else if (player instanceof Killer && timer != null) {
            kickProgress = 0;
        }
    }

    @Override
    public void regressStart(double amount, double multiplier) {
        kickSurvivors();
        regressionAmount = NORMAL_REGRESSION_AMOUNT * multiplier;
        progress = Math.max(0, progress - amount);
        updateRepairMenu();
        if (regressionTimer == null) {
            regressionTimer = trial.createToggleableTimer(0, 1);
            regressionTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::regressTick);
        }
        regressionTimer.on();
        try {
            showRegression();
        } catch (ImplementationException e) {
            logger.log(Level.SEVERE, "An error occurred while showing regression.", e);
        }
    }

    @Override
    public void regress(double amount) {
        progress = Math.max(0, progress - amount);
    }

    private void regressTick() {
        regress(regressionAmount);
    }

    protected abstract void showRegression() throws ImplementationException;

    @Override
    public boolean isRegressing() {
        return regressionTimer != null && regressionTimer.isOn();
    }

    @Override
    public boolean isDone() {
        return progress >= getMaxProgress();
    }

    private void onDone() {
        var hatchOpen = trial.getArena().getWorldObjectsOfType(Hatch.class).stream()
                .map(WorldObject::getCore)
                .anyMatch(Hatch::isOpen);
        if (hatchOpen) {
            for (var p : worldObject.getInteractingPlayers()) {
                if (p instanceof Survivor s) {
                    s.addPoints(PointCategoryEnum.OBJECTIVES, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_TENACIOUS), true);
                }
            }
        }
        progress = getMaxProgress();
        trial.announce(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_COMPLETED_ANNOUNCEMENT));
        Optional<Killer> killer = trial.getKiller();
        killer.ifPresent(value -> value.alert(new AlertReasonBuilder().setGeneratorCompleted().build(), worldObject.getBlockCoordinate().toPosition()));
        long completedGenerators = trial.getArena().getWorldObjectsOfType(Generator.class).stream()
                .map(WorldObject::getCore)
                .filter(Generator::isDone)
                .count();
        if (completedGenerators >= (int) worldObject.getGlobalConfigMap().get("repairAmount")) {
            trial.getArena().getExitGateList().stream().map(e -> (ExitGateImpl) e).forEach(e -> e.setPowered(true));
            trial.announce(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_POWERED));
            ExitGatesPoweredEventImpl e = new ExitGatesPoweredEventImpl(trial);
            trial.runEvent(e);
        }
        trial.runEvent(new GeneratorCompletedEventImpl(trial, worldObject));
        kickSurvivors();
        if (killerAuraVisibility != null)
            worldObject.getAura().removeVisibility(killerAuraVisibility);
        var repairAmount = (int) trial.getArena().getWorldObjectsOfType(Generator.class).stream().findFirst().orElseThrow().getGlobalConfigMap().get("repairAmount");
        repairAmount -= (int) trial.getArena().getWorldObjectsOfType(Generator.class).stream().filter(g -> g.getCore().isDone()).count();
        trial.updateObjective(OBJECTIVE_UUIDS.get(trial), LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_SCOREBOARD_GENERATOR) + ": " + repairAmount);
        try {
            showCompleted();
        } catch (ImplementationException e) {
            logger.log(Level.SEVERE, "An error occurred while showing completed generator effects.", e);
        }
    }

    protected abstract void showCompleted() throws ImplementationException;

    @Override
    public int getMaxProgress() {
        return (int) worldObject.getObjectConfigMap().get("maxProgress");
    }

    @Override
    public double getProgress() {
        return progress;
    }

    @Override
    public void setProgress(double i) {
        progress = i;
        if (isDone()) {
            onDone();
        }
        updateRepairMenu();
        runningSound.setVolume(progress / getMaxProgress());
    }

    @Override
    public void kickSurvivors() {
        for (var p : new ArrayList<>(worldObject.getInteractingPlayers())) {
            if (p instanceof Survivor) {
                worldObject.stopInteraction(p);
            }
        }
    }

    @Override
    public boolean isBlocked() {
        return isBlocked;
    }

    @Override
    public void setBlocked(boolean isBlocked) {
        this.isBlocked = isBlocked;
        if (this.isBlocked) {
            runningSound.off();
            kickSurvivors();
            try {
                showBlocked();
            } catch (ImplementationException e) {
                logger.log(Level.SEVERE, "An error occurred while showing blocked generator effect.", e);
            }

        } else {
            runningSound.on();
            try {
                if (isDone())
                    showCompleted();
                else if (isRegressing())
                    showRegression();
                else
                    showProgress();
            } catch (ImplementationException e) {
                logger.log(Level.SEVERE, "An error occurred while showing generator effect.", e);
            }
        }
    }

    protected abstract void showBlocked() throws ImplementationException;

    @Override
    public boolean canSpawn(GeneratingArena generatingArena, WorldObjectRecord selectedRecord) {
        int horizontalDistance = (int) worldObject.getGlobalConfigMap().get("spawn.horizontalDistance");
        int verticalDistance = (int) worldObject.getGlobalConfigMap().get("spawn.verticalDistance");
        List<WorldObjectRecord> records = generatingArena.getWorldObjectConfigs().entrySet().stream()
                .filter(e -> e.getKey().getConfigName().equalsIgnoreCase(CONFIG_NAME))
                .map(Map.Entry::getValue)
                .findFirst().orElseThrow();

        return records.stream()
                .map(WorldObjectRecord::getCoordinate)
                .noneMatch(c -> (horizontalDistance > 0 && calculateHorizontalDistance(selectedRecord.getCoordinate(), c) < horizontalDistance) || (verticalDistance > 0 && calculateVerticalDistance(selectedRecord.getCoordinate(), c) < verticalDistance));
    }

    private void kick(Killer killer) {
        GetKickProgressEventImpl event = new GetKickProgressEventImpl(killer);
        trial.runEvent(event);
        kickProgress += event.calculateResult();
        updateKickMenu();
        if (MAX_KICK_PROGRESS - kickProgress < 0.00001) {
            KillerKickGeneratorEventImpl e = new KillerKickGeneratorEventImpl(killer, worldObject);
            trial.runEvent(e);
            if (!e.isCancelled()) {
                killer.addPoints(PointCategoryEnum.BRUTALITY, 100, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_DAMAGEGENERATOR), true);
                GetKickDamageEventImpl event2 = new GetKickDamageEventImpl(killer, worldObject);
                trial.runEvent(event2);
                regressStart(event2.calculateResult(), 1);
                GeneratorKickedEventImpl kickEvent = new GeneratorKickedEventImpl(trial, this);
                trial.runEvent(kickEvent);
            } else {
                kickProgress = 0;
                updateKickMenu();
            }
            worldObject.stopInteraction(killer);
        }
    }

    private void fix(Survivor survivor) {
        if (regressionTimer != null)
            regressionTimer.off();
        try {
            showProgress();
        } catch (ImplementationException e) {
            logger.log(Level.SEVERE, "An error occurred while showing progress generator effect.", e);
            survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        if (progress < getMaxProgress()) {
            GetRepairProgressEventImpl event = new GetRepairProgressEventImpl(survivor, worldObject);
            survivor.getTrial().runEvent(event);
            double amount = event.calculateResult();
            if (worldObject.getInteractingPlayers().size() > 1 && event.getPlayersDebuff())
                amount *= Math.max(0.55, 1 - worldObject.getInteractingPlayers().size() * 0.15);
            if (progress + amount > getMaxProgress())
                amount = getMaxProgress() - progress;
            progress += amount;
            double points = amount * (8000 / ((int) worldObject.getGlobalConfigMap().get("repairAmount") * 0.8) / getMaxProgress() / 20) * worldObject.getInteractingPlayers().size() * 17.5;
            survivor.addPoints(PointCategoryEnum.OBJECTIVES, points, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_REPAIRS), false);
            double r = random.nextDouble();
            var reason = new SkillCheckReasonBuilder().setRepairing(true).build();
            GetSkillCheckChanceEventImpl event2 = new GetSkillCheckChanceEventImpl(survivor, reason, REPAIR_SKILL_CHECK_CHANCE);
            survivor.getTrial().runEvent(event2);
            if (r < event2.calculateResult() && survivor.getSkillCheck().isEmpty()) {
                Optional<SkillCheck> scOpt = survivor.getTrial().createSkillCheck(survivor, new SkillCheckReasonBuilder().setRepairing(true).build());
                if (scOpt.isEmpty())
                    return;
                var sc = scOpt.get();
                addRunnablesToSkillCheck(survivor, sc);
                survivor.showSkillCheck(sc);
            }
        }
        if (isDone()) {
            onDone();
        }
        updateRepairMenu();
        runningSound.setVolume(progress / getMaxProgress());
    }

    protected abstract void showProgress() throws ImplementationException;

    private void addRunnablesToSkillCheck(Survivor survivor, SkillCheck sc) {
        sc.addGreatRunnable(() -> {
            survivor.addPoints(PointCategoryEnum.OBJECTIVES, 300, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GREATSKILL), true);
            progress += getMaxProgress() * 0.01;
        });
        sc.addGoodRunnable(() -> survivor.addPoints(PointCategoryEnum.OBJECTIVES, 50, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_GOODSKILL), true));
        sc.addFailRunnable(() -> {
            progress = Math.max(0, progress - getMaxProgress() * 0.1);
            if (survivor.getTrial().getKiller().isPresent())
                survivor.getTrial().getKiller().get().alert(new AlertReasonBuilder().setDbmPlayer(survivor).build(), survivor.getLocation());
            for (var player : worldObject.getInteractingPlayers()) {
                player.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_FAIL, survivor.getDisplayName()));
            }
            try {
                showFailedSkillCheck();
            } catch (ImplementationException e) {
                logger.log(Level.SEVERE, "An error occurred while showing failed skill check effect.", e);
            }
            setBlocked(true);
            var toggl = survivor.getTrial().createToggleable(60);
            toggl.addRunnable(ToggleableEventTypeEnum.OFF, () -> this.setBlocked(false));
            toggl.on();
            failedSkillCheckSound.on();
        });
    }

    protected abstract void showFailedSkillCheck() throws ImplementationException;

    private boolean canSurvivorInteract(Survivor s) {
        if (trial.getArena().getExitGateList().stream().map(eg -> (ExitGateImpl) eg).allMatch(ExitGateImpl::isPowered)) {
            s.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_POWERED));
            return false;
        }
        if (isDone()) {
            s.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_COMPLETED));
            return false;
        }
        if (isBlocked()) {
            s.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_BLOCKED));
            return false;
        }
        if (worldObject.getInteractingPlayers().size() >= GeneratorImpl.MAX_REPAIRING_SURVIVORS) {
            s.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_FULL));
            return false;
        }
        return true;
    }

    private boolean canKillerInteract(Killer k) {
        if (isDone()) {
            k.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_COMPLETED));
            return false;
        }
        if (isRegressing()) {
            k.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_REGRESS));
            return false;
        } else if (isBlocked()) {
            k.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_BLOCKED));
            return false;
        } else if (progress <= 0) {
            k.sendMessage(LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.GENERATOR_NO_PROGRESS));
            return false;
        }
        return true;
    }

    private void updateRepairMenu() {
        int progressToGoNextSlot = getMaxProgress() / SIZE.getSize();
        repairMenu.clear();
        int invIndex = 0;
        for (int i = 0; i < (int) Math.floor(progress); i++) {
            if (i % progressToGoNextSlot == 0 && i != 0) {
                repairMenu.setMenuItem(invIndex, new MenuItemImpl(MenuItemTypeEnum.LIME_STAINED_GLASS_PANE));
                if (invIndex < 8)
                    invIndex++;
            } else if (i % progressToGoNextSlot < progressToGoNextSlot * 0.35)
                repairMenu.setMenuItem(invIndex, new MenuItemImpl(MenuItemTypeEnum.RED_STAINED_GLASS_PANE));
            else if (i % progressToGoNextSlot < progressToGoNextSlot * 0.65)
                repairMenu.setMenuItem(invIndex, new MenuItemImpl(MenuItemTypeEnum.ORANGE_STAINED_GLASS_PANE));
            else
                repairMenu.setMenuItem(invIndex, new MenuItemImpl(MenuItemTypeEnum.YELLOW_STAINED_GLASS_PANE));
        }
    }

    private void updateKickMenu() {
        kickMenu.clear();
        int filledSlots = (int) Math.round(kickProgress / MAX_KICK_PROGRESS * (SIZE.getSize() - 1));
        for (int i = 0; i < filledSlots; i++) {
            kickMenu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.GREEN_STAINED_GLASS_PANE));
        }
    }

    private double calculateHorizontalDistance(BlockCoordinate l1, BlockCoordinate l2) {
        return Math.sqrt(Math.pow(l1.getX().doubleValue() - l2.getX().doubleValue(), 2) + Math.pow(l1.getZ().doubleValue() - l2.getZ().doubleValue(), 2));
    }

    private double calculateVerticalDistance(BlockCoordinate l1, BlockCoordinate l2) {
        return Math.abs(l1.getY().intValue() - l2.getY().intValue());
    }

    private void addSound() {
        var players = new ArrayList<DbmPlayer>(this.trial.getSurvivors());
        this.trial.getKiller().ifPresent(players::add);
        runningSound = this.trial.createSoundSource(SoundEffectTypeEnum.GENERATOR_RUNNING, players, worldObject.getBlockCoordinate().toPosition(), 16, 0.75, 20);
        runningSound.setVolume(progress / getMaxProgress());
        runningSound.on();
        failedSkillCheckSound = this.trial.createSoundSource(SoundEffectTypeEnum.GENERATOR_SKILL_CHECK_FAIL, players, worldObject.getBlockCoordinate().toPosition(), 32, 1, 0);
    }
}
