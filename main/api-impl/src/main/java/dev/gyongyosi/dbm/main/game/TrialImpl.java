package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.Component;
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
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.event.global.EndgameCollapseEventImpl;
import dev.gyongyosi.dbm.main.event.global.TrialFinishedEventImpl;
import dev.gyongyosi.dbm.main.event.global.TrialStartedEventImpl;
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
import dev.gyongyosi.dbm.main.game.scoreboard.ScoreboardManager;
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
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class TrialImpl implements Trial {
    private static final Set<Class<? extends PlayerEvent>> ALLOWED_PLAYER_NOT_IN_GAME_EVENTS = Set.of(HealthStateChangedEventImpl.class);

    private final Logger logger;
    private final Map<String, Object> arenaConfiguration;
    private final BlockCoordinate lobbyCoordinate;
    private final int maxPlayerAmount;
    private final Set<GameComponentImpl<? extends GameComponentCore>> gameComponents = new HashSet<>();
    private final Set<SurvivorImpl> survivorImplSet = new HashSet<>();
    private final Set<Event> runningEvents = new HashSet<>();
    private List<EventListenerGroup> eventListenerGroups = List.of();
    private final Deque<Runnable> matchCleanup = new ArrayDeque<>();
    private final List<Item<? extends ItemCore>> items = new ArrayList<>();
    private final Map<UUID, String> objectivesMap = new HashMap<>();
    protected final ScoreboardManager scoreboardManager;
    protected final List<Toggleable> toggleableList = new ArrayList<>();
    protected final List<SoundSourceImpl> soundSourceList = new ArrayList<>();
    private final InjectHelper injectHelper = new InjectHelper();
    private final boolean tipsEnabled;

    private KillerImpl killerImpl;
    private LobbyManager lobbyManager = null;
    protected PlayArena arena;
    private State state = State.LOBBY;
    private boolean disposeRequested;
    private Boolean pendingEnd;
    private VaultManager vaultManager;
    private Toggleable inventoryTimer;
    private int survivorsQuit = 0;
    protected boolean endGame = false;
    private Survivor obsession = null;

    private enum State {
        LOBBY, STARTING, RUNNING, ENDING, RESETTING, DISPOSED
    }

    protected TrialImpl(Logger logger, Map<String, Object> arenaConfiguration, boolean tipsEnabled, ScoreboardManager scoreboardManager) {
        this.logger = logger;
        this.arenaConfiguration = arenaConfiguration;
        this.tipsEnabled = tipsEnabled;
        this.scoreboardManager = scoreboardManager;
        this.lobbyCoordinate = (BlockCoordinate) arenaConfiguration.get("spawnpoints.lobby");
        this.maxPlayerAmount = (int) arenaConfiguration.get("players.maximumSurvivors") + 1;
        scoreboardManager.initScoreboard(this);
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
            if (!getInProgress())
                return;
            if (runningEvents.contains(event)) {
                throw new IllegalStateException("You cannot run an event that is already running.");
            }
            if (event instanceof PlayerEvent playerEvent && playerEvent.getDbmPlayer() instanceof Survivor s && !s.getHealth().getState().isInGame() && !ALLOWED_PLAYER_NOT_IN_GAME_EVENTS.contains(event.getClass())) {
                throw new SurvivorNotInTrialException();
            }
            runningEvents.add(event);
            try {
                for (EventListenerGroup group : eventListenerGroups) {
                    group.dispatch(event);
                }
            } finally {
                runningEvents.remove(event);
            }
        } catch (SurvivorNotInTrialException e) {
            logger.log(Level.WARNING, "Event " + event.getClass().getName() + " is about a Survivor who is not in the Trial anymore, skipping running the event.", e);
        }
    }

    @Override
    public final boolean getInProgress() {
        return arena != null && (state == State.STARTING || state == State.RUNNING || state == State.ENDING);
    }

    protected final boolean isLobbyOpen() {
        return state == State.LOBBY && !disposeRequested;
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

    public Set<String> getObjectivesSet() {
        return new HashSet<>(objectivesMap.values());
    }

    private void setupListeners() {
        var api = (AbstractApi) ApiHolder.getApi();
        eventListenerGroups = List.of(
                new EventListenerGroup(api, () -> targetsOf(this, gameComponents)),
                new EventListenerGroup(api, () -> arena.getWorldObjectList().stream()
                        .map(object -> new Pair<>(object, object.getCore()))),
                new EventListenerGroup(api, () -> survivorImplSet.stream()
                        .flatMap(survivor -> targetsOf(survivor, survivor.getStatusEffects()))),
                new EventListenerGroup(api, () -> survivorImplSet.stream()
                        .flatMap(survivor -> targetsOf(survivor, survivor.getPerks()))),
                new EventListenerGroup(api, () -> getKiller().stream()
                        .flatMap(killer -> targetsOf(killer, killer.getStatusEffects()))),
                new EventListenerGroup(api, () -> getKiller().stream()
                        .flatMap(killer -> targetsOf(killer, killer.getPerks()))),
                new EventListenerGroup(this::itemTargets, orderedListeners(api,
                        api.getComponentsOfType(ItemCore.class).stream()))
        );
    }

    private static Stream<Pair<Object, ? extends ComponentCore>> targetsOf(
            Object owner, Collection<? extends Component<?>> components) {
        return components.stream().map(component -> new Pair<>(owner, component.getCore()));
    }

    private Stream<Pair<Object, ? extends ComponentCore>> itemTargets() {
        return items.stream().filter(Item::isUsable)
                .flatMap(item -> item.getHolder().stream()
                        .filter(Survivor::isItemInHands)
                        .map(holder -> new Pair<>(holder, item.getCore())));
    }

    private static List<EventListener> orderedListeners(AbstractApi api,
                                                        Stream<? extends Class<? extends ComponentCore>> coreClasses) {
        return coreClasses.distinct()
                .flatMap(coreClass -> api.getListeners(coreClass).stream())
                .sorted()
                .toList();
    }

    private record EventListenerGroup(Supplier<Stream<Pair<Object, ? extends ComponentCore>>> targets,
                                      List<EventListener> listeners) {
        private EventListenerGroup(AbstractApi api, Supplier<Stream<Pair<Object, ? extends ComponentCore>>> targets) {
            this(targets, orderedListeners(api, targets.get().map(target -> target.second().getClass())));
        }

        private void dispatch(Event event) {
            for (EventListener listener : listeners) {
                if (!listener.getEvent().isInstance(event) || !canRun(listener, event)) {
                    continue;
                }
                var matchingTargets = targets.get()
                        .filter(target -> target.second().getClass() == listener.getClazz())
                        .toList();
                for (var target : matchingTargets) {
                    if (canRun(listener, event)) {
                        listener.execute(target, event);
                    }
                }
            }
        }

        private static boolean canRun(EventListener listener, Event event) {
            return !(event instanceof Cancellable cancellable)
                    || !cancellable.isCancelled()
                    || listener.getAnnotation().ignoreCancelled();
        }
    }

    protected final boolean joinGame(SurvivorImpl survivorImpl) {
        if (!isLobbyOpen()) {
            return false;
        }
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
        updateObjectivesDisplay();
        return r;
    }

    protected final boolean joinGame(KillerImpl killerImpl) {
        if (!isLobbyOpen() || getKiller().isPresent())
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
        updateObjectivesDisplay();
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
        killerImpl.alert(new AlertReasonBuilder().setBlock(pallets.getFirst()).setPalletDrop().setDbmPlayer(survivorImpl).build(), pallets.getFirst().toPosition());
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
        if (isLobbyOpen()) {
            lobbyManager.controlLobbyCountdown();
            updateObjectivesDisplay();
        }
    }

    public void start(TrialStartTypeEnum startType) {
        if (startType != TrialStartTypeEnum.ADMIN && startType != TrialStartTypeEnum.NORMAL) {
            throw new IllegalStateException("StartType unknown: " + startType);
        }
        if (!isLobbyOpen()) {
            throw new IllegalStateException("The trial cannot start outside the lobby.");
        }
        state = State.STARTING;
        try {
            lobbyManager.off();
            var inventoryTimer = createToggleableTimer(0, 1);
            inventoryTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::updateMenus, Integer.MAX_VALUE);
            inventoryTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::updatePerkItems, Integer.MAX_VALUE - 1);
            prepareArena(createArena());
            onMatchCleanup(arena::removeBlocks);
            arena.placeBlocks();
            createHexTotems();
            injectHelper.injectTotems();
            inventoryTimer.on();
            finishStartArena();
            if (disposeRequested) {
                return;
            }
            sendTips();
            selectInitialObsession();
            var survivorSpawns = new ArrayDeque<>(arena.getSurvivorSpawnpointList());
            for (SurvivorImpl survivor : List.copyOf(getSurvivorImpls())) {
                preparePlayer(survivor, survivorSpawns.removeFirst().toPosition());
            }
            if (killerImpl != null) {
                preparePlayer(killerImpl, arena.getKillerSpawnpoint().toPosition());
            }
            if (disposeRequested) {
                return;
            }
            runEvent(new TrialStartedEventImpl(this, startType));
            state = State.RUNNING;
        } catch (InvalidArenaException | ImplementationException e) {
            throw new IllegalStateException("Could not start trial " + getArenaName(), e);
        } finally {
            if (state == State.STARTING) {
                releaseMatch();
            }
        }
        if (disposeRequested || pendingEnd != null) {
            var forceful = disposeRequested || Boolean.TRUE.equals(pendingEnd);
            pendingEnd = null;
            tryEnd(forceful);
        }
        if (state == State.RUNNING) {
            getSurvivors().forEach(s -> s.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_SURVIVOR), 5, 40, 5));
            getKiller().ifPresent(k -> k.sendTitle(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_TITLE), LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_BEGUN_SUBTITLE_KILLER), 5, 40, 5));
        }
    }

    private void selectInitialObsession() {
        var shuffledSurvivors = new ArrayList<>(survivorImplSet);
        Collections.shuffle(shuffledSurvivors);
        for (var survivor : shuffledSurvivors) {
            var event = new GetInitialObsessionChanceEventImpl(survivor);
            runEvent(event);
            if (ThreadLocalRandom.current().nextDouble() <= event.calculateResult()) {
                setObsession(survivor);
                return;
            }
        }
        if (obsession == null && !shuffledSurvivors.isEmpty()) {
            setObsession(shuffledSurvivors.getFirst());
        }
    }

    private void preparePlayer(DbmPlayerImpl player, Position spawn) throws ImplementationException {
        if (!player.teleport(spawn)) {
            throw new ImplementationException("Could not teleport " + player.getId() + " to their trial spawn.");
        }
        setGameBaseInventory(player);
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
        this.obsession = survivor;
        if (oldObsession != null) {
            runEvent(new ObsessionChangedEventImpl(survivor, oldObsession));
        }
        scoreboardManager.updateObjectives();
    }

    protected abstract PlayArena createArena() throws InvalidArenaException;

    protected abstract void finishStartArena();

    private void prepareArena(PlayArena playArena) {
        arena = playArena;
        if (!arena.isFairWorldObjectGeneration()) {
            announce(LanguageManager.getInstance().getString(LanguageTextEnum.ARENAERROR_FAIRWORLDOBJECT));
        }
        instantiateStatusEffects();
        instantiateGameComponents();
        setupListeners();
        injectHelper.injectObjects();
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
        ((AbstractApi) ApiHolder.getApi()).getRegisteredConfigsOfType(StatusEffectConfig.class).stream()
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
        for (var config : ((AbstractApi) ApiHolder.getApi()).getRegisteredConfigsOfType(GameComponentConfig.class)) {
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
        if (state != State.RUNNING && state != State.STARTING) {
            return;
        }
        if (killerImpl != null && areThereLivingSurvivors() && !forceful) {
            return;
        }
        if (state == State.STARTING) {
            pendingEnd = forceful || Boolean.TRUE.equals(pendingEnd);
            return;
        }
        state = State.ENDING;
        try {
            runEvent(new TrialFinishedEventImpl(this, forceful));
            arena.getWorldObjectsOfType(Totem.class).forEach(t ->
                    attemptCleanup("reset a totem", () -> t.getCore().setDull()));
            attemptCleanup("award match rewards", this::awardMatchRewards);
            getKiller().ifPresent(killer -> {
                killer.addPoints(PointCategoryEnum.BRUTALITY, 625D * survivorsQuit, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_QUITTER), true);
                if (getSurvivorsWithState(HealthStateEnum.ESCAPED).isEmpty()) {
                    killer.addPoints(PointCategoryEnum.DEVIOUSNESS, 2500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_NO_ONE_ESCAPED), true);
                }
            });
            announcePoints();
        } finally {
            releaseMatch();
        }
    }

    public final void dispose() {
        if (disposeRequested) {
            return;
        }
        disposeRequested = true;
        if (state == State.RUNNING) {
            tryEnd(true);
        } else if (state == State.LOBBY) {
            disposeLobby();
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

    protected final void onMatchCleanup(Runnable release) {
        if (state != State.STARTING && state != State.RUNNING && state != State.ENDING) {
            throw new IllegalStateException("No match owns this resource.");
        }
        matchCleanup.push(release);
    }

    protected final void onMatchAuraCleanup(AuraImpl aura) {
        onMatchCleanup(aura::clear);
    }

    private void releaseMatch() {
        state = State.RESETTING;
        try {
            stopTimersAndSounds();
            if (arena != null) {
                arena.getExitGateList().forEach(gate -> attemptCleanup("close an exit gate", () -> gate.setOpen(false)));
            }
            while (!matchCleanup.isEmpty()) {
                attemptCleanup("release a match resource", matchCleanup.pop());
            }
            attemptCleanup("reset the platform match state", this::cleanUp);
            arena = null;
            gameComponents.clear();
            eventListenerGroups = List.of();
            items.clear();
            objectivesMap.clear();
            obsession = null;
            survivorsQuit = 0;
            endGame = false;
            pendingEnd = null;
            attemptCleanup("reset the lobby countdown", lobbyManager::resetTimer);
            if (!disposeRequested) {
                List.copyOf(getSurvivorImpls()).forEach(this::returnToLobby);
                getKillerImpl().ifPresent(this::returnToLobby);
                attemptCleanup("reset the vault manager", vaultManager::clear);
                attemptCleanup("refresh the lobby objectives", this::updateObjectivesDisplay);
            }
        } finally {
            state = State.LOBBY;
            if (disposeRequested) {
                disposeLobby();
            }
        }
    }

    private void stopTimersAndSounds() {
        List.copyOf(toggleableList).stream().filter(Toggleable::isOn)
                .forEach(timer -> attemptCleanup("stop a trial timer", timer::off));
        toggleableList.clear();
        List.copyOf(soundSourceList).stream().filter(SoundSource::isOn)
                .forEach(source -> attemptCleanup("stop a trial sound", source::off));
        soundSourceList.clear();
    }

    private void returnToLobby(DbmPlayerImpl player) {
        clearPlayerResources(player);
        attemptCleanup("reset player " + player.getId(), player::cleanUp);
        attemptCleanup("reset player readiness", () -> player.setReady(false));
        attemptCleanup("teleport player to the lobby", () -> player.teleport(getLobbyCoordinate().toPosition()));
        try {
            setLobbyInventory(player);
        } catch (ImplementationException | RuntimeException e) {
            logger.log(Level.WARNING, "Could not restore the lobby inventory for " + player.getId(), e);
        }
    }

    private void clearPlayerResources(DbmPlayerImpl player) {
        attemptCleanup("clear player menus", () -> player.getMenuManager().removeAllProcesses());
        if (player.getAura() instanceof AuraImpl aura) {
            attemptCleanup("clear player aura", aura::clear);
        }
    }

    private void disposeLobby() {
        state = State.DISPOSED;
        attemptCleanup("dispose the lobby countdown", lobbyManager::dispose);
        List.copyOf(getSurvivorImpls()).forEach(this::releasePlayer);
        survivorImplSet.clear();
        getKillerImpl().ifPresent(this::releasePlayer);
        killerImpl = null;
        stopTimersAndSounds();
        attemptCleanup("dispose the platform lobby", this::disposePlatform);
    }

    private void releasePlayer(DbmPlayerImpl player) {
        clearPlayerResources(player);
        if (Cache.getPlayer(player.getId()).orElse(null) == player) {
            Cache.removePlayerCache(player.getId());
        }
    }

    protected final void attemptCleanup(String operation, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            logger.log(Level.WARNING, "Could not " + operation + " in trial " + getArenaName(), e);
        }
    }

    protected void awardMatchRewards() {}

    protected void disposePlatform() {}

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

    public long getRemainingCountdown() {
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
            if (hasReady() && playerCountRequirementFulfilled()) {
                on();
            } else {
                off();
            }
        }

        void on() {
            lobbyTimer.on();
        }

        void off() {
            if (lobbyTimer != null && lobbyTimer.isOn()) {
                lobbyTimer.off();
            }
            reset();
        }

        private void resetTimer() {
            off();
            lobbyTimer = null;
        }

        protected void dispose() {
            resetTimer();
        }

        void reset() {
            remaining = SECONDS;
        }

        private void tick() {
            remaining--;
            if (isEveryoneReady() || remaining == 0) {
                boolean ready = hasReady();
                off();
                if (ready) {
                    try {
                        start(TrialStartTypeEnum.NORMAL);
                    } catch (RuntimeException e) {
                        logger.log(Level.WARNING, "Could not start trial " + getArenaName(), e);
                    }
                }
            }
            updateObjectivesDisplay();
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
