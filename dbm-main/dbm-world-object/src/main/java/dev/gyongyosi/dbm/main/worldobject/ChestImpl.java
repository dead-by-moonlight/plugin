package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.StartWorldObjectInteractionEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.SoundSource;
import dev.gyongyosi.dbm.api.interfaces.game.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.menu.Menu;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuClickArgs;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectGame;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectWorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.InteractionType;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import dev.gyongyosi.dbm.api.util.menu.MenuItemType;
import dev.gyongyosi.dbm.api.util.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.main.event.player.survivor.ChestOpenedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetChestSearchSpeedEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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

    @InjectGame
    private Game game;

    @InjectWorldObject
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
    public void onStart(GameStartedEvent e) {
        menu = worldObject.createMenu(MENU_SIZE, LanguageManager.getString(WorldObjectLanguageTextEnum.CHEST_DISPLAY_NAME));
        menu.setMenuClickHandler(this::onClick);
        menuProcess = worldObject.createMenuProcess(menu);
        timer = game.createToggleableTimer(0, 5);
        timer.addRunnable(TimerEventTypeEnum.TICK, this::search);
        fullSlots.remove(ITEM_INDEX);
        var players = new ArrayList<DbmPlayer>(e.getGame().getSurvivors());
        e.getGame().getKiller().ifPresent(players::add);
        openSound = e.getGame().createSoundSource(SoundEffectTypeEnum.CHEST_OPEN, players, worldObject.getBlockCoordinate().toPosition(), 14, 0.85, 0);
        closeSound = e.getGame().createSoundSource(SoundEffectTypeEnum.CHEST_CLOSE, players, worldObject.getBlockCoordinate().toPosition(), 20, 1, 0);
        searchSound = e.getGame().createSoundSource(SoundEffectTypeEnum.CHEST_SEARCH, players, worldObject.getBlockCoordinate().toPosition(), 16, 0.85, 15);
    }

    @EventHandler
    public void canInteract(StartWorldObjectInteractionEvent e) {
        if (e.getWorldObject().equals(worldObject) && !(e.getDbmPlayer() instanceof Survivor) && !worldObject.getInteractingPlayers().isEmpty())
            e.setCancelled(true);
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        player.getMenuManager().addProcess(menuProcess);
        if (!isOpen) {
            timer.on();
            openSound.on();
            searchSound.on();
        }
    }

    @Override
    public void stopInteraction(DbmPlayer player) {
        player.getMenuManager().removeProcess(menuProcess);
        timer.off();
        closeSound.on();
        searchSound.off();
    }

    private void search() {
        var survivor = (Survivor) worldObject.getInteractingPlayers().stream().findFirst().orElseThrow();
        if (searchProgress < ChestImpl.MAX_SEARCH_PROGRESS) {
            GetChestSearchSpeedEventImpl e = new GetChestSearchSpeedEventImpl(survivor, worldObject);
            game.runEvent(e);
            double result = e.calculateResult();
            searchProgress += result;
            updateInventory();
            survivor.addPoints(PointCategoryEnum.OBJECTIVES, result * (250.0 / ChestImpl.MAX_SEARCH_PROGRESS), LanguageManager.getString(LanguageTextEnum.POINTS_CHESTSEARCHED), false);
        } else {
            timer.off();
            menu.clear();
            game.createRandomItem(survivor).ifPresent(this::addItem);
            isOpen = true;
            ChestOpenedEventImpl event = new ChestOpenedEventImpl(survivor, worldObject);
            game.runEvent(event);
        }
    }

    private void updateInventory() {
        menu.clear();
        updateInventorySlots();
        for (int i = 0; i < MENU_SIZE; i++) {
            if (fullSlots.contains(i) || i == ITEM_INDEX) {
                menu.setMenuItem(i, new MenuItemImpl(MenuItemType.TRASH));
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
