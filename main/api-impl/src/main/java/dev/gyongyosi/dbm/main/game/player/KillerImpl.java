package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.AlertReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.event.player.killer.KillerAboutToHitEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.KillerAlertEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.KillerHangEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.KillerHitEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetKillerTerrorRadiusEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetMissedAttackCooldownEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetSuccessfulAttackCooldownEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.ProtectionHitEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class KillerImpl extends DbmPlayerImpl implements Killer {
    private SurvivorImpl carryingSurvivorImpl;
    private Toggleable basicAttackTimer;
    private Toggleable lungeAttackTimer;
    private final Map<Hook, UUID> hookAuras = new HashMap<>();
    protected final Map<Toggleable, Integer> alertMap = new HashMap<>();
    private boolean lungeSuccessful = false;

    protected KillerImpl(Logger logger, UUID uuid, Trial trial, boolean advisorEnabled) {
        super(logger, uuid, trial, advisorEnabled);
    }

    @Override
    public boolean isInTerrorRadius(BlockCoordinate blockCoordinate) {
        GetKillerTerrorRadiusEventImpl event = new GetKillerTerrorRadiusEventImpl(this);
        getTrial().runEvent(event);
        Position blockPos = blockCoordinate.toPosition();
        return (blockPos.distance(getLocation()) <= event.calculateResult());
    }

    @Override
    public boolean isInTerrorRadius(Position position) {
        GetKillerTerrorRadiusEventImpl event = new GetKillerTerrorRadiusEventImpl(this);
        getTrial().runEvent(event);
        return (position.distance(getLocation()) <= event.calculateResult());
    }

    @Override
    public boolean isInTerrorRadius(Survivor survivor) {
        GetKillerTerrorRadiusEventImpl event = new GetKillerTerrorRadiusEventImpl(survivor);
        getTrial().runEvent(event);
        return (survivor.getLocation().distance(getLocation()) <= event.calculateResult());
    }

    public boolean isAttackCooldown() {
        return basicAttackTimer != null && basicAttackTimer.isOn();
    }

    public boolean isLunging() {
        return lungeAttackTimer != null && lungeAttackTimer.isOn();
    }

    public void startLunge() {
        if (!isLunging() && !isAttackCooldown() && carryingSurvivorImpl == null) {
            if (lungeAttackTimer == null) {
                lungeAttackTimer = getTrial().createToggleable(20);
                lungeAttackTimer.addRunnable(ToggleableEventTypeEnum.OFF, this::stopLunge);
            }
            lungeAttackTimer.on();
            try {
                setLunging(true);
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while setting lunge status.", e);
            }
        }
    }

    private void stopLunge() {
        try {
            setLunging(false);
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while setting lunge status.", e);
        } finally {
            if (!lungeSuccessful)
                missedAttack(AttackTypeEnum.LUNGE);
            lungeSuccessful = false;
        }
    }

    protected abstract void setLunging(boolean value) throws ImplementationException;

    @Override
    public void attack(Survivor survivor) {
        AttackTypeEnum attackType = isLunging() ? AttackTypeEnum.LUNGE : AttackTypeEnum.QUICK;
        if (attackType == AttackTypeEnum.LUNGE)
            advisor.usedLungeAttack();
        KillerAboutToHitEventImpl event = new KillerAboutToHitEventImpl(this, survivor, attackType);
        getTrial().runEvent(event);
        if (event.isCancelled()) {
            missedAttack(attackType);
            return;
        }
        survivor.damage();
        if (isLunging())
            lungeSuccessful = true;
        GetSuccessfulAttackCooldownEventImpl event2 = new GetSuccessfulAttackCooldownEventImpl(this, survivor, attackType);
        getTrial().runEvent(event2);
        if (!event2.isCancelled()) {
            int result = (int) Math.round(event2.calculateResult());
            if (result > 0) {
                basicAttackTimer = createMissedAttackToggleable(result);
                basicAttackTimer.on();
                try {
                    showAttackEffect(result);
                } catch (ImplementationException e) {
                    logger.log(Level.WARNING, "There was an error while trying to show attack effect to the Killer.", e);
                    sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
                }
            }
        }
        addPoints(PointCategoryEnum.BRUTALITY, 300, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HIT), true);
        // Protected Survivors check
        Set<Survivor> protectedSurvs = new LinkedHashSet<>();
        for (var s : getTrial().getSurvivors().stream().filter(s -> s.getHealth().getState().isInGame()).toList()) {
            if ((!s.equals(survivor) && s.getLocation().distance(getLocation()) <= 10 && (s.getHealth().getState() == HealthStateEnum.INJURED || s.getHealth().getState() == HealthStateEnum.DEEP_WOUND)) || getCarrying().isPresent()) {
                protectedSurvs.add(s);
                break;
            }
        }
        if (!protectedSurvs.isEmpty()) {
            ProtectionHitEventImpl event3 = new ProtectionHitEventImpl(survivor, protectedSurvs);
            getTrial().runEvent(event3);
            if (!event3.isCancelled())
                survivor.addPoints(PointCategoryEnum.ALTRUISM, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_PROTECTION), true);
        }
        KillerHitEventImpl event3 = new KillerHitEventImpl(this, survivor, attackType);
        getTrial().runEvent(event3);
        if (lungeAttackTimer != null)
            lungeAttackTimer.off();
        if (attackType == AttackTypeEnum.QUICK)
            advisor.successfulQuickAttack();
    }

    @Override
    public Optional<Survivor> getCarrying() {
        return Optional.ofNullable(carryingSurvivorImpl);
    }

    @Override
    public void alert(AlertReason reason, Position position) {
        KillerAlertEventImpl event = new KillerAlertEventImpl(this, reason);
        getTrial().runEvent(event);
        if (!event.isCancelled())
            showAlertEffect(position);
    }

    public void missedAttack(AttackTypeEnum attackType) {
        if (attackType == AttackTypeEnum.QUICK)
            advisor.missedQuickAttack();
        GetMissedAttackCooldownEventImpl event = new GetMissedAttackCooldownEventImpl(this, attackType);
        getTrial().runEvent(event);
        if (!event.isCancelled()) {
            basicAttackTimer = createMissedAttackToggleable(Math.round(event.calculateResult()));
            basicAttackTimer.on();
            try {
                showAttackEffect((int) Math.round(event.calculateResult()));
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to show missed attack effect to the Killer.", e);
                sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }
        }
    }

    public void stun(int duration) {
        if (duration <= 0)
            return;
        basicAttackTimer = createMissedAttackToggleable(duration);
        basicAttackTimer.on();
        getMenuManager().removeAllProcesses();
        try {
            showStunEffect(duration);
            if (getCarrying().isPresent()) {
                stunRemovePassenger();
                clearHookAuras();
            }
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to remove survivor from the Killer or while showing stun effects to the Killer.", e);
            sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
    }

    protected abstract void stunRemovePassenger() throws ImplementationException;

    public void pickup(SurvivorImpl s) {
        if (getCarrying().isEmpty() && !isAttackCooldown()) {
            try {
                s.getMenuManager().removeAllProcesses();
                setSurvivorOnKiller(s);
                carryingSurvivorImpl = s;
                ((HealthImpl) s.getHealth()).setOnKiller();
                var reason = new AuraReasonBuilder().setDbmPlayer(this).setVisibility(true).build();
                for (Hook h : getTrial().getArena().getHookList()) {
                    if (h.isFree()) {
                        var id = h.getAura().setVisibility(reason);
                        id.ifPresent(uuid -> hookAuras.put(h, uuid));
                    }
                }
                if (isLunging()) {
                    lungeSuccessful = true; // No missed attack cooldown on Survivor pick up right click
                    lungeAttackTimer.off();
                }
                sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.KILLER_TIP_PICKED));

            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to pick up a Survivor.", e);
                sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }
        } else if (getCarrying().isPresent()) {
            sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.KILLER_ALREADYCARRYING));
        } else if (isAttackCooldown()) {
            sendMessage(LanguageManager.getInstance().getString(LanguageTextEnum.KILLER_ATTACK_COOLDOWN));
        }
    }

    public void hang(Hook h) {
        if (carryingSurvivorImpl == null)
            throw new IllegalStateException("You cannot hook Survivors if you are not carrying one.");
        if (h == null)
            throw new IllegalStateException("Hook cannot be null.");
        var carrying = carryingSurvivorImpl;
        removeCarryingSurvivor();
        try {
            dropSurvivor();
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while trying to drop Survivor from the Killer.", e);
            sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }
        addPoints(PointCategoryEnum.SACRIFICE, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_HOOKED), true);
        if (getTrial().isEndgame())
            addPoints(PointCategoryEnum.SACRIFICE, 250, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_LATEHOOK), true);
        getTrial().runEvent(new KillerHangEventImpl(this, carrying, h));
        carrying.getHealth().setOnHook(h);
        if (getTrial().getInProgress()) {
            clearHookAuras();
        }
        removeCarryingSurvivor();
    }

    private void clearHookAuras() {
        getTrial().getArena().getHookList().stream().filter(hookAuras::containsKey).forEach(
                h -> h.getAura().removeVisibility(hookAuras.get(h))
        );
    }

    protected abstract void showStunEffect(int duration) throws ImplementationException;

    private void showAlertEffect(Position position) {
        var timer = getTrial().createToggleableTimer(0, 5);
        alertMap.put(timer, 0);
        timer.addRunnable(ToggleableEventTypeEnum.TICK, () -> {
            try {
                alertEffectTick(timer, position);
            } catch (ImplementationException e) {
                logger.log(Level.WARNING, "There was an error while trying to show the Killer the Alert effect.", e);
                sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
            }

        });
        var sound = getTrial().createSoundSource(SoundEffectTypeEnum.KILLER_ALERT, List.of(this), position, 1, 1, 0);
        sound.on();
    }

    protected abstract void alertEffectTick(Toggleable toggleable, Position position) throws ImplementationException;

    protected Toggleable createMissedAttackToggleable(long duration) {
        return getTrial().createToggleable(duration);
    }

    protected abstract void showAttackEffect(int duration) throws ImplementationException;

    protected abstract void setSurvivorOnKiller(SurvivorImpl survivorImpl) throws ImplementationException;

    protected abstract void dropSurvivor() throws ImplementationException;

    public void removeCarryingSurvivor() {
        carryingSurvivorImpl = null;
    }

    @Override
    public void cleanUp() {
        super.cleanUp();
        basicAttackTimer = null;
        lungeAttackTimer = null;
        lungeSuccessful = false;
        carryingSurvivorImpl = null;
        hookAuras.clear();
        alertMap.clear();
    }
}
