package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.player.Aura;
import dev.gyongyosi.dbm.api.interfaces.player.Killer;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.reason.Reason;
import dev.gyongyosi.dbm.main.event.player.survivor.StunnedKillerEvent;
import dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent.GetStunDurationEvent;

import java.util.Optional;
import java.util.UUID;

public abstract class Survivor extends DbmPlayer implements dev.gyongyosi.dbm.api.interfaces.player.Survivor {

    /**
     * Determines how much distance is needed for interacting with the Generators and the Chests.
     */
    public static final double INTERACT_DISTANCE = 1.4;
    private final Health health;
    private Item item;

    public Survivor(UUID uuid, Game game, Aura aura, Health health, Toggleable pointTimer) {
        super(uuid, game, aura, pointTimer);
        this.health = health;
    }

    @Override
    public final Optional<Item> getItem() {
        return Optional.ofNullable(item);
    }

    @Override
    public final HealthStateEnum getState() {
        return health.getState();
    }

    @Override
    public void escape() {
        // TODO
    }

    @Override
    public boolean canInteract() {
        return  ((getState() == HealthStateEnum.HEALTHY || getState() == HealthStateEnum.INJURED) && ((isHoldingItem() && !item.isBroken()) || !isHoldingItem()) && !health.isBeingHealed());
    }

    /**
     * Stuns the Killer
     * @param duration The duration in ticks. <code>GetStunDurationEvent</code> and <code>StunnedKillerEvent</code> gets called here.
     * @param stunReason The reason for the stun.
     * */
    public void stun(int duration, Reason stunReason){
        GetStunDurationEvent event = new GetStunDurationEvent(this, duration);
        getGame().runEvent(event);
        int amount = event.getValue();
        Optional<Killer> k = getGame().getKiller();
        if (amount > 0 && k.isPresent()) {
            if (k.get().getCarrying().isPresent())
                addPoints(PointCategoryEnum.BOLDNESS, 1250, LanguageManager.getString("core.points.killerGrasp").orElseThrow(), true);
            else
                addPoints(PointCategoryEnum.BOLDNESS, 1000, LanguageManager.getString("core.points.killerStun").orElseThrow(), true);
            ((dev.gyongyosi.dbm.main.game.player.Killer)k.get()).stun(amount);
            StunnedKillerEvent event2 = new StunnedKillerEvent(this, amount, stunReason);
            getGame().runEvent(event2);
        }
    }
}
