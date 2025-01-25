package dev.gyongyosi.dbm.main.worldobject;

import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.event.player.both.CanInteractWithWorldObjectEvent;
import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetTotemProgressEvent;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.menu.Menu;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.menu.MenuProcess;
import dev.gyongyosi.dbm.api.game.menu.MenuSizeEnum;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.main.event.global.TotemPerkAddedEventImpl;
import dev.gyongyosi.dbm.main.event.global.TotemPerkRemovedEventImpl;
import dev.gyongyosi.dbm.main.event.player.both.modifiableevent.GetTotemProgressEventImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.main.language.WorldObjectLanguageTextEnum;

import java.util.*;

@SuppressWarnings("unused")
public class TotemImpl implements Totem {

    private static final int MAX_CLEANSE_PROGRESS = 56;
    private static final int MAX_SNUFF_PROGRESS = 4;

    private boolean cleansed = false;
    private List<Perk<PerkCore>> perks = new ArrayList<>();
    private String hexMaterial = null;
    private String boonMaterial = null;
    private Toggleable timer = null;
    private Menu cleanseMenu = null;
    private MenuProcess cleanseProcess = null;
    private Menu blessMenu = null;
    private MenuProcess blessProcess = null;
    private Menu snuffMenu = null;
    private MenuProcess snuffProcess = null;
    private MenuProcess activeProcess = null;
    private double progress = 0;

    private final List<UUID> auraIds = new ArrayList<>();

    @Inject
    private Trial trial;

    @Inject
    private WorldObject<Totem> worldObject;

    @Override
    public boolean isHex() {
        if (perks == null || perks.isEmpty()) return false;
        return perks.getFirst().getDbmPlayer() instanceof Killer;
    }

    @Override
    public boolean isBoon() {
        if (perks == null || perks.isEmpty()) return false;
        return perks.getFirst().getDbmPlayer() instanceof Survivor;
    }

    @Override
    public boolean isCleansed() {
        return cleansed;
    }

    @Override
    public List<Perk<PerkCore>> getPerks() {
        return Collections.unmodifiableList(perks);
    }

    @Override
    public void setPerks(List<Perk<PerkCore>> perks) {
        if (!perks.isEmpty() && perks.stream().allMatch(p -> p.getConfig().isBoonPerk() || p.getConfig().getHexTotemAmount() > 0) && !isCleansed()) {
            if (!this.perks.isEmpty())
                setDull();
            if (perks.stream().map(Perk::getConfig).anyMatch(PerkConfig::isBoonPerk))
                removeOtherBoonTotems(perks);
            this.perks = perks;
            this.perks.forEach(p -> {
                TotemPerkAddedEventImpl e = new TotemPerkAddedEventImpl(trial, p, worldObject);
                trial.runEvent(e);
            });
            if (perks.getFirst().getDbmPlayer() instanceof Survivor) {
                trial.getArena().setMaterial(worldObject.getBlockCoordinate(), boonMaterial);
                var players = new ArrayList<DbmPlayer>(trial.getSurvivors());
                trial.getKiller().ifPresent(players::add);
                trial.createSoundSource(SoundEffectTypeEnum.TOTEM_BLESS, players, worldObject.getBlockCoordinate().toPosition(), 0, 1, 0);
                trial.getSurvivors().stream().map(s -> worldObject.getAura().setVisibility(createReason(s))).forEach(o -> o.ifPresent(auraIds::add));
            } else if (perks.getFirst().getDbmPlayer() instanceof Killer) {
                trial.getArena().setMaterial(worldObject.getBlockCoordinate(), hexMaterial);
            } else throw new IllegalArgumentException("Owner of Perk is neither Survivor nor Killer.");
        } else throw new IllegalStateException("Perk cannot be set.");
    }

    private void removeOtherBoonTotems(List<Perk<PerkCore>> perks) {
        Map<Totem, List<Perk<PerkCore>>> perkMap = new HashMap<>();
        trial.getArena().getWorldObjectsOfType(Totem.class).stream()
                .map(WorldObject::getCore)
                .filter(t -> t.getPerks().stream().anyMatch(perks::contains))
                .forEach(Totem::setDull);
    }

    private AuraReason createReason(DbmPlayer dbmPlayer) {
        return new AuraReasonBuilder().setDbmPlayer(dbmPlayer).setVisibility(true).setWorldObject(worldObject).build();
    }

