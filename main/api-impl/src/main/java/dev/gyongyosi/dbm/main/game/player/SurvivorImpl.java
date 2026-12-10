package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.Trial;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.EscapeReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.Reason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.main.event.player.survivor.CanBeHealedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SprintChangeEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.StunnedKillerEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SurvivorAboutToBeDamagedEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetScratchMarkDurationEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDurationEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.message.ErrorMessageEnum;
import dev.gyongyosi.dbm.main.game.ItemImpl;
import dev.gyongyosi.dbm.main.game.SkillCheckImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class SurvivorImpl extends DbmPlayerImpl implements Survivor {

    /**
     * Determines how much distance is needed for interacting with the Generators and the Chests.
     */
    public static final double INTERACT_DISTANCE = 1.4;
    private boolean sprinting = false;
    private HealthImpl healthImpl;
    protected Item<ItemCore> item;

    private BlockCoordinate vaultedBlock;
    private int vaultedCount = 0;
    private int scratchMarkDuration = -1;

    private final Set<Survivor> metWith = new HashSet<>();

    private SkillCheckImpl skillCheckImpl;

    private String activity;

    protected SurvivorImpl(Logger logger, UUID uuid, Trial trial, boolean advisorEnabled) {
        super(logger, uuid, trial, advisorEnabled);
    }

    protected void setHealth(HealthImpl healthImpl) {
        this.healthImpl = healthImpl;
    }

    @Override
    public void cleanUp() {
        super.cleanUp();
        if (item instanceof ItemImpl<?> heldItem) {
            heldItem.setHolder(null);
        }
        item = null;
        resetSkillCheck();
        sprinting = false;
        scratchMarkDuration = -1;
        vaultedBlock = null;
        vaultedCount = 0;
        metWith.clear();
        activity = null;
    }

    @Override
    public boolean isSprinting() {
        return sprinting;
    }

    public void setSprinting(boolean sprinting) {
        if (this.sprinting != sprinting) {
            getTrial().runEvent(new SprintChangeEventImpl(this, sprinting));
        }
        this.sprinting = sprinting;
        if (!sprinting)
            scratchMarkDuration = -1;
    }

    @Override
    public final Optional<Item<ItemCore>> getItem() {
        return Optional.ofNullable(item);
    }

    @Override
    public void setItem(Item<ItemCore> item) {
        var oldItem = this.item;
        this.item = item;
        try {
            setItemInInventory();
        } catch (ImplementationException e) {
            logger.log(Level.WARNING, "There was an error while setting the Item in the Player's Inventory.", e);
            sendMessage(ErrorMessageEnum.BUKKIT_SIDE_ERROR.getMessage());
        }

        var itemImpl = (ItemImpl<ItemCore>) this.item;
        itemImpl.setHolder(this);
        if (oldItem != null) {
            var oldItemImpl = (ItemImpl<ItemCore>) oldItem;
            oldItemImpl.setHolder(null);
        }
    }

    public abstract void setItemInInventory() throws ImplementationException;

    @Override
    public void damage() {
        SurvivorAboutToBeDamagedEventImpl event = new SurvivorAboutToBeDamagedEventImpl(this);
        getTrial().runEvent(event);
        if (event.isCancelled())
            return;
        healthImpl.damage();
        getMenuManager().removeAllProcesses();
    }

    @Override
    public void escape(EscapeReasonEnum method) {
        healthImpl.setEscaped(method);
    }

    @Override
    public boolean canInteract() {
        return (EnumSet.of(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND).contains(healthImpl.getState()) && ((isItemInHands() && item.isUsable()) || !isItemInHands()) && !healthImpl.getHealManager().isBeingHealed());
    }

    @Override
    public final Optional<SkillCheck> getSkillCheck() {
        return Optional.ofNullable(skillCheckImpl);
    }

    public final void resetSkillCheck() {
        skillCheckImpl = null;
    }

    @Override
    public void showSkillCheck(SkillCheck skillCheck) {
        this.skillCheckImpl = (SkillCheckImpl) skillCheck;
    }

    @Override
    public void startHeal(Survivor other) {
        var otherImpl = (SurvivorImpl) other;
        if (canInteract() && otherImpl.canBeHealedBy(this)) {
            otherImpl.healthImpl.getHealManager().addSurvivor(this);
        } else if (other == this && (healthImpl.getState() == HealthStateEnum.ON_HOOK || healthImpl.getState() == HealthStateEnum.ON_KILLER || healthImpl.getState() == HealthStateEnum.DYING || healthImpl.getState() == HealthStateEnum.DEEP_WOUND)) {
            healthImpl.getHealManager().addSurvivor(this);
        }
    }

    @Override
    public void stopHeal(Survivor other) {
        var otherImpl = (SurvivorImpl) other;
        otherImpl.healthImpl.getHealManager().removeSurvivor(this);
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
        if (EnumSet.of(HealthStateEnum.INJURED, HealthStateEnum.DYING, HealthStateEnum.ON_HOOK).contains(healthImpl.getState())
                || (healthImpl.getState() == HealthStateEnum.ON_KILLER && healer == this)) {
            CanBeHealedEventImpl event = new CanBeHealedEventImpl(this, healer);
            getTrial().runEvent(event);
            return !event.isCancelled();
        }
        return false;
    }

    public void stun(int duration, Reason stunReason) {
        GetStunDurationEventImpl event = new GetStunDurationEventImpl(this, duration);
        getTrial().runEvent(event);
        int amount = (int) Math.round(event.calculateResult());

        Optional<Killer> optK = getTrial().getKiller();
        if (amount > 0 && optK.isPresent()) {
            var killer = optK.get();
            var optC = killer.getCarrying();
            boolean carryingRescued = false;
            if (optC.isPresent()) {
                var carrying = optC.get();
                var playerReason = stunReason.getDbmPlayer();
                if (playerReason.isPresent()) {
                    carryingRescued = true;
                    var stunner = playerReason.get();
                    if (stunner instanceof Survivor s && !s.equals(carrying)) {
                        addPoints(PointCategoryEnum.BOLDNESS, 1250, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_KILLERGRASP), true);
                    }
                }
            } else
                addPoints(PointCategoryEnum.BOLDNESS, 1000, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_KILLERSTUN), true);
            ((KillerImpl) optK.get()).stun(amount);
            StunnedKillerEventImpl event2 = new StunnedKillerEventImpl(this, amount, stunReason, carryingRescued);
            getTrial().runEvent(event2);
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
            getTrial().blockVault(block, 240);
        }
    }

    @Override
    public void calculateScratchMarkDuration() {
        GetScratchMarkDurationEventImpl event = new GetScratchMarkDurationEventImpl(this);
        getTrial().runEvent(event);
        scratchMarkDuration = event.isCancelled() ? 0 : (int) Math.max(Math.round(event.calculateResult()), 0);
    }

    @Override
    public void setActivity(String activity) {
        if (this.activity == null || !this.activity.equals(activity)) {
            this.activity = activity;
            getTrial().updateObjectives();
        }
    }

    public String getActivity() {
        return activity;
    }

    public int getScratchMarkDuration() {
        if (scratchMarkDuration == -1) {
            calculateScratchMarkDuration();
        }
        return scratchMarkDuration;
    }

    public void missedSkillCheck() {
        advisor.missedSkillCheck();
    }

    public void successfulSkillCheck() {
        advisor.successfulSkillCheck();
    }

    @Override
    public Health getHealth() {
        return healthImpl;
    }

    public void addMetWith(SurvivorImpl other) {
        if (!metWith.contains(other)) {
            metWith.add(other);
            addPoints(PointCategoryEnum.ALTRUISM, 200, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_REUNITED), true);
        }
    }

    public boolean hasNotMetWithEveryone() {
        return !metWith.containsAll(getTrial().getSurvivors());
    }

    @Override
    public String toString() {
        return "Survivor{" + getDisplayName() + "}";
    }


}
