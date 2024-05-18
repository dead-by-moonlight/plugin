package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.SkillCheck;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.Health;
import dev.gyongyosi.dbm.api.interfaces.game.player.Killer;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.BlockCoordinate;
import dev.gyongyosi.dbm.api.util.EscapeMethodEnum;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.reason.Reason;
import dev.gyongyosi.dbm.main.event.player.survivor.CanBeHealedEventImplImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.StunnedKillerEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SurvivorDamagedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetScratchMarkDurationEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDurationEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.SkillCheckImpl;

import java.util.*;
import java.util.logging.Logger;

public abstract class SurvivorImpl extends DbmPlayerImpl implements Survivor {

    /**
     * Determines how much distance is needed for interacting with the Generators and the Chests.
     */
    public static final double INTERACT_DISTANCE = 1.4;
    private HealthImpl healthImpl;
    private Item<ItemCore> item;

    private BlockCoordinate vaultedBlock;
    private int vaultedCount = 0;
    private int scratchMarkDuration = -1;

    private final Set<Survivor> metWith = new HashSet<>();

    private SkillCheckImpl skillCheckImpl;

    protected SurvivorImpl(Logger logger, UUID uuid, Game game) {
        super(logger, uuid, game);
    }

    protected void setHealth(HealthImpl healthImpl) {
        this.healthImpl = healthImpl;
    }

    @Override
    public final Optional<Item<ItemCore>> getItem() {
        return Optional.ofNullable(item);
    }

    @Override
    public void damage() {
        SurvivorDamagedEventImpl event = new SurvivorDamagedEventImpl(this);
        getGame().runEvent(event);
        if (event.isCancelled())
            return;
        healthImpl.damage();
        getMenuManager().removeAllProcesses();
    }

    @Override
    public void escape(EscapeMethodEnum method) {
        healthImpl.setEscaped(method);
    }

    @Override
    public boolean canInteract() {
        return (EnumSet.of(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED).contains(healthImpl.getState()) && ((isItemInHands() && item.isUsable()) || !isItemInHands()) && !healthImpl.getHealManager().isBeingHealed());
    }

    @Override
    public final Optional<SkillCheck> getSkillCheck() {
        return Optional.ofNullable(skillCheckImpl);
    }

    public final void clickSkillCheck() {
        if (skillCheckImpl == null)
            throw new IllegalStateException("SkillCheck is null");
        skillCheckImpl.end(true);
        skillCheckImpl = null;
    }

    public final void resetSkillCheck() {
        skillCheckImpl = null;
    }

    @Override
    public void showSkillCheck(SkillCheck skillCheck) {
        this.skillCheckImpl = (SkillCheckImpl) skillCheck;
    }

    protected abstract boolean isHoldingItem() throws ImplementationException;

    public void startHeal(SurvivorImpl healed) {
        if (canInteract() && healed.canBeHealedBy(this)) {
            healed.healthImpl.getHealManager().addSurvivor(this);
        }
    }

    /**
     * Checks if the Survivor is in such a Health state that can be improved. (healed)
     *
     * @return True if:
     * <ul>
     *     <li>one of the following conditions are true:
     *     <ul>
     *         <li>Survivor is Injured, Downed, or Hooked</li>
     *         <li>Survivor is on the Killer and the healer is the Survivor themselves</li>
     *     </ul>
     *     </li>
     *     <li>and the CanBeHealedEvent is not cancelled</li>
     * </ul>
     */
    private boolean canBeHealedBy(SurvivorImpl healer) {
        if (healer == null)
            throw new IllegalStateException("Healer cannot be null");
        if (EnumSet.of(HealthStateEnum.INJURED, HealthStateEnum.DOWNED, HealthStateEnum.ON_HOOK).contains(healthImpl.getState())
                || (healthImpl.getState() == HealthStateEnum.ON_KILLER && healer == this)) {
            CanBeHealedEventImplImpl event = new CanBeHealedEventImplImpl(this, healer);
            getGame().runEvent(event);
            return !event.isCancelled();
        }
        return false;
    }

    /**
     * Stuns the Killer
     *
     * @param duration   The duration in ticks. <code>GetStunDurationEvent</code> and <code>StunnedKillerEvent</code> gets called here.
     * @param stunReason The reason for the stun.
     */
    public void stun(int duration, Reason stunReason) {
        GetStunDurationEventImpl event = new GetStunDurationEventImpl(this, duration);
        getGame().runEvent(event);
        int amount = (int) Math.round(event.calculateResult());
        Optional<Killer> k = getGame().getKiller();
        if (amount > 0 && k.isPresent()) {
            if (k.get().getCarrying().isPresent())
                addPoints(PointCategoryEnum.BOLDNESS, 1250, LanguageManager.getString(LanguageTextEnum.POINTS_KILLERGRASP), true);
            else
                addPoints(PointCategoryEnum.BOLDNESS, 1000, LanguageManager.getString(LanguageTextEnum.POINTS_KILLERSTUN), true);
            ((KillerImpl) k.get()).stun(amount);
            StunnedKillerEventImpl event2 = new StunnedKillerEventImpl(this, amount, stunReason);
            getGame().runEvent(event2);
        }
    }

    public void stopHealers() {
        if (healthImpl.getState() != HealthStateEnum.ON_KILLER) {
            healthImpl.getHealManager().kickHealers();
        }
    }

    public void vaultBlock(BlockCoordinate block, boolean shouldBlock) {
        if (block.equals(vaultedBlock))
            vaultedCount++;
        else {
            vaultedBlock = block;
            vaultedCount = 1;
        }
        if (vaultedCount >= 3 && shouldBlock) {
            getGame().blockVault(block, 240);
        }
    }

    public void setIsSprinting(boolean isSprinting) {
        if (!isSprinting)
            scratchMarkDuration = -1;
    }

    public int getScratchMarkDuration() {
        if (scratchMarkDuration == -1) {
            GetScratchMarkDurationEventImpl event = new GetScratchMarkDurationEventImpl(this);
            getGame().runEvent(event);
            scratchMarkDuration = event.isCancelled() ? 0 : (int) Math.max(Math.round(event.calculateResult()), 0);
        }
        return scratchMarkDuration;
    }

    @Override
    public Health getHealth() {
        return healthImpl;
    }

    public void addMetWith(SurvivorImpl other) {
        if (!metWith.contains(other)) {
            metWith.add(other);
            addPoints(PointCategoryEnum.ALTRUISM, 200, LanguageManager.getString(LanguageTextEnum.POINTS_REUNITED), true);
        }
    }

    public boolean hasNotMetWithEveryone() {
        return !metWith.containsAll(getGame().getSurvivors());
    }

    @Override
    public String toString() {
        return "Survivor{" + getDisplayName() + "}";
    }


}
