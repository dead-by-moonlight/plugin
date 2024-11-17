package dev.gyongyosi.dbm.main.item;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.SkillCheckInitEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairProgressEvent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.game.item.Toolbox;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class ToolboxImpl implements Toolbox {

    @Inject
    private Item<Toolbox> item;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onRepair(GetRepairProgressEvent event) {
        var holder = item.getHolder();
        if (holder.isEmpty())
            return;
        var survivor = holder.get();
        var modifier = (Number) item.getValues().get("modifier");
        event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
        item.decreaseDurability(event);
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onSkillCheck(SkillCheckInitEvent event) {
        var holder = item.getHolder();
        if (holder.isEmpty())
            return;
        var survivor = holder.get();
        if (item.getRarity() == RarityEnum.COMMON && event.getReason().isRepairing() && survivor.isItemInHands()) {
            event.getSkillCheck().setGoodSize(event.getSkillCheck().getGoodSize() - 1);
        }
    }

    @EventHandler
    public void onUsage(GetItemUsageEvent event) {
        if (event.getItem().equals(item)) {
            var modifier = (Number) item.getValues().get("modifier");
            event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
        }
    }
}
