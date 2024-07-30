package dev.gyongyosi.dbm.main.statuseffect.both;

import dev.gyongyosi.dbm.api.game.statuseffect.StatusEffect;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.util.Pair;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@SuppressWarnings("unused")
public class HasteImpl implements Haste {

    @Inject
    private StatusEffect<Haste> haste;

    private Map<UUID, Pair<Double, Long>> boostList = new HashMap<>();

    @Override
    public UUID addBoost(double boost, long ticks) {
        UUID uuid = UUID.randomUUID();
        boostList.put(uuid, new Pair<>(boost, ticks));
        haste.getDbmPlayer().setSpeedBoost(getTotalBoost());
        return uuid;
    }

    @Override
    public void removeBoost(UUID uuid) {
        boostList.remove(uuid);
        haste.getDbmPlayer().setSpeedBoost(getTotalBoost());
    }

    @Override
    public void turnedOn(long delay) {
        haste.getDbmPlayer().setSpeedBoost(getTotalBoost());
    }

    @Override
    public boolean canDecreaseTime() {
        tick();
        return getTotalBoost() == 0d;
    }

    @Override
    public void turnedOff() {
        haste.getDbmPlayer().setSpeedBoost(0);
    }

    private double getTotalBoost() {
        return boostList.values().stream().map(Pair::first).reduce(0d, Double::sum);
    }

    private void tick() {
        Map<UUID, Pair<Double, Long>> newBoostList = new HashMap<>();

        for (var e : boostList.entrySet()) {
            var newPair = decrease(e.getValue());
            if (newPair != null) {
                newBoostList.put(e.getKey(), newPair);
            }
        }
        boostList = newBoostList;
        if (boostList.isEmpty()) {
            haste.off();
        } else {
            haste.getDbmPlayer().setSpeedBoost(getTotalBoost());
        }
    }

    private Pair<Double, Long> decrease(Pair<Double, Long> boost) {
        if (boost.second() > 1)
            return new Pair<>(boost.first(), boost.second() - 1);
        return null;
    }
}
