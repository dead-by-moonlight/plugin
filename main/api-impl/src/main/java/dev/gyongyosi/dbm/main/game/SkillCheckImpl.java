package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.game.menu.MenuClickArgs;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuProcessImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.util.Cache;

import java.util.*;

public abstract class SkillCheckImpl implements SkillCheck {
    private final UUID uuid;
    private final long delay;
    private int goodSize;
    private final Toggleable skillCheckTimer;
    private boolean started = false;
    private boolean finished = false;
    private final int greatPos;
    protected int cursorPos = -1;
    private final List<Runnable> greatRunnableList = new ArrayList<>();
    private final List<Runnable> goodRunnableList = new ArrayList<>();
    private final List<Runnable> failRunnableList = new ArrayList<>();
    protected final List<Integer> indexes = new ArrayList<>();
    protected final MenuImpl menuImpl;
    protected final MenuProcessImpl menuProcessImpl;
    protected final Map<Integer, MenuItemTypeEnum> menuItemTypeMap = new HashMap<>();
    private int elapsedTicks = 0;
    private final SoundSource notificationSound;

    protected SkillCheckImpl(UUID uuid, int goodSize, SkillCheckSpeedEnum speed, Toggleable skillCheckTimer) {
        this.uuid = uuid;
        this.goodSize = goodSize;
        this.delay = speed.getDelay();
        this.skillCheckTimer = skillCheckTimer;
        this.skillCheckTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::timerTick);

