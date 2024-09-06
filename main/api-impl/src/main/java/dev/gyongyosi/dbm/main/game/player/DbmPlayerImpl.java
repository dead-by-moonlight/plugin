package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.Aura;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.menu.MenuManager;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkCore;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffectCore;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuManagerImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkItemImpl;
import dev.gyongyosi.dbm.main.onboarding.advisor.DbmPlayerAdvisor;
import dev.gyongyosi.dbm.main.onboarding.advisor.DbmPlayerAdvisorCreator;
import dev.gyongyosi.dbm.main.reflect.ReflectionHelper;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class DbmPlayerImpl implements DbmPlayer {

    private static final int MAX_PERKS = 4;
    private static final long JUMP_COOLDOWN = 10;
    private static final HashMap<UUID, List<Class<? extends PerkCore>>> selectedPerks = new HashMap<>();
    protected final Logger logger;
    private final Set<StatusEffect<StatusEffectCore>> statusEffects = new HashSet<>();
    protected final Set<Perk<PerkCore>> perks = new HashSet<>();
    private final UUID uuid;
    private final Trial trial;
    private Aura aura;
    private final PointManager pointManager;
    protected final DbmPlayerAdvisor advisor;
    private boolean ready = false;
    private Toggleable jumpTimer;
    private MenuManagerImpl menuManagerImpl;

    protected DbmPlayerImpl(Logger logger, UUID uuid, Trial trial, boolean advisorEnabled) {
        this.logger = Objects.requireNonNull(logger);
        this.uuid = Objects.requireNonNull(uuid);
        this.trial = Objects.requireNonNull(trial);
        this.pointManager = new PointManager(this);
        pointManager.init();
        this.jumpTimer = trial.createToggleable(DbmPlayerImpl.JUMP_COOLDOWN);
        loadSavedPerks();
        advisor = DbmPlayerAdvisorCreator.createDbmPlayerAdvisor(this, advisorEnabled);
    }

    @Override
    public void addPoints(PointCategoryEnum pointCategory, double amount, String reason, boolean instantlySay) {
        pointManager.addPoints(pointCategory, amount, reason, instantlySay);
    }

    public static void removeSavedPerks(UUID uuid) {
        selectedPerks.remove(uuid);
    }

    public <T extends PerkCore> PerkImpl<T> createPerk(Class<T> perkClass) {
        var perk = new PerkImpl<>(perkClass);
        perk.setPerkItem(new PerkItemImpl(perk.getDisplayName()));
        return perk;
    }

    protected void loadSavedPerks() {
        if (selectedPerks.containsKey(uuid)) {
            for (var clazz : selectedPerks.get(uuid)) {
                var perk = ReflectionHelper.createPerk(clazz);
                var playerType = DbmPlayerTypeEnum.getByObject(this).orElseThrow();
                if (perk.getConfig().getPlayerTypes().contains(playerType)) {
                    addPerk((Perk<PerkCore>) perk);
                }
            }
        }
    }

    public void addPerk(Perk<PerkCore> perk) {
        var p = perks.stream().filter(x -> x.getConfig().equals(perk.getConfig())).findFirst();
        if (p.isPresent()) {
            perks.remove(p.get());
        } else if (perks.size() < MAX_PERKS) {
            perks.add(perk);
        }
        try {
            updatePerkItems();
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to update Perk items.", e);
            sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        List<Class<? extends PerkCore>> list = new ArrayList<>();
        perks.stream().map(Perk::getCore).map(PerkCore::getClass).forEach(list::add);
        selectedPerks.put(uuid, list);
    }

    protected abstract void updatePerkItems() throws ImplementationException;

    public void cleanUp() {
        pointManager.init();
        this.jumpTimer = trial.createToggleable(DbmPlayerImpl.JUMP_COOLDOWN);
        statusEffects.clear();
    }

    public void setAura(Aura aura) {
        this.aura = aura;
    }

    public boolean getReady() {
        return ready;
    }

    public void setReady(boolean ready) {
        this.ready = ready;
        ((TrialImpl) getTrial()).readyChanged();
    }

    public Toggleable getJumpTimer() {
        return jumpTimer;
    }

    public abstract void updateBars();

    protected void setMenuManager(MenuManagerImpl menuManagerImpl) {
        if (this.menuManagerImpl != null)
            throw new IllegalStateException("There is already a MenuManager set.");
        this.menuManagerImpl = menuManagerImpl;
    }

    public final Logger getLogger() {
        return logger;
    }

    @Override
    public final Trial getTrial() {
        return trial;
    }

    @Override
    public final Aura getAura() {
        return aura;
    }

    @Override
    public final Set<Perk<PerkCore>> getPerks() {
        return new HashSet<>(perks);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <T extends PerkCore> Optional<Perk<T>> getPerkOfType(Class<T> perkClass) {
        for (var perk : perks) {
            if (perkClass.isAssignableFrom(perk.getCore().getClass())) {
                return Optional.of((Perk<T>) perk);
            }
        }
        return Optional.empty();
    }

    @Override
    public final UUID getId() {
        return uuid;
    }

    public final void addStatusEffect(StatusEffect<StatusEffectCore> effect) {
        statusEffects.add(effect);
    }

    @Override
    public final Set<StatusEffect<StatusEffectCore>> getStatusEffects() {
        return new HashSet<>(statusEffects);
    }

    @Override
    @SuppressWarnings("unchecked")
    public final <T extends StatusEffectCore> Optional<StatusEffect<T>> getStatusEffectOfType(Class<T> statusEffectClass) {
        for (var effect : statusEffects) {
            if (statusEffectClass.isAssignableFrom(effect.getCore().getClass())) {
                return Optional.of((StatusEffect<T>) effect);
            }
        }
        return Optional.empty();
    }

    @Override
    public final MenuManager getMenuManager() {
        return menuManagerImpl;
    }

    @Override
    public final void sendMessage(Message... messages) {
        try {
            sendMsg(messages);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to send a player a message.", e);
        }
    }

    protected abstract void sendMsg(Message... messages) throws ImplementationException;

    @Override
    public final void sendTitle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) {
        try {
            sendTle(title, subtitle, fadeIn, stay, fadeOut);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to send a player a title.", e);
        }
    }

    protected abstract void sendTle(Message title, Message subtitle, int fadeIn, int stay, int fadeOut) throws ImplementationException;

    public List<Double> getPoints() {
        return pointManager.getPoints();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DbmPlayerImpl dbmPlayerImpl)) return false;
        return uuid.equals(dbmPlayerImpl.uuid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}
