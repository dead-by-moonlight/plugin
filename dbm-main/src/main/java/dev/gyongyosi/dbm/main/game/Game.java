package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.reason.AlertReasonBuilder;
import dev.gyongyosi.dbm.api.util.reason.ReasonBuilder;
import dev.gyongyosi.dbm.main.event.EventListener;
import dev.gyongyosi.dbm.main.event.player.survivor.PalletDropEvent;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDistanceEvent;
import dev.gyongyosi.dbm.main.event.world.WorldInitEvent;
import dev.gyongyosi.dbm.main.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.player.Killer;
import dev.gyongyosi.dbm.main.game.player.Survivor;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectWrapper;

import java.lang.reflect.Method;
import java.util.*;
import java.util.logging.Logger;

public abstract class Game implements dev.gyongyosi.dbm.api.interfaces.game.Game {
    private final Logger logger;
    private final Map<String, Object> arenaConfiguration;
    protected PlayArena arena;
    private boolean inProgress = false;
    private dev.gyongyosi.dbm.main.game.player.Killer killer;
    private final BlockCoordinate lobbyCoordinate;
    private final int maxPlayerAmount;
    private final Set<GameComponent> gameComponentSet = new HashSet<>();
    private final Set<dev.gyongyosi.dbm.main.game.player.Survivor> survivorSet = new HashSet<>();
    private final Set<Item> itemSet = new HashSet<>();
    private final Set<Event> runningEvents = new HashSet<>();
    private final List<EventListener> eventListeners = new ArrayList<>();
    private final List<EventListener> itemEventListeners = new ArrayList<>();
    private final List<HealthStateEnum> interactableStates = List.of(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED);
    private int survivorsQuit = 0;

    private final Map<String, Integer> objectivesMap = new HashMap<>();
    private final List<Toggleable> toggleableList = new ArrayList<>();

    public Game(Logger logger, Map<String, Object> arenaConfiguration) {
        this.logger = logger;
        this.arenaConfiguration = arenaConfiguration;
        this.lobbyCoordinate = (BlockCoordinate) arenaConfiguration.get("spawnpoints.lobby");
        this.maxPlayerAmount = (int) arenaConfiguration.get("players.maximumSurvivors") + 1;
    }

    protected final BlockCoordinate getLobbyCoordinate() {
        return lobbyCoordinate;
    }

    @Override
    public final int getMaxPlayerAmount() {
        return maxPlayerAmount;
    }

    @Override
    public void runEvent(Event event) {
        if (!inProgress)
            return;
        if (runningEvents.contains(event)){
            throw new IllegalStateException("You cannot run an event that is already running.");
        }
        runningEvents.add(event);
        for (EventListener listener : eventListeners){
            listener.execute( event);
        }
        runEventForSurvivorsItems(event);
        runningEvents.remove(event);
    }

    private void runEventForSurvivorsItems(Event event){
        for (Survivor s : survivorSet.stream().filter(s -> interactableStates.contains(s.getState())).toList()){
            if (s.getItem().isPresent()){
                Item item = s.getItem().get();
                if (s.isHoldingItem() && !item.isBroken()){
                    for(EventListener listener : itemEventListeners){
                        if (listener.getObject().equals(item))
                            listener.execute(item, event);
                    }
                }
            }
        }
    }

    @Override
    public boolean getInProgress() {
        return inProgress;
    }

    @Override
    public Set<dev.gyongyosi.dbm.api.interfaces.player.Survivor> getSurvivors() {
        return new HashSet<>(survivorSet);
    }

    @Override
    public Optional<dev.gyongyosi.dbm.api.interfaces.player.Killer> getKiller() {
        return Optional.ofNullable(killer);
    }

    @Override
    public Optional<WorldObject> getWorldObject(BlockCoordinate blockCoordinate) {
        if (arena == null)
            return Optional.empty();
        return arena.getWorldObject(blockCoordinate);
    }

    @Override
    public boolean updateObjective(String objectiveName, int value) {
        boolean added = !objectivesMap.containsKey(objectiveName);
        objectivesMap.put(objectiveName, value);
        updateObjectivesDisplay();
        return added;
    }

    protected Map<String, Integer> getObjectivesMap() {
        return new HashMap<>(objectivesMap);
    }