    @Override
    public void setDull() {
        perks.forEach(p -> {
            TotemPerkRemovedEventImpl e = new TotemPerkRemovedEventImpl(trial, p, worldObject);
            trial.runEvent(e);
            // TODO: Better notification of Perk removal
        });
        this.perks = List.of();
        trial.getArena().setMaterial(worldObject.getBlockCoordinate(), worldObject.getConfig().getMaterial());
        auraIds.forEach(worldObject.getAura()::removeVisibility);
        auraIds.clear();
    }

    @Override
    public boolean isInBoonRange(Position position) {
        return isBoon() && worldObject.getBlockCoordinate().distance(position).doubleValue() <= ((Number) worldObject.getGlobalConfigMap().get("boonRange")).doubleValue();
    }

    @EventHandler
    public void gameStarted(WorldInitEvent event) {
        hexMaterial = (String) worldObject.getConfig().get("hexMaterial");
        boonMaterial = (String) worldObject.getConfig().get("boonMaterial");
        timer = trial.createToggleableTimer(0, 5);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, this::onInteraction);
        cleanseMenu = worldObject.createMenu(MenuSizeEnum.ROW.getSize(), LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.TOTEM_CLEANSE_TITLE));
        cleanseProcess = worldObject.createMenuProcess(cleanseMenu);
        blessMenu = worldObject.createMenu(MenuSizeEnum.ROW.getSize(), LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.TOTEM_BLESS_TITLE));
        blessProcess = worldObject.createMenuProcess(blessMenu);
        snuffMenu = worldObject.createMenu(MenuSizeEnum.ROW.getSize(), LanguageManager.getInstance().getString(WorldObjectLanguageTextEnum.TOTEM_SNUFF_TITLE));
        snuffProcess = worldObject.createMenuProcess(snuffMenu);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void canInteract(CanInteractWithWorldObjectEvent e) {
        if (!worldObject.getInteractingPlayers().isEmpty() || isCleansed() ||
                (isBoon() && e.getDbmPlayer() instanceof Survivor) ||
                (!isBoon() && e.getDbmPlayer() instanceof Killer))
            e.setCancelled(true);
    }

    @Override
    public void startInteraction(DbmPlayer player, InteractionType type) {
        if (player instanceof Survivor s) {
            if (type == InteractionType.RIGHT_CLICK &&
                    s.getPerks().stream()
                            .map(Perk::getConfig)
                            .anyMatch(PerkConfig::isBoonPerk)) {
                s.getMenuManager().addProcess(blessProcess);
                activeProcess = blessProcess;
            } else {
                s.getMenuManager().addProcess(cleanseProcess);
                activeProcess = cleanseProcess;
            }
            s.setActivity("☠");
        } else if (player instanceof Killer k) {
            k.getMenuManager().addProcess(snuffProcess);
            activeProcess = snuffProcess;
        }
        timer.on();
    }

    @Override
    public void stopInteraction(DbmPlayer player) {
        timer.off();
        progress = 0;
        player.getMenuManager().removeProcess(activeProcess);
        if (activeProcess == cleanseProcess) {
            cleanseMenu.clear();
        } else if (activeProcess == blessProcess) {
            blessMenu.clear();
        } else if (activeProcess == snuffProcess) {
            snuffMenu.clear();
        }
        activeProcess = null;
        if (player instanceof Survivor s) {
            s.setActivity(null);
        }
    }

    private void onInteraction() {
        var player = worldObject.getInteractingPlayers().stream()
                .findFirst()
                .orElseThrow();

        int maxProgress;
        if (activeProcess == cleanseProcess || (activeProcess == blessProcess && !isHex())) {
            maxProgress = MAX_CLEANSE_PROGRESS;
        } else if (activeProcess == blessProcess && isHex()) {
            maxProgress = MAX_CLEANSE_PROGRESS * 2;
        } else {
            maxProgress = MAX_SNUFF_PROGRESS;
        }

        GetTotemProgressEventImpl e = getGetTotemSpeedEvent(player);
        player.getTrial().runEvent(e);

        progress += e.calculateResult();

        if (progress >= maxProgress) {
            onDone();
            worldObject.stopInteraction(player);
        } else {
            updateMenu(maxProgress);
        }
    }

    private GetTotemProgressEventImpl getGetTotemSpeedEvent(DbmPlayer player) {
        GetTotemProgressEvent.TotemActionTypeEnum actionType;
        if (activeProcess == cleanseProcess)
            actionType = GetTotemProgressEvent.TotemActionTypeEnum.CLEANSE;
        else if (activeProcess == blessProcess)
            actionType = GetTotemProgressEvent.TotemActionTypeEnum.BLESS;
        else if (activeProcess == snuffProcess)
            actionType = GetTotemProgressEvent.TotemActionTypeEnum.SNUFF;
        else
            throw new IllegalStateException("Unknown action type.");

        return new GetTotemProgressEventImpl(player, worldObject, actionType);
    }

    private void updateMenu(int maxProgress) {
        if (activeProcess == cleanseProcess) {
            updateCleanseMenu();
        } else if (activeProcess == blessProcess) {
            updateBlessMenu(maxProgress);
        } else if (activeProcess == snuffProcess) {
            updateSnuffMenu(maxProgress);
        }
    }

    private void updateCleanseMenu() {
        int skullSlot = Math.min(7, (int) Math.round(progress / 5.75));
        cleanseMenu.setMenuItem(7, new MenuItemImpl(MenuItemTypeEnum.OAK_PRESSURE_PLATE));
        for (int i = 0; i < skullSlot; i++) {
            cleanseMenu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.BONE));
        }
        cleanseMenu.setMenuItem(skullSlot, new MenuItemImpl(isHex() ? MenuItemTypeEnum.WITHER_SKELETON_SKULL : MenuItemTypeEnum.SKELETON_SKULL));
        if (skullSlot < 7 || cleanseMenu.getMenuItem(8).getMenuItemType() == MenuItemTypeEnum.WHITE_CONCRETE)
            cleanseMenu.setMenuItem(8, new MenuItemImpl(MenuItemTypeEnum.TNT));
        else
            cleanseMenu.setMenuItem(8, new MenuItemImpl(MenuItemTypeEnum.WHITE_CONCRETE));
    }

    private void updateBlessMenu(int maxProgress) {
        int skullSlot = (int) Math.round(Math.min((progress / maxProgress) * blessMenu.getSize(), 8d));
        for (int i = 0; i < skullSlot; i++) {
            blessMenu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.BONE));
        }
        blessMenu.setMenuItem(blessMenu.getSize() - 1, new MenuItemImpl(MenuItemTypeEnum.NETHER_STAR));
        blessMenu.setMenuItem(skullSlot, new MenuItemImpl(isHex() ? MenuItemTypeEnum.WITHER_SKELETON_SKULL : MenuItemTypeEnum.SKELETON_SKULL));
    }

    private void updateSnuffMenu(int maxProgress) {
        int skullSlot = (int) Math.round(Math.min((progress / maxProgress) * snuffMenu.getSize(), 8d));
        for (int i = 0; i < skullSlot; i++) {
            snuffMenu.setMenuItem(i, new MenuItemImpl(MenuItemTypeEnum.BONE));
        }
        snuffMenu.setMenuItem(blessMenu.getSize() - 1, new MenuItemImpl(MenuItemTypeEnum.PLAYER_HEAD));
        snuffMenu.setMenuItem(skullSlot, new MenuItemImpl(MenuItemTypeEnum.SKELETON_SKULL));
    }

    private void onDone() {
        if (activeProcess == cleanseProcess) {
            cleansed = true;
            worldObject.getInteractingPlayers().stream()
                    .findFirst()
                    .orElseThrow()
                    .addPoints(PointCategoryEnum.BOLDNESS, (isHex() ? 1500 : 1000), LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_CLEANSED), true);
            setDull();
            trial.getArena().setMaterial(worldObject.getBlockCoordinate(), "REDSTONE_WIRE");
        } else if (activeProcess == blessProcess) {
            if (isHex()) {
                worldObject.getInteractingPlayers().stream()
                        .findFirst()
                        .orElseThrow()
                        .addPoints(PointCategoryEnum.BOLDNESS, 1500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_BLESSING), true);
                setDull();
            }

            List<Perk<PerkCore>> boonPerks = new ArrayList<>();
            worldObject.getInteractingPlayers().stream()
                    .findFirst()
                    .orElseThrow()
                    .getPerks().stream()
                    .filter(p -> p.getConfig().isBoonPerk())
                    .forEach(boonPerks::add);

            this.setPerks(boonPerks);
        } else if (activeProcess == snuffProcess) {
            setDull();
            worldObject.getInteractingPlayers().stream()
                    .findFirst()
                    .orElseThrow()
                    .addPoints(PointCategoryEnum.DEVIOUSNESS, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_SNUFFED), true);

        }
    }
}
