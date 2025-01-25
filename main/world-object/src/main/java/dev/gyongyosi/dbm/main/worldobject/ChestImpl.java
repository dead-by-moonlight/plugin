package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.menu.*;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.player.survivor.ChestOpenedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetChestSearchProgressEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@SuppressWarnings("unused")
public class ChestImpl implements Chest {
    private static final int MAX_SEARCH_PROGRESS = 54;
    private static final int MENU_SIZE = MenuSizeEnum.CHEST.getSize();
    private static final int ITEM_INDEX = 13;

    private Menu menu = null;
    private final List<Integer> fullSlots = IntStream.range(0, MENU_SIZE).boxed().collect(Collectors.toList());

    private double searchProgress = 0;
    private boolean isOpen = false;
    private Item<ItemCore> item = null;
    private Toggleable timer = null;
    private MenuProcess menuProcess = null;
    private SoundSource openSound = null;
    private SoundSource closeSound = null;
    private SoundSource searchSound = null;

    @Inject
    private Trial trial;

    @Inject
    private WorldObject<Chest> worldObject;

    @Override
    public boolean isOpen() {
        return isOpen;
    }

    @Override
    public Item<ItemCore> addItem(Item<ItemCore> item) {
        var oldItem = this.item;
        this.item = item;
        if (item != null) {
            menu.setMenuItem(ITEM_INDEX, item.toMenuItem());
        } else {
            menu.setMenuItem(ITEM_INDEX, null);
        }
        return oldItem;
    }

    @Override
    public Item<ItemCore> getItem() {
        return item;
    }

    @EventHandler
    public void onStart(WorldInitEvent e) {
        menu = worldObject.createMenu(MENU_SIZE, LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.CHEST_DISPLAY_NAME));
        menu.setMenuClickHandler(this::onClick);
        menuProcess = worldObject.createMenuProcess(menu);
        timer = trial.createToggleableTimer(0, 5);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::search);
        fullSlots.remove(ITEM_INDEX);
        var players = new ArrayList<DbmPlayer>(e.getTrial().getSurvivors());
        e.getTrial().getKiller().ifPresent(players::add);
        openSound = e.getTrial().createSoundSource(SoundEffectTypeEnum.CHEST_OPEN, players, worldObject.getBlockCoordinate().toPosition(), 14, 0.85, 0);
        closeSound = e.getTrial().createSoundSource(SoundEffectTypeEnum.CHEST_CLOSE, players, worldObject.getBlockCoordinate().toPosition(), 20, 1, 0);
        searchSound = e.getTrial().createSoundSource(SoundEffectTypeEnum.CHEST_SEARCH, players, worldObject.getBlockCoordinate().toPosition(), 16, 0.85, 15);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void canInteract(CanInteractWithWorldObjectEvent e) {
        if (!(e.getDbmPlayer() instanceof Survivor) || !worldObject.getInteractingPlayers().isEmpty())
            e.setCancelled(true);
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        player.getMenuManager().addProcess(menuProcess);
        if (!isOpen) {
            timer.on();
            openSound.on();
            searchSound.on();
            if (player instanceof Survivor s) {
                s.setActivity("\uD83D\uDCE6");
            }
        }
    }

    @Override
    public void stopInteraction(DbmPlayer player) {
        player.getMenuManager().removeProcess(menuProcess);
        timer.off();
        closeSound.on();
        searchSound.off();
        if (player instanceof Survivor s) {
            s.setActivity(null);
        }
    }

    private void search() {
        var survivor = (Survivor) worldObject.getInteractingPlayers().stream().findFirst().orElseThrow();
        if (searchProgress < ChestImpl.MAX_SEARCH_PROGRESS) {
            GetChestSearchProgressEventImpl e = new GetChestSearchProgressEventImpl(survivor, worldObject);
            trial.runEvent(e);
            double result = e.calculateResult();
            searchProgress += result;
            updateInventory();
            survivor.addPoints(PointCategoryEnum.OBJECTIVES, result * (250.0 / ChestImpl.MAX_SEARCH_PROGRESS), LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_CHESTSEARCHED), false);
        } else {
            timer.off();
            menu.clear();
            trial.createRandomItem(survivor).ifPresent(this::addItem);
            isOpen = true;
            ChestOpenedEventImpl event = new ChestOpenedEventImpl(survivor, worldObject);
            trial.runEvent(event);
        }
    }

    private void updateInventory() {
        menu.clear();
        updateInventorySlots();
        for (int i = 0; i < MENU_SIZE; i++) {
            if (fullSlots.contains(i) || i == ITEM_INDEX) {
                menu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.TRASH));
            }
        }
    }

    private void updateInventorySlots() {
        int size = (int) Math.floor(searchProgress / ChestImpl.MAX_SEARCH_PROGRESS * 27);
        while (size > MENU_SIZE - fullSlots.size() && !fullSlots.isEmpty()) {
            fullSlots.remove(ThreadLocalRandom.current().nextInt(fullSlots.size()));
        }
    }

    private void onClick(MenuClickArgs args) {
        if (isOpen) {
            var player = worldObject.getInteractingPlayers().stream().findFirst().orElseThrow();
            if (player instanceof Survivor survivor) {
                if (args.getPosition() == ITEM_INDEX && item != null) {
                    var survivorItem = survivor.getItem();
                    if (survivorItem.isPresent())
                        survivor.setItem(addItem(survivorItem.get()));
                    else
                        survivor.setItem(removeItem());
                } else if (args.getPosition() == menu.getSize() + MenuSizeEnum.CHEST.getSize()) {
                    var survivorItem = survivor.getItem();
                    survivorItem.ifPresent(itemCoreItem -> survivor.setItem(addItem(itemCoreItem)));
                }
            }
        }
    }
}
