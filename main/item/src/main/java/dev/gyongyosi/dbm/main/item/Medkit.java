package dev.gyongyosi.dbm.main.item;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealSpeedEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.world.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

import java.util.logging.Logger;

public class Medkit implements ItemCore {

    @Inject(InjectableTypeEnum.ITEM)
    private Item<Medkit> item;

    @Inject(InjectableTypeEnum.LOGGER)
    private Logger logger;

    @EventHandler
    public void onHeal(GetHealSpeedEvent event) {
        var optHolder = item.getHolder();
        if (optHolder.isEmpty())
            return;
        var survivor = optHolder.get();
        if (event.getDbmPlayer().equals(survivor)) {
            var modifier = (Number) item.getValues().get("modifier");
            if (event.getHealed().getHealth().getState() == HealthStateEnum.INJURED ||
                    (event.getHealed().getHealth().getState() == HealthStateEnum.DYING && !event.isSelfHeal())) {
                event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
            }
        }
    }

    @Override
    public void interact() {
        var optHolder = item.getHolder();
        if (optHolder.isEmpty())
            return;
        var survivor = optHolder.get();
        survivor.startHeal(survivor);
    }

    @EventHandler
    public void onUsage(GetItemUsageEvent event) {
        if (event.getItem().equals(item)) {
            var modifier = (Number) item.getValues().get("modifier");
            event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
        }
    }

    @EventHandler
    public void onBreak(ItemAboutToBreakEvent e) {
        if (e.getItem().equals(item)) {
            var optHolder = item.getHolder();
            if (optHolder.isEmpty())
                return;
            var survivor = optHolder.get();
            survivor.stopHeal(survivor);
        }
    }
}
