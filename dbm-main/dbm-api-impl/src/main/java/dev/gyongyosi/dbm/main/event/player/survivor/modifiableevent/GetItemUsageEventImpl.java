package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.Event;
import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetItemUsageEvent;
import dev.gyongyosi.dbm.api.interfaces.game.item.Item;
import dev.gyongyosi.dbm.api.interfaces.game.item.ItemCore;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

public class GetItemUsageEventImpl extends ModifiablePlayerEventImpl implements GetItemUsageEvent {
    private final Event event;
    private final Item<? extends ItemCore> item;

    public GetItemUsageEventImpl(Survivor survivor, Item<? extends ItemCore> item, Event event) {
        super(survivor, 1);
        this.event = event;
        this.item = item;
    }

    @Override
    public Event getEvent() {
        return event;
    }

    @Override
    public Item<ItemCore> getItem() {
        return (Item<ItemCore>) item;
    }
}
