package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.ExitGate;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.menu.Menu;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Interactable;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetGateOpenProgressEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuProcessImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

import java.util.HashSet;
import java.util.Set;

public abstract class ExitGateImpl implements ExitGate, Interactable {
    private static final int MAX_EXIT_PROGRESS = 80;

    private Trial trial;
    protected final BlockCoordinate lever;
    private final BlockCoordinate bottomLeft;
    private final BlockCoordinate topRight;
    private final Menu menu = new MenuImpl(MenuSizeEnum.ROW.getSize(), LanguageManager.getInstance().getString(LanguageTextEnum.EXIT_LEVER));
    private final MenuProcess menuProcess = new MenuProcessImpl(menu, this::stopInteraction);

    private boolean isPowered = false;
    private boolean isOpen = false;

    private Survivor interactingSurvivor = null;
    private Toggleable timer = null;

    private double progress = 0;

    protected ExitGateImpl(BlockCoordinate lever, BlockCoordinate bottomLeft, BlockCoordinate topRight) {
        this.lever = lever;
        this.bottomLeft = bottomLeft;
        this.topRight = topRight;
    }

    @Override
    public int getMaxProgress() {
        return MAX_EXIT_PROGRESS;
    }

    @Override
    public double getProgress() {
        return progress;
    }

    @Override
    public boolean getIsOpen() {
        return isOpen;
    }

    @Override
    public void setOpen(boolean isOpen) {
        if (!isPowered)
            return;
        if (!this.isOpen && isOpen) {
            openGate();
            trial.startEndgame();
        } else if (this.isOpen && !isOpen)
            closeGate();
        this.isOpen = isOpen;
        if (interactingSurvivor != null) {
            stopInteraction(interactingSurvivor);
        }
    }

    public boolean isPowered() {
        return isPowered;
    }

    public void setPowered(boolean powered) {
        this.isPowered = powered;
    }

    @Override
    public BlockCoordinate getLever() {
        return lever;
    }

    @Override
    public BlockCoordinate getBottomLeft() {
        return bottomLeft;
    }

    @Override
    public BlockCoordinate getTopRight() {
        return topRight;
    }

    @Override
    public Set<DbmPlayer> getInteractingPlayers() {
        if (interactingSurvivor == null)
            return new HashSet<>();
        else
            return Set.of(interactingSurvivor);
    }

    @Override
    public void startInteraction(DbmPlayer dbmPlayer, InteractionType type) {
        if (isPowered && !isOpen && dbmPlayer instanceof Survivor s && interactingSurvivor == null) {
            interactingSurvivor = s;
            if (trial == null) {
                trial = s.getTrial();
            }
            if (timer == null) {
                timer = s.getTrial().createToggleableTimer(0, 5);
                timer.addRunnable(ToggleableEventTypeEnum.TICK, this::pull);
            }
            s.getMenuManager().addProcess(menuProcess);
            timer.on();
            s.setActivity("\uD83C\uDF9A");
        } else if (isPowered && !isOpen && dbmPlayer instanceof Killer k && !k.getTrial().isEndgame()) {
            if (trial == null) {
                trial = k.getTrial();
            }
            setOpen(true);
        }
    }

    private void pull() {
        GetGateOpenProgressEventImpl event = new GetGateOpenProgressEventImpl(interactingSurvivor, this);
        trial.runEvent(event);
        double result = event.calculateResult();
        // TODO: Modify the other point calculations like this
        final double oldProgress = progress;
        progress = Math.min(progress + result, MAX_EXIT_PROGRESS);
        final double points = (progress - oldProgress) * 15.625;
        interactingSurvivor.addPoints(PointCategoryEnum.OBJECTIVES, points, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_UNLOCKING), false);
        if (progress >= MAX_EXIT_PROGRESS) {
            setOpen(true);
        } else {
            updateMenu();
        }
    }

    @Override
    public void stopInteraction(DbmPlayer dbmPlayer) {
        if (dbmPlayer.equals(interactingSurvivor)) {
            interactingSurvivor.getMenuManager().removeProcess(menuProcess);
            interactingSurvivor = null;
            timer.off();
            if (dbmPlayer instanceof Survivor s) {
                s.setActivity(null);
            }
        }
    }

    private void updateMenu() {
        menu.clear();
        for (int i = 0; i < (progress / MAX_EXIT_PROGRESS) * menu.getSize(); i++) {
            menu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.GREEN_STAINED_GLASS_PANE));
        }
    }

    protected abstract void openGate();

    protected abstract void closeGate();
}
