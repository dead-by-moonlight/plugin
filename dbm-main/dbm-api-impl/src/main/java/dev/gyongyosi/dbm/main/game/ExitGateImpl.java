package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.game.ExitGate;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.menu.Menu;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Interactable;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.InteractionType;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import dev.gyongyosi.dbm.api.util.menu.MenuItemType;
import dev.gyongyosi.dbm.api.util.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetGateOpenSpeedEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuProcessImpl;

import java.util.HashSet;
import java.util.Set;

public abstract class ExitGateImpl implements ExitGate, Interactable {
    private static final int MAX_EXIT_PROGRESS = 80;

    private Game game;
    protected final BlockCoordinate lever;
    private final BlockCoordinate bottomLeft;
    private final BlockCoordinate topRight;
    private final Menu menu = new MenuImpl(MenuSizeEnum.ROW.getSize(), LanguageManager.getString(LanguageTextEnum.EXIT_LEVER));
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
    public boolean getIsOpen() {
        return isOpen;
    }

    @Override
    public void setOpen(boolean isOpen) {
        if (!isPowered)
            return;
        if (!this.isOpen && isOpen) {
            openGate();
            ((GameImpl)game).startEndgameCollapse();
        }
        else if (this.isOpen && !isOpen)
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
            if (game == null) {
                game = s.getGame();
            }
            if (timer == null) {
                timer = s.getGame().createToggleableTimer(0, 5);
                timer.addRunnable(TimerEventTypeEnum.TICK, this::pull);
            }
            s.getMenuManager().addProcess(menuProcess);
            timer.on();
        } else if (isPowered && !isOpen && dbmPlayer instanceof Killer k && !k.getGame().isEndGame()) {
            if (game == null) {
                game = k.getGame();
            }
            setOpen(true);
        }
    }

    private void pull() {
        GetGateOpenSpeedEventImpl event = new GetGateOpenSpeedEventImpl(interactingSurvivor, this);
        game.runEvent(event);
        double result = event.calculateResult();
        progress += result;
        interactingSurvivor.addPoints(PointCategoryEnum.OBJECTIVES, result * 62.5, LanguageManager.getString(LanguageTextEnum.POINTS_UNLOCKING), false);
        if (progress > MAX_EXIT_PROGRESS) {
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
        }
    }

    private void updateMenu() {
        menu.clear();
        for (int i = 0; i < (progress / MAX_EXIT_PROGRESS) * menu.getSize(); i++) {
            menu.setMenuItem(i, new MenuItemImpl(MenuItemType.GREEN_STAINED_GLASS_PANE));
        }
    }

    protected abstract void openGate();

    protected abstract void closeGate();
}
