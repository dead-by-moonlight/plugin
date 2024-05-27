package dev.gyongyosi.dbm.main.event.player.survivor.modifiableevent;

import dev.gyongyosi.dbm.api.interfaces.event.player.survivor.modifiableevent.GetItemRarityEvent;
import dev.gyongyosi.dbm.api.interfaces.game.player.Survivor;
import dev.gyongyosi.dbm.api.util.RarityEnum;
import dev.gyongyosi.dbm.main.event.ModifiablePlayerEventImpl;

import java.util.EnumMap;
import java.util.Map;

public class GetItemRarityEventImpl extends ModifiablePlayerEventImpl implements GetItemRarityEvent {

    private static final Map<RarityEnum, Double> THRESHOLD_MAP = new EnumMap<>(RarityEnum.class);

    static {
        THRESHOLD_MAP.put(RarityEnum.COMMON, 1D);
        THRESHOLD_MAP.put(RarityEnum.UNCOMMON, 0.56);
        THRESHOLD_MAP.put(RarityEnum.RARE, 0.23);
        THRESHOLD_MAP.put(RarityEnum.VERY_RARE, 0.07);
        THRESHOLD_MAP.put(RarityEnum.ULTRA_RARE, 0.02);
    }

    private final RarityEnum rarity;

    public GetItemRarityEventImpl(Survivor survivor, double generatedNumber, RarityEnum rarity) {
        super(survivor, generatedNumber);
        this.rarity = rarity;
    }

    @Override
    public RarityEnum getRarity() {
        return rarity;
    }

    @Override
    public double getThreshold() {
        return THRESHOLD_MAP.get(rarity);
    }
}