        menuImpl = new MenuImpl(MenuSizeEnum.CHEST.getSize(), LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_SKILLCHECK));
        menuImpl.setMenuClickHandler(this::clickHandler);
        menuProcessImpl = new MenuProcessImpl(menuImpl, s -> end(false));

        initIndexes();
        greatPos = new Random().nextInt(indexes.size() - (3 + goodSize)) + 3;

        failRunnableList.add(() -> Cache.getPlayer(uuid).ifPresent(
                p -> p.getTrial().getKiller().ifPresent(
                        k -> k.alert(new AlertReasonBuilder().setSkillCheckFail().setDbmPlayer(p).build(), p.getLocation())
                )
        ));
        var player = Cache.getPlayer(uuid).orElseThrow();
        this.notificationSound = player.getTrial().createSoundSource(SoundEffectTypeEnum.SKILL_CHECK_NOTIFICATION, List.of(player), player.getLocation(), 0, 1, 0);
        init();
    }

    private void initIndexes() {
        for (int i = 4; i <= 8; i++) {
            indexes.add(i);
        }
        indexes.add(17);
        for (int i = 26; i >= 18; i--) {
            indexes.add(i);
        }
        indexes.add(9);
        for (int i = 0; i < 4; i++) {
            indexes.add(i);
        }
    }

    private void init() {
        for (int i = 0; i < indexes.size(); i++) {
            menuItemTypeMap.put(i, MenuItemTypeEnum.WHITE_WOOL);
        }
        menuItemTypeMap.put(getGreatPos(), MenuItemTypeEnum.LIME_WOOL);
        for (int i = getGreatPos() + 1; i <= getGreatPos() + getGoodSize(); i++) {
            menuItemTypeMap.put(i, MenuItemTypeEnum.GREEN_WOOL);
        }

        menuImpl.setMenuItem(13, createItem(MenuItemTypeEnum.GRAY_WOOL));
    }

    protected MenuItemImpl createItem(MenuItemTypeEnum type) {
        var menuItem = new MenuItemImpl(type);
        String name = switch (type) {
            case GREEN_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_GOOD);
            case LIME_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_GREAT);
            case RED_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_CLICK);
            case BLACK_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_CURSOR);
            case WHITE_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_FAIL);
            case GRAY_WOOL -> LanguageManager.getInstance().getString(LanguageTextEnum.SKILLCHECK_WARNING);
            default -> "";
        };
        menuItem.setTitle(name);
        return menuItem;
    }

    private void clickHandler(MenuClickArgs args) {
        if (args.getPosition() == 13)
            end(true);
    }

    @Override
    public boolean getStarted() {
        return started;
    }

    @Override
    public boolean getFinished() {
        return finished;
    }

    @Override
    public void addGreatRunnable(Runnable runnable) {
        greatRunnableList.add(runnable);
    }

    @Override
    public void addGoodRunnable(Runnable runnable) {
        goodRunnableList.add(runnable);
    }

    @Override
    public void addFailRunnable(Runnable runnable) {
        failRunnableList.add(runnable);
    }

    @Override
    public int getGoodSize() {
        return goodSize;
    }

    @Override
    public void setGoodSize(int goodSize) {
        this.goodSize = goodSize;
    }

    @Override
    public void stop() {
        closeInventory();
    }

    protected void start() {
        started = true;
        skillCheckTimer.on();
        var opt = Cache.getPlayer(uuid);
        opt.ifPresent(dbmPlayer -> dbmPlayer.getMenuManager().addProcess(menuProcessImpl));
        notificationSound.on();
    }

    private void createInventory() {
        for (int i = 0; i < indexes.size(); i++) {
            menuImpl.setMenuItem(indexes.get(i), createItem(menuItemTypeMap.get(i)));
        }
        menuImpl.setMenuItem(13, createItem(MenuItemTypeEnum.RED_WOOL));
        notificationSound.on();
    }

    private void timerTick() {
        if (elapsedTicks == 5) {
            createInventory();
        } else if (elapsedTicks > 5) {
            if (cursorPos != -1) {
                menuImpl.setMenuItem(indexes.get(cursorPos), createItem(menuItemTypeMap.get(cursorPos)));
            }
            cursorPos++;
            if (cursorPos == indexes.size() || cursorPos == getGoodEnd() + 1) {
                end(false);
            } else
                menuImpl.setMenuItem(indexes.get(cursorPos), createItem(MenuItemTypeEnum.BLACK_WOOL));
        }
        elapsedTicks++;
    }

    public void end(boolean clicked) {
        if (started) {
            finished = true;
            skillCheckTimer.off();
            closeInventory();
            if (!clicked) {
                Cache.getPlayer(uuid)
                        .filter(SurvivorImpl.class::isInstance)
                        .map(p -> (SurvivorImpl) p)
                        .ifPresent(SurvivorImpl::missedSkillCheck);
                executeRunnables(failRunnableList);
                return;
            }
            if (cursorPos == greatPos) {
                Cache.getPlayer(uuid)
                        .filter(SurvivorImpl.class::isInstance)
                        .map(p -> (SurvivorImpl) p)
                        .ifPresent(SurvivorImpl::successfulSkillCheck);
                executeRunnables(greatRunnableList);
            } else if (cursorPos <= greatPos + goodSize + 1 && cursorPos > greatPos) {
                Cache.getPlayer(uuid)
                        .filter(SurvivorImpl.class::isInstance)
                        .map(p -> (SurvivorImpl) p)
                        .ifPresent(SurvivorImpl::successfulSkillCheck);
                executeRunnables(goodRunnableList);
            } else {
                Cache.getPlayer(uuid)
                        .filter(SurvivorImpl.class::isInstance)
                        .map(p -> (SurvivorImpl) p)
                        .ifPresent(SurvivorImpl::missedSkillCheck);
                executeRunnables(failRunnableList);
            }
            var opt = Cache.getPlayer(getUuid());
            if (opt.isPresent() && opt.get() instanceof SurvivorImpl s) {
                s.resetSkillCheck();
            } else throw new IllegalStateException("Somehow DbmPlayer is not SurvivorImpl");
        }
    }

    private void closeInventory() {
        var opt = Cache.getPlayer(getUuid());
        if (opt.isPresent()) {
            DbmPlayer dbmPlayer = opt.get();
            dbmPlayer.getMenuManager().removeProcess(menuProcessImpl);
            if (dbmPlayer instanceof SurvivorImpl s) {
                s.resetSkillCheck();
            } else throw new IllegalStateException("Somehow DbmPlayer is not SurvivorImpl");
        } else throw new IllegalStateException("Player was not found in the cache");
    }

    protected abstract void executeRunnables(List<Runnable> runnables);

    protected int getGreatPos() {
        return greatPos;
    }

    protected int getGoodEnd() {
        return getGreatPos() + getGoodSize() + 1;
    }

    protected UUID getUuid() {
        return uuid;
    }

    protected long getDelay() {
        return delay;
    }
}
