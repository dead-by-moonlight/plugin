package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.GameStartedEvent;
import dev.gyongyosi.dbm.api.interfaces.game.perk.Perk;
import dev.gyongyosi.dbm.api.interfaces.game.perk.survivor.Streetwise;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectPerk;
import dev.gyongyosi.dbm.api.util.MathOperationEnum;
import dev.gyongyosi.dbm.api.util.PerkStatus;

public class StreetwiseImpl implements Streetwise {

    private double range = 0;
    private double percentage = 100;

    @InjectPerk
    private Perk<StreetwiseImpl> perk;

    @EventHandler
    public void onStart(GameStartedEvent e) {
        range = ((Number) perk.getConfig().get("range")).doubleValue();
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatus.ENABLED);
    }

    @EventHandler
    public void onItemUse(GetItemUsageEvent event){
        if (event.getDbmPlayer().getLocation().distance(perk.getDbmPlayer().getLocation()) <= range)
            event.addOperation(MathOperationEnum.DIVIDE, 1 + percentage);
    }
}
