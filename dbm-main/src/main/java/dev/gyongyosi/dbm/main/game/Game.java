package dev.gyongyosi.dbm.main.game;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.game.GameComponent;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.player.StatusEffect;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.SurvivorStateEnum;
import dev.gyongyosi.dbm.main.event.EventListener;

import java.lang.reflect.Method;
import java.util.*;
import java.util.logging.Logger;

public abstract class Game implements dev.gyongyosi.dbm.api.interfaces.game.Game {
    private final Logger logger;
    private final Map<String, Object> arenaConfiguration;
    protected PlayArena arena;
    private boolean inProgress = false;
    private Killer killer;
    private final BlockCoordinate lobbyCoordinate;
    private final int maxPlayerAmount;
    private final Set<GameComponent> gameComponentSet = new HashSet<>();
    private final Set<Survivor> survivorSet = new HashSet<>();
    private final Set<Item> itemSet = new HashSet<>();
    private final Set<Event> runningEvents = new HashSet<>();
    private final List<EventListener> eventListeners = new ArrayList<>();
    private final List<EventListener> itemEventListeners = new ArrayList<>();
    private final List<SurvivorStateEnum> interactableStates = List.of(SurvivorStateEnum.HEALTHY, SurvivorStateEnum.INJURED);
    private int survivorsQuit = 0;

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
    public Set<Survivor> getSurvivors() {
        return new HashSet<>(survivorSet);
    }

    @Override
    public Optional<Killer> getKiller() {
        return Optional.ofNullable(killer);
    }

    private void setupListeners() {
        eventListeners.clear();
        List<EventListener> gameObjListeners = new ArrayList<>();
        for(GameComponent gameComponent : gameComponentSet) {
            gameObjListeners.addAll(getEventListeners(gameComponent));
        }
        Collections.sort(gameObjListeners);
        eventListeners.addAll(gameObjListeners);
        List<EventListener> playerListeners = new ArrayList<>();
        for (Survivor s : survivorSet) {
            for (StatusEffect se : s.getStatusEffects()){
                playerListeners.addAll(getEventListeners(se));
            }
            for (Perk p : s.getPerks()) {
                playerListeners.addAll(getEventListeners(p));
            }
        }
        if (killer != null) {
            for (StatusEffect se : killer.getStatusEffects()){
                playerListeners.addAll(getEventListeners(se));
            }
            for (Perk p : killer.getPerks()) {
                playerListeners.addAll(getEventListeners(p));
            }
        }
        Collections.sort(playerListeners);
        eventListeners.addAll(playerListeners);

        itemEventListeners.clear();
        for (Item item : itemSet){
            itemEventListeners.addAll(getEventListeners(item));
        }
    }

    protected final boolean joinGame(Survivor survivor) {
        return survivorSet.add(survivor);
    }

    protected final boolean leaveGame(Survivor survivor) {
        boolean r = survivorSet.remove(survivor);
        if (getInProgress() && survivor.getState() != SurvivorStateEnum.DEAD && survivor.getState() != SurvivorStateEnum.ESCAPED) {
            survivorsQuit++;
            for (Survivor other : getSurvivors()){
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
            for (Survivor survivor : getSurvivors()){
                if (survivor.getState() != SurvivorStateEnum.DEAD && survivor.getState() != SurvivorStateEnum.ESCAPED)
                    survivor.escape();
            }
        }
        return true;
    }

    private List<EventListener> getEventListeners(Object o) {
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
                        listeners.add(new EventListener(event, o, method));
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
        inProgress = true;
        arena = playArena;
        if (!arena.isFairWorldObjectGeneration()) {
            announce(LanguageManager.getString("core.arenaError.fairWorldObject").orElse("§eFair World Object placement was not successful with this configuration. More information can be found in the server log."));
        }
    }

    public final void end(boolean forceful) {
        if (inProgress) {
            // TODO
            arena.removeBlocks();
            arena = null;
            inProgress = false;
        }
    }
}
