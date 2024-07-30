package dev.gyongyosi.dbm.main.statuseffect.survivor;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.Modifiable;
import dev.gyongyosi.dbm.api.event.player.both.modifiable.GetTotemSpeedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairSpeedEvent;
import dev.gyongyosi.dbm.api.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.game.perk.killer.Thanatophobia;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.ThanatophobiaEffect;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ThanatophobiaEffectImpl implements ThanatophobiaEffect {

    @Inject
    private Survivor survivor;

    @Inject
    private StatusEffect<ThanatophobiaEffect> statusEffect;

    private int amount = 0;
    private double percentage = 0;
    private double extraPercentage = 0;

    @Override
    public void setAmount(int amount) {
        if (amount < 0 || amount > 4) {
            throw new IllegalArgumentException("Amount must be between 0 and 4");
        }
        this.amount = amount;
    }

    @EventHandler
    public void onStart(GameStartedEvent e) {
        var optC = DeadByMoonlightApi.getApiInstance().getConfigOfCore(Thanatophobia.class);
        if (optC.isPresent()) {
            var config = optC.get();
            percentage = ((Number) config.get("percentage")).doubleValue();
            extraPercentage = ((Number) config.get("extraPercentage")).doubleValue();
        }
    }

    @EventHandler
    public void onRepair(GetRepairSpeedEvent e) {
        handleEvent(e);
    }

    @EventHandler
    public void onCleanse(GetTotemSpeedEvent e) {
        if (e.getActionType() == GetTotemSpeedEvent.TotemActionTypeEnum.CLEANSE) {
            handleEvent(e);
        }
    }

    private void handleEvent(Modifiable e) {
        double actualAmount = amount * percentage;
        if (amount == 4)
            actualAmount += extraPercentage;
        e.addOperation(MathOperationEnum.DIVIDE, 1 + actualAmount);

    }
}
