package dev.gyongyosi.dbm.main.perk.util;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.statuseffect.both.Haste;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exhausted;

public class ExhaustedUtil {

    private ExhaustedUtil() {

    }

    public static void usedExhaustionPerk(DbmPlayer player, double boost, long seconds, long exhausted) {
        usedExhaustionPerk(player, boost, seconds, exhausted, true);
    }

    public static void usedExhaustionPerk(DbmPlayer player, double boost, long seconds, long exhausted, boolean checkExhausted) {
        var optE = player.getStatusEffectOfType(Exhausted.class);
        if (optE.isPresent() && (!checkExhausted || !optE.get().isActive())) {
            player.getStatusEffectOfType(Haste.class).ifPresent(haste -> {
                haste.getCore().addBoost(boost, seconds * 20);
                haste.on(seconds * 20);
            });
            optE.get().on(exhausted * 20);
        }
    }
}
