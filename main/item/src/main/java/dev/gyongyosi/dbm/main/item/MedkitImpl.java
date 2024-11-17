package dev.gyongyosi.dbm.main.item;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.ItemAboutToBreakEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetHealProgressEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.Medkit;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.logging.Logger;

@SuppressWarnings("unused")
public class MedkitImpl implements Medkit {

    @Inject
    private Item<Medkit> item;

    @Inject
    private Logger logger;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onHeal(GetHealProgressEvent event) {
        var optHolder = item.getHolder();
        if (optHolder.isEmpty())
            return;
        var survivor = optHolder.get();
        var modifier = (Number) item.getValues().get("modifier");
        if (event.getHealed().getHealth().getState() == HealthStateEnum.INJURED ||
                (event.getHealed().getHealth().getState() == HealthStateEnum.DYING && !event.isSelfHeal())) {
            event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
            item.decreaseDurability(event);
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
