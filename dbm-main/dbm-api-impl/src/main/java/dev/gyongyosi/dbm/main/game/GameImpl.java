package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.item.NotItemDepleting;
import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.SoundSource;
import dev.gyongyosi.dbm.api.interfaces.game.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.*;
import dev.gyongyosi.dbm.api.util.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.util.reason.ReasonBuilder;
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.event.player.survivor.PalletDropEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetItemRarityEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDistanceEventImpl;
import dev.gyongyosi.dbm.main.event.world.EndgameCollapseEventImpl;
import dev.gyongyosi.dbm.main.event.world.GameStartedEventImpl;
import dev.gyongyosi.dbm.main.event.world.WorldInitEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.gamecomponent.GameComponentImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.main.util.ComponentInjector;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public abstract class GameImpl implements Game {
    private final Logger logger;
    private final Map<String, Object> arenaConfiguration;
    protected PlayArena arena;
    private boolean inProgress = false;
    private KillerImpl killerImpl;
    private final BlockCoordinate lobbyCoordinate;
    private final int maxPlayerAmount;
    private final Set<GameComponentImpl<?>> gameComponents = new HashSet<>();
    private final Set<SurvivorImpl> survivorImplSet = new HashSet<>();
    private final Set<Event> runningEvents = new HashSet<>();
    private final List<EventListener> eventListeners = new ArrayList<>();
    private final List<EventListener> itemEventListeners = new ArrayList<>();
    private final List<HealthStateEnum> interactableStates = List.of(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED);
    // TODO Killer BP compensation
    private int survivorsQuit = 0;
    protected boolean endGame = false;
    private final Map<String, Integer> objectivesMap = new HashMap<>();
    protected final List<Toggleable> toggleableList = new ArrayList<>();
    protected final List<SoundSourceImpl> soundSourceList = new ArrayList<>();
    private VaultManager vaultManager;
    private Toggleable inventoryTimer;
    private final LobbyManager lobbyManager = new LobbyManager();
    private final InjectHelper injectHelper = new InjectHelper();

    protected GameImpl(Logger logger, Map<String, Object> arenaConfiguration) {
        this.logger = logger;
        this.arenaConfiguration = arenaConfiguration;
        this.lobbyCoordinate = (BlockCoordinate) arenaConfiguration.get("spawnpoints.lobby");
        this.maxPlayerAmount = (int) arenaConfiguration.get("players.maximumSurvivors") + 1;
    }

    protected void setVaultManager(VaultManager vaultManager) {
        this.vaultManager = vaultManager;
    }

    protected final BlockCoordinate getLobbyCoordinate() {
        return lobbyCoordinate;
    }

    @Override
    public final int getMaxPlayerAmount() {
        return maxPlayerAmount;
    }

    @Override
    public final void runEvent(Event event) {
        if (!inProgress)
            return;
        if (runningEvents.contains(event)) {
            throw new IllegalStateException("You cannot run an event that is already running.");
        }
        runningEvents.add(event);
        for (EventListener listener : eventListeners) {
            listener.execute(event);
        }
        runEventForSurvivorsItems(event);
        runningEvents.remove(event);
    }

    private void runEventForSurvivorsItems(Event event) {
        for (SurvivorImpl s : survivorImplSet.stream().filter(s -> interactableStates.contains(s.getHealth().getState())).toList()) {
            var optItem = s.getItem();
            if (optItem.isPresent()) {
                ItemImpl<ItemCore> itemImpl = (ItemImpl<ItemCore>) optItem.get();
                runEventForItem(event, s, itemImpl);
            }
        }
    }

    private void runEventForItem(Event event, SurvivorImpl s, ItemImpl<ItemCore> itemImpl) {
        if (s.isItemInHands() && itemImpl.isUsable()) {
            for (EventListener listener : itemEventListeners) {
                if (listener.getEvent().isAssignableFrom(event.getClass())) {
                    var itemCore = (ItemCore) listener.getObject();
                    if (itemCore.getClass().equals(itemImpl.getCore().getClass())) {
                        listener.execute(itemImpl.getCore(), event);
                        if (!(event instanceof NotItemDepleting)) {
                            itemImpl.decreaseDurability(event);
                        }
                    }
                }
            }
        }
    }

    @Override
    public final boolean getInProgress() {
        return inProgress;
    }

    @Override
    public boolean getExitGatesPowered() {
        return arena.getExitGateList().stream().map(e -> (ExitGateImpl)e).allMatch(ExitGateImpl::isPowered);
    }

    @Override
    public final Set<Survivor> getSurvivors() {
        return new HashSet<>(survivorImplSet);
    }

    @Override
    public final Optional<Killer> getKiller() {
        return Optional.ofNullable(killerImpl);
    }

    @Override
    public boolean updateObjective(String objectiveName, int value) {
        boolean added = !objectivesMap.containsKey(objectiveName);
        objectivesMap.put(objectiveName, value);
        updateObjectivesDisplay();
        return added;
    }

    @Override
    public final boolean isVaultBlocked(BlockCoordinate blockCoordinate) {
        return vaultManager.isVaultBlocked(blockCoordinate);
    }

    @Override
    public final void blockVault(BlockCoordinate blockCoordinate, int duration) {
        vaultManager.blockVault(blockCoordinate, duration);
    }

    @Override
    public final void unblockVault(BlockCoordinate blockCoordinate) {
        vaultManager.unblockVault(blockCoordinate);
    }

    @Override
    public boolean isEndgame() {
        return endGame;
    }

    @Override
    public void startEndgame() {
        if (!endGame) {
            endGame = true;
            try {
                showEndgameCollapse();
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to show Endgame Collapse.", e);
            }
            EndgameCollapseEventImpl e = new EndgameCollapseEventImpl(this);
            runEvent(e);
        }
    }

    @Override
    public Toggleable createToggleable(long delay) {
        var t = new ToggleableImpl(logger, delay);
        toggleableList.add(t);
        return t;
    }

    @Override
    public Toggleable createToggleableTimer(long delay, long tick) {
        var t = new ToggleableImpl(logger, delay, tick);
        toggleableList.add(t);
        return t;
    }

    @Override
    public void removeToggleable(Toggleable toggleable) {
        toggleableList.remove(toggleable);
    }

    @Override
    public <T extends ItemCore> Item<T> createItemOfType(Class<T> itemClass, RarityEnum rarity) {
        var config = DeadByMoonlightAPI.getItemConfigs().stream()
                .filter(x -> x.getClassPath().equals(itemClass.getName()))
                .findFirst();
        if (config.isEmpty())
            throw new IllegalArgumentException("ItemClass '" + itemClass.getName() + "' was not found in ItemConfigs.");

        var itemConfig = config.get().getConfigForRarity(rarity);
        generateValues(itemConfig);
        itemConfig.remove("maximum");
        itemConfig.remove("minimum");

        var itemCore = DeadByMoonlightAPI.instantiateObject(itemClass);
        var item = new ItemImpl<>(DeadByMoonlightAPI.getOwner(itemClass).orElseThrow(), itemCore, rarity, itemConfig, this);
        injectHelper.injectItem(item);

        return item;
    }

    private void generateValues(Map<String, Object> config) {
        var maximums = (Map<String, Object>) config.get("maximum");
        var minimums = (Map<String, Object>) config.get("minimum");
        if (maximums != null) {
            for (var e : maximums.entrySet()) {
                var maxValue = (Number) e.getValue();
                var minValue = (Number) minimums.get(e.getKey());

                var val = ThreadLocalRandom.current().nextDouble(minValue.doubleValue(), maxValue.doubleValue());
                config.put(e.getKey(), val);
            }
        }
    }

    @Override
    public SoundSource createSoundSource(SoundEffectTypeEnum type, List<DbmPlayer> audibleFor, Position position, double range, double maxVolume, long interval) {
        var sound = new SoundSourceImpl(type, audibleFor, position, range, maxVolume, interval);
        soundSourceList.add(sound);
        return sound;
    }

    @Override
    public <T extends ItemCore> Optional<Item<T>> createRandomItemOfType(Class<T> itemClass, Survivor survivor) {
        var rarity = getRarityForSurvivor(survivor);
        return rarity.map(rarityEnum -> createItemOfType(itemClass, rarityEnum));
    }

    @Override
    public Optional<Item<ItemCore>> createRandomItem(Survivor survivor) {
        var itemCores = DeadByMoonlightAPI.getItems();
        var selectedItemClass = itemCores.get(ThreadLocalRandom.current().nextInt(itemCores.size()));
        return handleClass(selectedItemClass, survivor);
    }

    private Optional<Item<ItemCore>> handleClass(Class<? extends ItemCore> clazz, Survivor survivor) {
        try {
            return createRandomItemOfType(clazz.asSubclass(ItemCore.class), survivor);
        } catch (ClassCastException e) {
            throw new IllegalArgumentException(e);
        }
    }

    @Override
    public Optional<RarityEnum> getRarityForSurvivor(Survivor survivor) {
        if (!getSurvivors().contains(survivor))
            throw new IllegalArgumentException("Survivor '" + survivor + "' is not in this Game instance.");
        var values = RarityEnum.values();
        var num = ThreadLocalRandom.current().nextDouble();
        for (int i = values.length - 1; i >= 0; i--) {
            GetItemRarityEventImpl e = new GetItemRarityEventImpl(survivor, num, values[i]);
            runEvent(e);
            if (e.calculateResult() <= e.getThreshold() && !e.isCancelled()) {
                return Optional.of(values[i]);
            }
        }
        return Optional.empty();
    }

    protected void toggleableTick() {
        List<Pair<Integer, Runnable>> list = new ArrayList<>();
        var tickingToggleables = toggleableList.stream()
                .filter(Toggleable::isOn)
                .map(t -> (ToggleableImpl) t)
                .filter(ToggleableImpl::tick)
                .toList();

        tickingToggleables.stream()
                .map(t -> t.getRunnableList(TimerEventTypeEnum.TICK))
                .forEach(list::addAll);


        list.stream().sorted(Comparator.comparing(Pair::first)).map(Pair::second).forEachOrdered(r -> {
            try {
                if (getInProgress())
                    r.run();
            } catch (Exception e) {
                logger.log(Level.SEVERE, "An error occurred while trying to run a timer event.", e);
            }
        });
    }

    protected void soundSourceTick() {
        var activeSounds = soundSourceList.stream()
                .filter(SoundSource::isOn)
                .toList();

        for (var soundSource : activeSounds) {
            if (soundSource.tick() && getInProgress()) {
                playSound(soundSource);
            }
        }
    }

    protected abstract void playSound(SoundSource soundSource);

    protected Map<String, Integer> getObjectivesMap() {
        return new HashMap<>(objectivesMap);
    }

    //TODO: Add this to API instead of calculating the same handlers every time a Trial starts
    private void setupListeners() {
        eventListeners.clear();
        List<EventListener> gameObjListeners = new ArrayList<>();
        for (GameComponentImpl<?> gameComponent : gameComponents) {
            gameObjListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(gameComponent.getCore().getClass()).orElseThrow().getLogger(), gameComponent.getCore()));
        }
        Collections.sort(gameObjListeners);
        eventListeners.addAll(gameObjListeners);

        List<EventListener> worldObjectListeners = new ArrayList<>();
        for (WorldObject<?> w : arena.getWorldObjectList()) {
            worldObjectListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(w.getCore().getClass()).orElseThrow().getLogger(), w.getCore()));
        }
        Collections.sort(worldObjectListeners);
        eventListeners.addAll(worldObjectListeners);

        List<EventListener> playerListeners = new ArrayList<>();
        for (SurvivorImpl s : survivorImplSet) {
            addPlayerListeners(s, playerListeners);
        }
        if (killerImpl != null) {
            addPlayerListeners(killerImpl, playerListeners);
        }
        Collections.sort(playerListeners);
        eventListeners.addAll(playerListeners);

        itemEventListeners.clear();
        for (var itemCoreClass : DeadByMoonlightAPI.getItems()) {
            var owner = DeadByMoonlightAPI.getOwner(itemCoreClass).orElseThrow();
            var itemCore = DeadByMoonlightAPI.instantiateObject(itemCoreClass);
            itemEventListeners.addAll(getEventListeners(owner.getLogger(), itemCore));
        }
    }

    private void addPlayerListeners(DbmPlayerImpl dbmPlayerImpl, List<EventListener> playerListeners) {
        for (StatusEffect se : dbmPlayerImpl.getStatusEffects()) {
            playerListeners.addAll(getEventListeners(logger, se));
        }
        for (Perk<?> p : dbmPlayerImpl.getPerks()) {
            playerListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(p.getCore().getClass()).orElseThrow().getLogger(), p.getCore()));
        }
    }

    protected final boolean joinGame(SurvivorImpl survivorImpl) {
        Cache.addPlayerCache(survivorImpl.getId(), survivorImpl);
        try {
            setLobbyInventory(survivorImpl);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to set the lobby inventory of a Survivor.", e);
            survivorImpl.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        return survivorImplSet.add(survivorImpl);
    }

    protected final boolean leaveGame(SurvivorImpl survivorImpl) {
        boolean r = survivorImplSet.remove(survivorImpl);
        if (getInProgress() && !EnumSet.of(HealthStateEnum.DEAD, HealthStateEnum.ESCAPED).contains(survivorImpl.getHealth().getState())) {
            survivorsQuit++;
            for (SurvivorImpl other : survivorImplSet) {
                other.addPoints(PointCategoryEnum.SURVIVAL, 600, LanguageManager.getString(LanguageTextEnum.POINTS_ABANDONED), true);
            }
            tryEnd(false);
        }
        ((AuraImpl) survivorImpl.getAura()).clear();
        Cache.removePlayerCache(survivorImpl.getId());
        return r;
    }

    protected final boolean joinGame(KillerImpl killerImpl) {
        if (getKiller().isPresent())
            return false;
        this.killerImpl = killerImpl;
        Cache.addPlayerCache(killerImpl.getId(), killerImpl);
        try {
            setLobbyInventory(killerImpl);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to set the lobby inventory of the Killer.", e);
            killerImpl.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        return true;
    }

    protected final boolean leaveGame(KillerImpl killerImpl) {
        if (!killerImpl.equals(this.killerImpl))
            return false;
        this.killerImpl = null;
        if (getInProgress()) {
            for (var survivorImpl : new HashSet<>(survivorImplSet)) {
                if (!EnumSet.of(HealthStateEnum.DEAD, HealthStateEnum.ESCAPED).contains(survivorImpl.getHealth().getState()))
                    survivorImpl.escape(EscapeMethodEnum.KILLER_LEFT);
            }
        }
        Cache.removePlayerCache(killerImpl.getId());
        ((AuraImpl) killerImpl.getAura()).clear();
        tryEnd(false);
        return true;
    }

    public void dropPallet(BlockCoordinate pallet, SurvivorImpl survivorImpl) {
        if (killerImpl == null)
            return;
        GetStunDistanceEventImpl event = new GetStunDistanceEventImpl(survivorImpl);
        runEvent(event);
        if (pallet.distance(killerImpl.getLocation()).doubleValue() <= event.calculateResult()) {
            survivorImpl.stun(60, new ReasonBuilder().withBlock(pallet).build());
        } else if (killerImpl.isInTerrorRadius(pallet)) {
            survivorImpl.addPoints(PointCategoryEnum.BOLDNESS, 200, LanguageManager.getString(LanguageTextEnum.POINTS_PALLETDROP), true);
        }
        killerImpl.alert(new AlertReasonBuilder().withBlock(pallet).withPalletDrop().withDbmPlayer(survivorImpl).build(), pallet.toPosition());
        runEvent(new PalletDropEventImpl(survivorImpl));
    }

    private List<EventListener> getEventListeners(Logger logger, Object o) {
        List<EventListener> listeners = new ArrayList<>();
        for (Method method : o.getClass().getMethods()) {
            if (method.getParameterCount() == 1) {
                Class<?> param = method.getParameterTypes()[0];
                if (Event.class.isAssignableFrom(param)) {
                    Class<? extends Event> event = param.asSubclass(Event.class);
                    if (!method.isAnnotationPresent(EventHandler.class))
                        logger.warning("It seems " + o.getClass().getName() + " is trying to handle " + event.getName() + ", " +
                                "but it didn't have the @EventHander annotation on it, so it was skipped.");
                    else
                        listeners.add(new EventListener(logger, event, o, method));
                }
            }
        }
        return listeners;
    }

    public String getArenaName() {
        return (String) arenaConfiguration.get("name");
    }

    @Override
    public final Arena getArena() {
        return arena;
    }

    public void readyChanged() {
        lobbyManager.controlLobbyCountdown();
    }

    public void start(GameStartTypeEnum startType) {
        try {
            if (startType == GameStartTypeEnum.ADMIN || startType == GameStartTypeEnum.NORMAL) {
                this.inventoryTimer = createToggleableTimer(0, 1);
                this.inventoryTimer.addRunnable(TimerEventTypeEnum.TICK, this::updateMenus, Integer.MAX_VALUE);
                this.inventoryTimer.addRunnable(TimerEventTypeEnum.TICK, this::updatePerkItems, Integer.MAX_VALUE - 1);
                setArena(createArena());
                arena.placeBlocks();
                finishStartArena();
                runEvent(new GameStartedEventImpl(this, startType));
            } else
                throw new IllegalStateException("StartType unknown: " + startType);
        } catch (InvalidArenaException e) {
            throw new RuntimeException(e);
        }
    }

    protected abstract PlayArena createArena() throws InvalidArenaException;

    protected abstract void finishStartArena();

    protected final void setArena(PlayArena playArena) {
        if (inProgress)
            throw new IllegalStateException("The Game has already started.");
        inProgress = true;
        arena = playArena;
        lobbyManager.controlLobbyCountdown();
        if (!arena.isFairWorldObjectGeneration()) {
            announce(LanguageManager.getString(LanguageTextEnum.ARENAERROR_FAIRWORLDOBJECT));
        }

        instantiateGameComponents();
        injectHelper.injectObjects();
        setupListeners();
        runEvent(new WorldInitEventImpl(this));
        inventoryTimer.on();
        var survSpawns = new ArrayList<>(arena.getSurvivorSpawnpointList());
        for (SurvivorImpl s : survivorImplSet) {
            s.teleport(survSpawns.remove(0).toPosition());
            try {
                setGameBaseInventory(s);
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to set the game inventory of a Survivor.", e);
                s.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }
        }
        if (killerImpl != null) {
            killerImpl.teleport(arena.getKillerSpawnpoint().toPosition());
            try {
                setGameBaseInventory(killerImpl);
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to set the game inventory of the Killer.", e);
                killerImpl.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }
        }
    }

    void instantiateGameComponents() {
        for (var config: DeadByMoonlightAPI.getGameComponentConfigs()) {
            try {
                var core = (GameComponentCore) DeadByMoonlightAPI.instantiateObject(Class.forName(config.getClassPath()));
                gameComponents.add(new GameComponentImpl<>(DeadByMoonlightAPI.getOwner(core.getClass()).orElseThrow(), config, core));
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    public final void tryEnd(boolean forceful) {
        if (killerImpl == null || !areThereLivingSurvivors() || forceful)
            end();
    }

    public void survivorDied(Survivor survivor) {
        try {
            addSpectator(survivor);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to add a Survivor to the spectators.", e);
            survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        tryEnd(false);
    }

    protected abstract void addSpectator(Survivor survivor) throws ImplementationException;

    private void end() {
        if (inProgress) {
            // TODO
            cleanUp();
            inProgress = false;
            toggleableList.stream().filter(Toggleable::isOn).forEach(Toggleable::off);
            toggleableList.clear();
            soundSourceList.stream().filter(SoundSource::isOn).forEach(SoundSource::off);
            soundSourceList.clear();
            if (arena != null) {
                arena.getExitGateList().forEach(g -> g.setOpen(false));
                arena.getWorldObjectList().stream().map(WorldObject::getAura).map(a -> (AuraImpl) a).forEach(AuraImpl::clear);
                arena.removeBlocks();
            }
            arena = null;
            getSurvivorImpls().forEach(s -> s.getMenuManager().removeAllProcesses());
            getSurvivorImpls().stream()
                    .map(SurvivorImpl::getAura)
                    .map(a -> (AuraImpl) a)
                    .forEach(AuraImpl::clear);
            getSurvivorImpls().forEach(s -> s.teleport(getLobbyCoordinate().toPosition()));
            getSurvivorImpls().forEach(s -> {
                try {
                    setLobbyInventory(s);
                } catch (ImplementationException e) {
                    logger.log(Level.WARNING, "There was an error while trying to set the lobby inventory of a Survivor.", e);
                    s.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                }
            });
            getKillerImpl().ifPresent(k -> k.getMenuManager().removeAllProcesses());
            getKillerImpl().ifPresent(k -> ((AuraImpl) k.getAura()).clear());
            getKillerImpl().ifPresent(k -> k.teleport(getLobbyCoordinate().toPosition()));
            getKillerImpl().ifPresent(k -> {
                try {
                    setLobbyInventory(k);
                } catch (ImplementationException e) {
                    logger.log(Level.WARNING, "There was an error while trying to set the lobby inventory of the Killer.", e);
                }
            });
            getSurvivorImpls().forEach(DbmPlayerImpl::cleanUp);
            getKillerImpl().ifPresent(DbmPlayerImpl::cleanUp);
            vaultManager.clear();
            lobbyManager.createTimer();
        }
    }

    protected abstract void showEndgameCollapse() throws ImplementationException;

    public boolean areThereLivingSurvivors() {
        for (SurvivorImpl s : survivorImplSet) {
            if (!EnumSet.of(HealthStateEnum.ON_HOOK, HealthStateEnum.DEAD, HealthStateEnum.ESCAPED).contains(s.getHealth().getState()))
                return true;
        }
        return false;
    }

    protected abstract void setGameBaseInventory(DbmPlayerImpl dbmPlayerImpl) throws ImplementationException;

    protected abstract void setLobbyInventory(DbmPlayerImpl dbmPlayerImpl) throws ImplementationException;

    public abstract void updateObjectivesDisplay();

    protected abstract void updateMenus();

    protected abstract void updatePerkItems();

    protected abstract void cleanUp();

    protected final Optional<KillerImpl> getKillerImpl() {
        return Optional.ofNullable(killerImpl);
    }

    protected final Set<SurvivorImpl> getSurvivorImpls() {
        return survivorImplSet;
    }

    public Set<SurvivorImpl> getHasNotMetWithEveryone() {
        return getSurvivorImpls().stream().filter(SurvivorImpl::hasNotMetWithEveryone).collect(Collectors.toSet());
    }

    protected abstract int getMinimumSurvivorAmount();

    private final class LobbyManager {
        private static final long SECONDS = 60;
        private Toggleable lobbyTimer;
        private long remaining = SECONDS;

        LobbyManager() {
            createTimer();
        }

        private void createTimer() {
            this.lobbyTimer = createToggleableTimer(5, 20);
            this.lobbyTimer.addRunnable(TimerEventTypeEnum.TICK, this::tick);
        }

        private boolean playerCountRequirementFulfilled() {
            if (getKiller().isPresent()) {
                return getSurvivors().size() >= getMinimumSurvivorAmount();
            }
            return false;
        }

        private boolean hasReady() {
            var optK = getKillerImpl();
            if (optK.isPresent() && optK.get().getReady())
                return true;
            for (var survivor : getSurvivorImpls())
                if (survivor.getReady())
                    return true;
            return false;
        }


        private void controlLobbyCountdown() {
            if (getInProgress())
                lobbyManager.off();
            else if (hasReady() && playerCountRequirementFulfilled())
                lobbyManager.on();
            else
                lobbyManager.off();
        }

        void on() {
            if (!lobbyTimer.isOn())
                announceTime();
            lobbyTimer.on();
        }

        void off() {
            if (lobbyTimer.isOn() && !getInProgress())
                announce(LanguageManager.getString(LanguageTextEnum.PLAYERS_COUNTDOWN_STOPPED));
            lobbyTimer.off();
            reset();
        }

        private void announceTime() {
            announce(LanguageManager.getString(LanguageTextEnum.PLAYERS_COUNTDOWN_LEFT, remaining));
        }

        void reset() {
            remaining = SECONDS;
        }

        private void tick() {
            remaining--;
            if (isEveryoneReady()) {
                start(GameStartTypeEnum.NORMAL);
                lobbyTimer.off();
            } else if (remaining == 0) {
                if (hasReady())
                    start(GameStartTypeEnum.NORMAL);
                lobbyTimer.off();
            } else {
                if (remaining % 10 == 0) {
                    announceTime();
                }
            }
        }

        private boolean isEveryoneReady() {
            boolean res = getSurvivorImpls().stream().allMatch(DbmPlayerImpl::getReady);
            var optK = getKillerImpl();
            return res && optK.isPresent() && optK.get().getReady();
        }
    }

    private final class InjectHelper {
        void injectObjects() {
            injectGameObjects();
            injectWorldObjects();
            injectPerks();
        }

        void injectItem(ItemImpl<? extends ItemCore> item) {
            ComponentInjector.injectComponent(item.getCore(), GameImpl.this, null, null, null, item, DeadByMoonlightAPI.getOwner(item.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow());
        }

        private void injectGameObjects() {
            gameComponents.forEach(
                    g -> ComponentInjector.injectComponent(g.getCore(), GameImpl.this, null, null, null, null, DeadByMoonlightAPI.getOwner(g.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow())
            );
        }

        private void injectWorldObjects() {
            arena.getWorldObjectList().forEach(
                    w -> ComponentInjector.injectComponent(w.getCore(), GameImpl.this, null, null, (WorldObjectImpl<?>) w, null, DeadByMoonlightAPI.getOwner(w.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow())
            );
        }

        private void injectPerks() {
            survivorImplSet.forEach(
                    s -> s.getPerks().forEach(
                            p -> ComponentInjector.injectComponent(p.getCore(), GameImpl.this, s, (PerkImpl<?>) p, null, null, DeadByMoonlightAPI.getOwner(p.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow())
                    )
            );
            getKillerImpl().ifPresent(
                    k -> k.getPerks().forEach(
                            p -> ComponentInjector.injectComponent(p.getCore(), GameImpl.this, k, (PerkImpl<?>) p, null, null, DeadByMoonlightAPI.getOwner(p.getCore().getClass()).map(ComponentOwner::getLogger).orElseThrow())
                    )
            );
        }
    }

    public abstract class VaultManager {
        private final HashMap<BlockCoordinate, Integer> blockedVaults = new HashMap<>();
        private Toggleable vaultTimer;

        protected VaultManager() {
            this.vaultTimer = GameImpl.this.createToggleableTimer(0, 1);
            this.vaultTimer.addRunnable(TimerEventTypeEnum.TICK, this::onTick);
        }

        private void onTick() {
            if (blockedVaults.isEmpty())
                vaultTimer.off();
            HashMap<BlockCoordinate, Integer> newMap = new HashMap<>(blockedVaults);
            for (var e : newMap.entrySet()) {
                int durationLeft = newMap.get(e.getKey()) - 1;
                if (durationLeft > 0) {
                    if (durationLeft % 80 == 0) {
                        try {
                            displayBlock(e.getKey());
                        } catch (ImplementationException e1) {
                            logger.log(Level.WARNING, "There was an error while trying to show the vault block.", e1);
                        }
                    }
                    blockedVaults.replace(e.getKey(), durationLeft);
                } else
                    blockedVaults.remove(e.getKey());
            }
        }

        private void clear() {
            blockedVaults.clear();
            this.vaultTimer = GameImpl.this.createToggleableTimer(0, 1);
            this.vaultTimer.addRunnable(TimerEventTypeEnum.TICK, this::onTick);
        }

        void blockVault(BlockCoordinate block, int duration) {
            blockedVaults.put(block, duration);
            try {
                displayBlock(block);
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to show the vault block.", e);
            }
            if (!vaultTimer.isOn())
                vaultTimer.on();

        }

        protected abstract void displayBlock(BlockCoordinate blockCoordinate) throws ImplementationException;

        public boolean isVaultBlocked(BlockCoordinate block) {
            return blockedVaults.containsKey(block);
        }

        void unblockVault(BlockCoordinate block) {
            blockedVaults.remove(block);
        }
    }
}
