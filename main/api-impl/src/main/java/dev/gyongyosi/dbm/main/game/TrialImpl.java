package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.GameComponentConfig;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.config.StatusEffectConfig;
import dev.gyongyosi.dbm.api.event.Cancellable;
import dev.gyongyosi.dbm.api.event.Event;
import dev.gyongyosi.dbm.api.event.PlayerEvent;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.game.Arena;
import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.TrialStartTypeEnum;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponent;
import dev.gyongyosi.dbm.api.game.gamecomponent.GameComponentCore;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.ReasonBuilder;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.main.AbstractApi;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.EventListenerManager;
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.event.global.EndgameCollapseEventImpl;
import dev.gyongyosi.dbm.main.event.global.TrialFinishedEventImpl;
import dev.gyongyosi.dbm.main.event.global.TrialStartedEventImpl;
import dev.gyongyosi.dbm.main.event.global.WorldInitEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.HealthStateChangedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.ObsessionChangedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.PalletDropEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetInitialObsessionChanceEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetItemRarityEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDistanceEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.exception.SurvivorNotInTrialException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.gamecomponent.GameComponentImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.statuseffect.StatusEffectImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.onboarding.tip.TipCreator;
import dev.gyongyosi.dbm.main.reflect.ComponentInjector;
import dev.gyongyosi.dbm.main.reflect.InjectableTypeEnum;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;
import dev.gyongyosi.dbm.main.util.Cache;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public abstract class TrialImpl implements Trial {
    private static final Set<Class<? extends PlayerEvent>> ALLOWED_PLAYER_NOT_IN_GAME_EVENTS = Set.of(HealthStateChangedEventImpl.class);

    private final Logger logger;
    private final Map<String, Object> arenaConfiguration;
    private final BlockCoordinate lobbyCoordinate;
    private final int maxPlayerAmount;
    private final Set<GameComponentImpl<? extends GameComponentCore>> gameComponents = new HashSet<>();
    private final Set<SurvivorImpl> survivorImplSet = new HashSet<>();
    private final Set<Event> runningEvents = new HashSet<>();
    private final List<EventListener> eventListeners = new ArrayList<>();
    private final List<Item<? extends ItemCore>> items = new ArrayList<>();
    private final Map<UUID, String> objectivesMap = new HashMap<>();
    protected final List<Toggleable> toggleableList = new ArrayList<>();
    protected final List<SoundSourceImpl> soundSourceList = new ArrayList<>();
    private final InjectHelper injectHelper = new InjectHelper();
    private final boolean tipsEnabled;

    private KillerImpl killerImpl;
    private LobbyManager lobbyManager = null;
    protected PlayArena arena;
    private boolean inProgress = false;
    private VaultManager vaultManager;
    private Toggleable inventoryTimer;
    private int survivorsQuit = 0;
    protected boolean endGame = false;
    private Survivor obsession = null;

    protected TrialImpl(Logger logger, Map<String, Object> arenaConfiguration, boolean tipsEnabled) {
        this.logger = logger;
        this.arenaConfiguration = arenaConfiguration;
        this.tipsEnabled = tipsEnabled;
        this.lobbyCoordinate = (BlockCoordinate) arenaConfiguration.get("spawnpoints.lobby");
        this.maxPlayerAmount = (int) arenaConfiguration.get("players.maximumSurvivors") + 1;
    }

    protected void setVaultManager(VaultManager vaultManager) {
        this.vaultManager = vaultManager;
    }

    protected void setLobbyManager(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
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
        try {
            if (!inProgress)
                return;
            if (runningEvents.contains(event)) {
                throw new IllegalStateException("You cannot run an event that is already running.");
            }
            if (event instanceof PlayerEvent playerEvent && playerEvent.getDbmPlayer() instanceof Survivor s && !s.getHealth().getState().isInGame() && !ALLOWED_PLAYER_NOT_IN_GAME_EVENTS.contains(event.getClass())) {
                throw new SurvivorNotInTrialException();
            }
            runningEvents.add(event);
            for (EventListener listener : eventListeners) {
                if (listener.getEvent().isAssignableFrom(event.getClass()) &&
                        (!(event instanceof Cancellable c) || (!c.isCancelled() || listener.getAnnotation().ignoreCancelled()))) {
                    getComponentsOfType(listener.getClazz()).forEach(core -> listener.execute(core, event));
                }
            }
            runningEvents.remove(event);
        } catch (SurvivorNotInTrialException e) {
            logger.log(Level.WARNING, "Event " + event.getClass().getName() + " is about a Survivor who is not in the Trial anymore, skipping running the event.", e);
        }
    }

    @SuppressWarnings("unchecked")
    private <T extends ComponentCore> List<T> getComponentsOfType(Class<T> clazz) {
        List<T> components = new ArrayList<>();
        gameComponents.stream()
                .map(GameComponent::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add);

        arena.getWorldObjectList().stream()
                .map(WorldObject::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add);

        getSurvivors().stream()
                .map(Survivor::getStatusEffects)
                .flatMap(Collection::stream)
                .map(StatusEffect::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add);

        getSurvivors().stream()
                .map(Survivor::getPerks)
                .flatMap(Collection::stream)
                .map(Perk::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add);

        getKiller().ifPresent(k -> k.getStatusEffects().stream()
                .map(StatusEffect::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add));

        getKiller().ifPresent(k -> k.getPerks().stream()
                .map(Perk::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add));

        items.stream()
                .filter(item -> item.getHolder().isPresent() && item.getHolder().get().isItemInHands() && item.isUsable())
                .map(Item::getCore)
                .filter(c -> clazz.isAssignableFrom(c.getClass()))
                .map(c -> (T) c)
                .forEach(components::add);
        return components;
    }

    @Override
    public final boolean getInProgress() {
        return inProgress;
    }

    @Override
    public boolean getExitGatesPowered() {
        return arena.getExitGateList().stream().map(e -> (ExitGateImpl) e).allMatch(ExitGateImpl::isPowered);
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
    public UUID createObjective(String text) {
        Objects.requireNonNull(text);
        var id = UUID.randomUUID();
        objectivesMap.put(id, text);
        return id;
    }

    @Override
    public void updateObjective(UUID uuid, String text) {
        if (uuid != null && text != null) {
            if (objectivesMap.containsKey(uuid)) {
                objectivesMap.put(uuid, text);
                updateObjectivesDisplay();
            } else {
                throw new IllegalArgumentException("Objective with id '" + uuid + "' was not found.");
            }
        }
        updateObjectivesDisplay();
    }

    @Override
    public boolean removeObjective(UUID uuid) {
        Objects.requireNonNull(uuid);
        return objectivesMap.remove(uuid) != null;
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
        var config = ApiHolder.getApi().getConfigOfCore(itemClass);
        if (config.isEmpty())
            throw new IllegalArgumentException("ItemClass '" + itemClass.getName() + "' was not found in ItemConfigs.");

        var itemConfig = ((ItemConfig)config.get()).getConfigForRarity(rarity);
        generateValues(itemConfig);
        itemConfig.remove("maximum");
        itemConfig.remove("minimum");

        var item = new ItemImpl<>(itemClass, rarity, itemConfig, this);
        injectHelper.injectItem(item);
        items.add(item);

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
        var itemCores = ApiHolder.getApi().getComponentsOfType(ItemCore.class);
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
        new ArrayList<>(toggleableList).stream()
                .filter(Toggleable::isOn)
                .map(t -> (ToggleableImpl) t)
                .filter(ToggleableImpl::tick)
                .map(t -> t.getRunnableList(ToggleableEventTypeEnum.TICK))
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

    protected Set<String> getObjectivesSet() {
        return new HashSet<>(objectivesMap.values());
    }

    private void setupListeners() {
        eventListeners.clear();
        Set<Class<? extends ComponentCore>> loadedClasses = new HashSet<>();
        List<EventListener> gameObjListeners = new ArrayList<>();
        for (var g : gameComponents) {
            if (loadedClasses.contains(g.getCore().getClass()))
                continue;
            gameObjListeners.addAll(EventListenerManager.getListeners(g.getCore().getClass()));
            loadedClasses.add(g.getCore().getClass());
        }
        Collections.sort(gameObjListeners);
        eventListeners.addAll(gameObjListeners);

        List<EventListener> worldObjectListeners = new ArrayList<>();
        for (var w : arena.getWorldObjectList()) {
            if (loadedClasses.contains(w.getCore().getClass()))
                continue;
            worldObjectListeners.addAll(EventListenerManager.getListeners(w.getCore().getClass()));
            loadedClasses.add(w.getCore().getClass());
        }
        Collections.sort(worldObjectListeners);
        eventListeners.addAll(worldObjectListeners);

        List<EventListener> playerListeners = new ArrayList<>();
        for (SurvivorImpl s : survivorImplSet) {
            addPlayerListeners(s, playerListeners, loadedClasses);
        }
        if (killerImpl != null) {
            addPlayerListeners(killerImpl, playerListeners, loadedClasses);
        }
        Collections.sort(playerListeners);
        eventListeners.addAll(playerListeners);

        List<EventListener> itemListeners = new ArrayList<>();
        for (var itemCoreClass : ApiHolder.getApi().getComponentsOfType(ItemCore.class)) {
            if (loadedClasses.contains(itemCoreClass))
                continue;
            itemListeners.addAll(EventListenerManager.getListeners(itemCoreClass));
            loadedClasses.add(itemCoreClass);
        }
        Collections.sort(itemListeners);
        eventListeners.addAll(itemListeners);
    }

    private void addPlayerListeners(DbmPlayerImpl dbmPlayerImpl, List<EventListener> playerListeners, Set<Class<? extends ComponentCore>> loadedClasses) {
        for (var se : dbmPlayerImpl.getStatusEffects()) {
            if (loadedClasses.contains(se.getCore().getClass()))
                continue;
            playerListeners.addAll(EventListenerManager.getListeners(se.getCore().getClass()));
            loadedClasses.add(se.getCore().getClass());
        }
        for (Perk<?> p : dbmPlayerImpl.getPerks()) {
            if (loadedClasses.contains(p.getCore().getClass()))
                continue;
            playerListeners.addAll(EventListenerManager.getListeners(p.getCore().getClass()));
            loadedClasses.add(p.getCore().getClass());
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
                other.addPoints(PointCategoryEnum.SURVIVAL, 600, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_ABANDONED), true);
            }
            tryEnd(false);
        }
        ((AuraImpl) survivorImpl.getAura()).clear();
        survivorImpl.cleanUp();
        Cache.removePlayerCache(survivorImpl.getId());
        refreshLobbySidebar();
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
                    survivorImpl.escape(EscapeReasonEnum.KILLER_LEFT);
            }
        }
        Cache.removePlayerCache(killerImpl.getId());
        ((AuraImpl) killerImpl.getAura()).clear();
        refreshLobbySidebar();
        tryEnd(false);
        return true;
    }

    public void dropPallet(List<BlockCoordinate> pallets, SurvivorImpl survivorImpl) {
        if (killerImpl == null)
            return;
        GetStunDistanceEventImpl event = new GetStunDistanceEventImpl(survivorImpl);
        runEvent(event);
        var result = event.calculateResult();
        var inDistancePallet = pallets.stream()
                .filter(p -> p.toPosition().distance(killerImpl.getLocation()) <= result)
                .findFirst();
        if (inDistancePallet.isPresent()) {
            survivorImpl.stun(60, new ReasonBuilder().setDbmPlayer(survivorImpl).setBlock(inDistancePallet.get()).build());
        } else if (pallets.stream().anyMatch(killerImpl::isInTerrorRadius)) {
            survivorImpl.addPoints(PointCategoryEnum.BOLDNESS, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_PALLETDROP), true);
        }
        killerImpl.alert(new AlertReasonBuilder().setBlock(pallets.get(0)).setPalletDrop().setDbmPlayer(survivorImpl).build(), pallets.get(0).toPosition());
        runEvent(new PalletDropEventImpl(survivorImpl, pallets));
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
        refreshLobbySidebar();
    }

    protected abstract void refreshLobbySidebar();

    public void start(TrialStartTypeEnum startType) {
        try {
            if (startType == TrialStartTypeEnum.ADMIN || startType == TrialStartTypeEnum.NORMAL) {
                this.inventoryTimer = createToggleableTimer(0, 1);
                this.inventoryTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::updateMenus, Integer.MAX_VALUE);
                this.inventoryTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::updatePerkItems, Integer.MAX_VALUE - 1);
                setArena(createArena());
                arena.placeBlocks();
                createHexTotems();
                injectHelper.injectTotems();
                finishStartArena();
                sendTips();
                var shuffledSurvivors = new ArrayList<>(survivorImplSet);
                Collections.shuffle(shuffledSurvivors);
                for (var s : shuffledSurvivors) {
                    var e = new GetInitialObsessionChanceEventImpl(s);
                    runEvent(e);
                    var percent = ThreadLocalRandom.current().nextDouble();
                    if (percent <= e.calculateResult()) {
                        setObsession(s);
                        break;
                    }
                }
                if (obsession == null && !shuffledSurvivors.isEmpty()) {
                    setObsession(shuffledSurvivors.getFirst());
                }
                runEvent(new TrialStartedEventImpl(this, startType));
                getSurvivors().forEach(s -> s.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_SURVIVOR), 5, 40, 5));
                getKiller().ifPresent(k -> k.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_KILLER), 5, 40, 5));
            } else
                throw new IllegalStateException("StartType unknown: " + startType);
        } catch (InvalidArenaException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendTips() {
        for (var s : getSurvivors()) {
            var tip = TipCreator.createTip(tipsEnabled);
            tip.sendTip(s);
        }
        getKiller().ifPresent(k -> TipCreator.createTip(tipsEnabled).sendTip(k));
    }

    @Override
    public Survivor getObsession() {
        return obsession;
    }

    @Override
    public void setObsession(Survivor survivor) {
        if (survivor == null)
            throw new IllegalArgumentException("Survivor cannot be null");
        if (survivor == obsession)
            return;
        Survivor oldObsession = this.obsession;
        if (oldObsession != null)
            oldObsession.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_OBSESSION_CHANGED));
        this.obsession = survivor;
        this.obsession.sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_NOTIFY_OBSESSION_BECOME));
        announce(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_ANNOUNCE_OBSESSION, survivor.getDisplayName()));
        if (oldObsession != null) {
            runEvent(new ObsessionChangedEventImpl(survivor, oldObsession));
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
            announce(LanguageManager.getInstance().getString(LanguageTextEnum.ARENAERROR_FAIRWORLDOBJECT));
        }
        instantiateStatusEffects();
        instantiateGameComponents();
        setupListeners();
        injectHelper.injectObjects();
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

    private void instantiateStatusEffects() {
        for (SurvivorImpl survivor : survivorImplSet) {
            instantiateStatusEffect(survivor, e -> e.getPlayerTypes().contains(DbmPlayerTypeEnum.SURVIVOR));
        }

        var optK = getKillerImpl();
        if (optK.isPresent()) {
            var killer = optK.get();
            instantiateStatusEffect(killer, e -> e.getPlayerTypes().contains(DbmPlayerTypeEnum.KILLER));
        }
    }

    private void instantiateStatusEffect(DbmPlayerImpl player, Predicate<StatusEffectConfig> predicate) {
        ApiHolder.getApi().getConfigsOfType(StatusEffectConfig.class).stream()
                .filter(predicate)
                .map(config -> {
                    try {
                        var c = (Class<StatusEffectCore>) Class.forName(config.getClassPath());
                        return new StatusEffectImpl<>(c);
                    } catch (ClassNotFoundException e) {
                        logger.log(Level.WARNING, config.getClassPath() + " was not found.");
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .forEach(s -> {
                    s.setDbmPlayer(player);
                    player.addStatusEffect(s);
                });
    }

    private void instantiateGameComponents() {
        for (var config : ApiHolder.getApi().getConfigsOfType(GameComponentConfig.class)) {
            try {
                var clazz = getClassForName(config.getClassPath(), GameComponentCore.class);
                gameComponents.add(new GameComponentImpl<>(clazz));
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private void createHexTotems() {
        if (killerImpl != null) {
            for (var p : killerImpl.getPerks()) {
                if (p.getConfig().getHexTotemAmount() > 0) {
                    var totems = new ArrayList<>(arena.getWorldObjectsOfType(Totem.class).stream()
                            .filter(t -> !t.getCore().isHex() && !t.getCore().isBoon() && !t.getCore().isCleansed())
                            .toList());
                    if (totems.size() < p.getConfig().getHexTotemAmount()) {
                        logger.log(Level.WARNING, "Perk '{0}' is asking for more Totems than how many is available.", p.getCore().getClass().getSimpleName());
                        continue;
                    }

                    Collections.shuffle(totems);

                    var selectedTotems = new ArrayList<WorldObject<Totem>>();
                    for (int i = 0; i < p.getConfig().getHexTotemAmount(); i++) {
                        selectedTotems.add(totems.removeFirst());
                    }

                    selectedTotems.forEach(
                            t -> t.getCore().setPerks(List.of(p))
                    );
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private <T> Class<T> getClassForName(String className, Class<T> type) throws ClassNotFoundException {
        Class<?> rawClass = Class.forName(className);

        if (!type.isAssignableFrom(rawClass)) {
            throw new ClassCastException("Cannot cast " + rawClass.getName() + " to " + type.getName());
        }

        return (Class<T>) rawClass;
    }

    public final void tryEnd(boolean forceful) {
        if (killerImpl == null || !areThereLivingSurvivors() || forceful) {
            runEvent(new TrialFinishedEventImpl(this, forceful));
            end();
        }
    }

    public void addSpectator(Survivor survivor) {
        try {
            handleAddSpectator(survivor);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to add a Survivor to the spectators.", e);
            survivor.sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        tryEnd(false);
    }

    protected abstract void handleAddSpectator(Survivor survivor) throws ImplementationException;

    private void end() {
        if (inProgress) {
            arena.getWorldObjectsOfType(Totem.class).forEach(t -> t.getCore().setDull());
            cleanUp();
            var optK = getKiller();
            if (optK.isPresent()) {
                Killer killer = optK.get();
                killer.addPoints(PointCategoryEnum.BRUTALITY, 625D * survivorsQuit, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_QUITTER), true);
                if (getSurvivorsWithState(HealthStateEnum.ESCAPED).isEmpty())
                    killer.addPoints(PointCategoryEnum.DEVIOUSNESS, 2500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_NO_ONE_ESCAPED), true);
            }
            announcePoints();
            inProgress = false;
            toggleableList.stream().filter(Toggleable::isOn).forEach(Toggleable::off);
            toggleableList.clear();
            soundSourceList.stream().filter(SoundSource::isOn).forEach(SoundSource::off);
            soundSourceList.clear();
            gameComponents.clear();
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
            items.clear();
        }
    }

    protected abstract void announcePoints();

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

    protected long getRemainingCountdown() {
        return lobbyManager.remaining;
    }

    protected abstract class LobbyManager {
        private static final long SECONDS = 60;
        private Toggleable lobbyTimer;
        private long remaining = SECONDS;

        protected LobbyManager() {

        }

        protected abstract Toggleable createTimer();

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
            if (lobbyTimer == null) {
                this.lobbyTimer = createTimer();
                this.lobbyTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::tick);
            }
            if (getInProgress())
                lobbyManager.off();
            else if (hasReady() && playerCountRequirementFulfilled())
                lobbyManager.on();
            else
                lobbyManager.off();
        }

        void on() {
            lobbyTimer.on();
        }

        void off() {
            lobbyTimer.off();
            reset();
        }

        void reset() {
            remaining = SECONDS;
        }

        private void tick() {
            remaining--;
            if (isEveryoneReady()) {
                start(TrialStartTypeEnum.NORMAL);
                lobbyTimer.off();
            } else if (remaining == 0) {
                if (hasReady())
                    start(TrialStartTypeEnum.NORMAL);
                lobbyTimer.off();
            }
            refreshLobbySidebar();
        }

        private boolean isEveryoneReady() {
            boolean res = getSurvivorImpls().stream().allMatch(DbmPlayerImpl::getReady);
            var optK = getKillerImpl();
            return res && optK.isPresent() && optK.get().getReady();
        }
    }

    private final class InjectHelper {
        void injectObjects() {
            injectGameComponents();
            injectWorldObjects();
            injectPerks();
            injectStatusEffects();
        }

        private void injectConfigurations(ComponentImpl<?> component) {
            final var configurationFields = getConfigurationFields(component.getCore().getClass());
            final var config = ApiHolder.getApi().getConfigOfCore(component.getCore().getClass())
                    .orElseThrow();
            for (final var field : configurationFields) {
                logger.info("Injecting field " + field.getName());
                final String name = field.getName();
                final var variable = config.get(name);
                if (variable != null) {
                    field.setAccessible(true);
                    try {
                        if (field.getType().isAssignableFrom(String.class)) {
                            field.set(component.getCore(), variable.toString());
                        } else if (field.getType().isAssignableFrom(Boolean.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("boolean"))) {
                            field.set(component.getCore(), Boolean.parseBoolean(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Byte.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("byte"))) {
                            field.set(component.getCore(), Byte.parseByte(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Short.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("short"))) {
                            field.set(component.getCore(), Short.parseShort(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Integer.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("int"))) {
                            field.set(component.getCore(), Integer.parseInt(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Long.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("long"))) {
                            field.set(component.getCore(), Long.parseLong(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Float.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("float"))) {
                            field.set(component.getCore(), Float.parseFloat(variable.toString()));
                        } else if (field.getType().isAssignableFrom(Double.class)
                                || (field.getType().isPrimitive() && field.getType().getSimpleName().equals("double"))) {
                            field.set(component.getCore(), Double.parseDouble(variable.toString()));
                        } else {
                            logger.log(Level.SEVERE, "Configuration injection unsuccessful, field type '"
                                    + field.getType().getSimpleName() + "' is not supported.");
                        }
                    } catch (IllegalAccessException e) {
                        logger.log(Level.SEVERE, "Configuration injection unsuccessful, could not access " +
                                "variable '" + field.getName() + "'.", e);
                    } catch (NumberFormatException e) {
                        logger.log(Level.SEVERE, "Configuration injection unsuccessful, type in configuration " +
                                "does not match the type in Component for field '" + field.getName() + "'.", e);
                    }
                } else {
                    logger.log(Level.WARNING, "Configuration injection unsuccessful, could not find variable '"
                            + name + "' in the config of Component '" + component.getCore().getClass().getName() + "'.");
                }
            }
        }

        private List<Field> getConfigurationFields(Class<?> clazz) {
            final var fields = new ArrayList<Field>();
            for (final var field : ReflectionHelper.getAllFields(new ArrayList<>(), clazz)) {
                logger.info("Checking field " + field.getName());
                if (field.isAnnotationPresent(Inject.class)
                        && ReflectionHelper.getInjectableType(field) == InjectableTypeEnum.CONFIGURATION) {
                    fields.add(field);
                }
            }
            return fields;
        }

        void injectItem(ItemImpl<? extends ItemCore> item) {
            ComponentInjector.injectComponent(item.getCore(), ApiHolder.getApi().getExtensionOf(item.getCore().getClass()).map(Extension::getLogger).orElseThrow(), InjectableTypeEnum.LOGGER);
            ComponentInjector.injectComponent(item.getCore(), TrialImpl.this, InjectableTypeEnum.GAME);
            ComponentInjector.injectComponent(item.getCore(), item, InjectableTypeEnum.ITEM);

            injectConfigurations(item);
        }

        void injectTotems() {
            getKillerImpl().ifPresent(k -> {
                for (var p : k.getPerks()) {
                    injectTotems(p);
                }
            });
        }

        private void injectGameComponents() {
            for (var gc : gameComponents) {
                ComponentInjector.injectComponent(gc.getCore(), ApiHolder.getApi().getExtensionOf(gc.getCore().getClass()).map(Extension::getLogger).orElseThrow(), InjectableTypeEnum.LOGGER);
                ComponentInjector.injectComponent(gc.getCore(), TrialImpl.this, InjectableTypeEnum.GAME);

                injectConfigurations(gc);
            }
        }

        private void injectWorldObjects() {
            for (var wo : arena.getWorldObjectList()) {
                ComponentInjector.injectComponent(wo.getCore(), ApiHolder.getApi().getExtensionOf(wo.getCore().getClass()).map(Extension::getLogger).orElseThrow(), InjectableTypeEnum.LOGGER);
                ComponentInjector.injectComponent(wo.getCore(), TrialImpl.this, InjectableTypeEnum.GAME);
                ComponentInjector.injectComponent(wo.getCore(), wo, InjectableTypeEnum.WORLD_OBJECT);

                injectConfigurations((ComponentImpl<?>) wo);
            }
        }

        private void injectPerks() {
            for (var s : survivorImplSet) {
                for (var p : s.getPerks()) {
                    injectPerk(s, p);
                }
            }
            getKillerImpl().ifPresent(k -> {
                for (var p : k.getPerks()) {
                    injectPerk(k, p);
                }
            });
        }

        private void injectPerk(DbmPlayer player, Perk<? extends PerkCore> p) {
            injectPlayerOwned(p.getCore(), player);
            ComponentInjector.injectComponent(p.getCore(), p, InjectableTypeEnum.PERK);

            injectConfigurations((ComponentImpl<?>) p);
        }

        private void injectTotems(Perk<? extends PerkCore> p) {
            // TODO
            var fields = ((AbstractApi)ApiHolder.getApi()).getTotemFields(p.getCore().getClass());
            if (fields.isEmpty())
                return;

            if (p.getConfig().getHexTotemAmount() != fields.size()) {
                logger.log(Level.SEVERE, "Perk '{0}' inject Totem amount and config totemAmount is not the same.", p.getCore().getClass().getSimpleName());
                return;
            }

            var totems = arena.getWorldObjectsOfType(Totem.class).stream()
                    .filter(t -> t.getCore().getPerks().contains(p))
                    .toList();

            if (totems.size() < fields.size())
                logger.log(Level.WARNING, "Perk '{0}' requested more Totems than how many was available ({1}).", new Object[]{p.getCore().getClass().getSimpleName(), totems.size()});

            totems.forEach(t -> {
                var f = fields.removeFirst();
                ComponentInjector.injectComponent(p.getCore(), t.getCore(), f);
            });
        }

        private void injectStatusEffects() {
            for (var s : survivorImplSet) {
                for (var e : s.getStatusEffects()) {
                    injectStatusEffect(s, e);
                }
            }
            getKillerImpl().ifPresent(k -> {
                for (var e : k.getStatusEffects()) {
                    injectStatusEffect(k, e);
                }
            });
        }

        private void injectStatusEffect(DbmPlayer player, StatusEffect<?> s) {
            injectPlayerOwned(s.getCore(), player);
            ComponentInjector.injectComponent(s.getCore(), s, InjectableTypeEnum.STATUS_EFFECT);

            injectConfigurations((ComponentImpl<?>) s);
        }

        private void injectPlayerOwned(ComponentCore core, DbmPlayer player) {
            ComponentInjector.injectComponent(core, ApiHolder.getApi().getExtensionOf(core.getClass()).map(Extension::getLogger).orElseThrow(), InjectableTypeEnum.LOGGER);
            ComponentInjector.injectComponent(core, TrialImpl.this, InjectableTypeEnum.GAME);
            if (player instanceof Survivor s)
                ComponentInjector.injectComponent(core, s, InjectableTypeEnum.SURVIVOR);
            else if (player instanceof Killer k)
                ComponentInjector.injectComponent(core, k, InjectableTypeEnum.KILLER);
        }
    }

    public abstract class VaultManager {
        private final HashMap<BlockCoordinate, Integer> blockedVaults = new HashMap<>();
        private Toggleable vaultTimer;

        protected VaultManager() {
            this.vaultTimer = TrialImpl.this.createToggleableTimer(0, 1);
            this.vaultTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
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
            this.vaultTimer = TrialImpl.this.createToggleableTimer(0, 1);
            this.vaultTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::onTick);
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
