package dev.gyongyosi.dbm.main.item;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.player.survivor.SkillCheckInitEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetRepairSpeedEvent;
import dev.gyongyosi.dbm.api.game.item.Item;
import dev.gyongyosi.dbm.api.game.item.ItemCore;
import dev.gyongyosi.dbm.api.game.item.RarityEnum;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.reflect.InjectableTypeEnum;

public class Toolbox implements ItemCore {

    @Inject(InjectableTypeEnum.ITEM)
    private Item<Toolbox> item;

    @EventHandler
    public void onRepair(GetRepairSpeedEvent event) {
        var holder = item.getHolder();
        if (holder.isEmpty())
            return;
        var survivor = holder.get();
        if (event.getDbmPlayer().equals(survivor)) {
            var modifier = (Number) item.getValues().get("modifier");
            event.addOperation(MathOperationEnum.MULTIPLY, modifier.doubleValue());
        }
    }

    @EventHandler
    public void onSkillCheck(SkillCheckInitEvent event) {
        var holder = item.getHolder();
        if (holder.isEmpty())
            return;
        var survivor = holder.get();
        if (event.getDbmPlayer().equals(survivor) && item.getRarity() == RarityEnum.COMMON && event.getReason().isRepairing() && survivor.isItemInHands()) {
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
