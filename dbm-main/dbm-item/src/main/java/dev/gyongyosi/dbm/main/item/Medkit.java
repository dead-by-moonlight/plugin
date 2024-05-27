package dev.gyongyosi.dbm.main.item;

import dev.gyongyosi.dbm.api.interfaces.event.EventHandler;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetHealSpeedEvent;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.interfaces.event.world.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectItem;
import dev.gyongyosi.dbm.api.interfaces.reflect.InjectLogger;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.MathOperationEnum;

import java.util.logging.Logger;

public class Medkit implements ItemCore {

    // TODO: Self heal / Interaction with an Item in hand

    @InjectItem
    private Item<Medkit> item;

    @InjectLogger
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
                    (event.getHealed().getHealth().getState() == HealthStateEnum.DOWNED && !event.isSelfHeal())) {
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
