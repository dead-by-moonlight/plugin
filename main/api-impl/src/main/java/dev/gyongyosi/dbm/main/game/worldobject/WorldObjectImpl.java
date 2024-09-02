package dev.gyongyosi.dbm.main.game.worldobject;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.menu.Menu;
import dev.gyongyosi.dbm.api.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.player.Killer;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.NestedLinkedHashMap;
import dev.gyongyosi.dbm.main.ComponentImpl;
import dev.gyongyosi.dbm.main.event.player.both.CanInteractWithWorldObjectEventImpl;
import dev.gyongyosi.dbm.main.event.player.both.WorldObjectInteractionStartedImpl;
import dev.gyongyosi.dbm.main.event.player.both.WorldObjectInteractionStoppedImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuProcessImpl;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class WorldObjectImpl<T extends WorldObjectCore> extends ComponentImpl implements WorldObject<T> {
    private final Set<DbmPlayer> interactingPlayers = new LinkedHashSet<>();
    private final T worldObjectCore;
    private final BlockCoordinate blockCoordinate;
    private final Map<String, Object> globalConfigs = new NestedLinkedHashMap();
    private final Map<String, Object> objectConfigs = new NestedLinkedHashMap();
    private Aura aura;


    public WorldObjectImpl(Class<T> clazz, BlockCoordinate blockCoordinate, Map<String, Object> globalConfigs, Map<String, Object> objectConfigs) {
        super(ApiHolder.getApi().getExtensionOf(clazz).orElseThrow(), ApiHolder.getApi().getConfigOfCore(clazz).orElseThrow());
        this.worldObjectCore = ReflectionHelper.instantiateCore(clazz);
        this.blockCoordinate = blockCoordinate;
        if (globalConfigs != null)
            this.globalConfigs.putAll(globalConfigs);
        if (objectConfigs != null)
            this.objectConfigs.putAll(objectConfigs);
    }

    @Override
    public Set<DbmPlayer> getInteractingPlayers() {
        return interactingPlayers;
    }

    @Override
    public T getCore() {
        return worldObjectCore;
    }

    @Override
    public WorldObjectConfig getConfig() {
        return (WorldObjectConfig) super.getConfig();
    }

    @Override
    public BlockCoordinate getBlockCoordinate() {
        return blockCoordinate;
    }

    @Override
    public Aura getAura() {
        return aura;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void startInteraction(DbmPlayer dbmPlayer, InteractionType type) {
        if (dbmPlayer instanceof Survivor s && !s.canInteract()) {
            return;
        }
        if (dbmPlayer instanceof Killer k && k.getCarrying().isPresent()) {
            return;
        }
        WorldObject<WorldObjectCore> thisWo = (WorldObject<WorldObjectCore>) this;
        CanInteractWithWorldObjectEventImpl e = new CanInteractWithWorldObjectEventImpl(dbmPlayer, thisWo, type);
        dbmPlayer.getTrial().runEvent(e);
        if (e.isCancelled())
            return;
        interactingPlayers.add(dbmPlayer);
        worldObjectCore.startInteraction(dbmPlayer, type);
        dbmPlayer.getTrial().runEvent(new WorldObjectInteractionStartedImpl(dbmPlayer, this, type));
    }

    @Override
    public void stopInteraction(DbmPlayer dbmPlayer) {
        interactingPlayers.remove(dbmPlayer);
        worldObjectCore.stopInteraction(dbmPlayer);
        dbmPlayer.getTrial().runEvent(new WorldObjectInteractionStoppedImpl(dbmPlayer, this));
    }

    @Override
    public Map<String, Object> getGlobalConfigMap() {
        NestedLinkedHashMap map = new NestedLinkedHashMap();
        map.putAll(globalConfigs);
        return map;
    }

    @Override
    public Map<String, Object> getObjectConfigMap() {
        NestedLinkedHashMap map = new NestedLinkedHashMap();
        map.putAll(objectConfigs);
        return map;
    }

    @Override
    public Menu createMenu(int size, String title) {
        return new MenuImpl(size, title);
    }

    @Override
    public MenuProcess createMenuProcess(Menu menu) {
        return new MenuProcessImpl(menu, this::stopInteraction);
    }

    public void setAura(Aura aura) {
        this.aura = aura;
    }
}