    private void setupListeners() {
        eventListeners.clear();
        List<EventListener> gameObjListeners = new ArrayList<>();
        for(GameComponent gameComponent : gameComponentSet) {
            gameObjListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(gameComponent.getClass()).orElseThrow().getLogger(), gameComponent));
        }
        Collections.sort(gameObjListeners);
        eventListeners.addAll(gameObjListeners);

        List<EventListener> worldObjectListeners = new ArrayList<>();
        for (WorldObjectWrapper w : arena.getWorldObjectWrapperList()) {
            worldObjectListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(w.getWorldObject().getClass()).orElseThrow().getLogger(), w.getWorldObject()));
        }
        Collections.sort(worldObjectListeners);
        eventListeners.addAll(worldObjectListeners);

        List<EventListener> playerListeners = new ArrayList<>();
        for (Survivor s : survivorSet) {
            for (StatusEffect se : s.getStatusEffects()){
                playerListeners.addAll(getEventListeners(logger, se));
            }
            for (Perk p : s.getPerks()) {
                playerListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(p.getClass()).orElseThrow().getLogger(), p));
            }
        }
        if (killer != null) {
            for (StatusEffect se : killer.getStatusEffects()){
                playerListeners.addAll(getEventListeners(logger, se));
            }
            for (Perk p : killer.getPerks()) {
                playerListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(p.getClass()).orElseThrow().getLogger(), p));
            }
        }
        Collections.sort(playerListeners);
        eventListeners.addAll(playerListeners);

        itemEventListeners.clear();
        for (Item item : itemSet){
            itemEventListeners.addAll(getEventListeners(DeadByMoonlightAPI.getOwner(item.getClass()).orElseThrow().getLogger(), item));
        }
    }

    protected final boolean joinGame(dev.gyongyosi.dbm.main.game.player.Survivor survivor) {
        return survivorSet.add(survivor);
    }

    protected final boolean leaveGame(Survivor survivor) {
        boolean r = survivorSet.remove(survivor);
        if (getInProgress() && survivor.getState() != HealthStateEnum.DEAD && survivor.getState() != HealthStateEnum.ESCAPED) {
            survivorsQuit++;
            for (Survivor other : survivorSet){
                other.addPoints(PointCategoryEnum.SURVIVAL, 600, LanguageManager.getString("core.points.abandoned").orElse("<Text not found>"), true);
            }
            end(false);
        }
        return r;
    }

    protected final boolean joinGame(Killer killer) {
        if (getKiller().isPresent())
            return false;
        this.killer = killer;
        return true;
    }

    protected final boolean leaveGame(Killer killer) {
        if (!killer.equals(this.killer))
            return false;
        this.killer = null;
        if (getInProgress()) {
            for (Survivor survivor : new HashSet<>(survivorSet)){
                if (survivor.getState() != HealthStateEnum.DEAD && survivor.getState() != HealthStateEnum.ESCAPED)
                    survivor.escape();
            }
        }
        return true;
    }

    public void dropPallet(BlockCoordinate pallet, Survivor survivor) {
        if (killer == null)
            return;
        GetStunDistanceEvent event = new GetStunDistanceEvent(survivor);
        runEvent(event);
        if (pallet.distance(killer.getLocation()).doubleValue() <= event.getValue()) {
            survivor.stun(60, new ReasonBuilder().withBlock(pallet).build());
        }
        else if (killer.isInTerrorRadius(pallet)) {
            survivor.addPoints(PointCategoryEnum.BOLDNESS, 200, LanguageManager.getString("core.points.palletDrop").orElseThrow(), true);
        }
        killer.alert(new AlertReasonBuilder().withBlock(pallet).withPalletDrop().withDbmPlayer(survivor).build(), pallet.toPosition());
        runEvent(new PalletDropEvent(survivor));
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

    protected PlayArena getArena() {
        return arena;
    }

    public final void start(PlayArena playArena) {
        if (inProgress)
            throw new IllegalStateException("The Game has already started.");
        inProgress = true;
        arena = playArena;
        if (!arena.isFairWorldObjectGeneration()) {
            announce(LanguageManager.getString("core.arenaError.fairWorldObject").orElse("§eFair World Object placement was not successful with this configuration. More information can be found in the server log."));
        }

        DeadByMoonlightAPI.getGameComponents().stream()
                .map(gc -> (GameComponent) DeadByMoonlightAPI.instantiateObject(gc))
                .forEach(gameComponentSet::add);

        setupListeners();
        runEvent(new WorldInitEvent(this));

        var survSpawns = new ArrayList<>(arena.getSurvivorSpawnpoints());
        for (dev.gyongyosi.dbm.main.game.player.Survivor s : survivorSet) {
            s.teleport(survSpawns.remove(0).toPosition());
            setGameBaseInventory(s);
        }
        if (killer != null) {
            killer.teleport(arena.getKillerSpawnpoint().toPosition());
            setGameBaseInventory(killer);
        }
    }

    public final void end(boolean forceful) {
        if (inProgress) {
            // TODO
            arena.removeBlocks();
            arena = null;
            inProgress = false;
            toggleableList.stream().filter(Toggleable::isOn).forEach(Toggleable::off);
            toggleableList.clear();
        }
    }

    protected void addToggleable(Toggleable t) {
        toggleableList.add(t);
    }

    protected abstract void setGameBaseInventory(DbmPlayer dbmPlayer);
    public abstract void updateObjectivesDisplay();

    protected final Optional<Killer> getKillerImpl() {
        return Optional.ofNullable(killer);
    }

    protected final Set<Survivor> getSurvivorImpls() {
        return survivorSet;
    }
}
