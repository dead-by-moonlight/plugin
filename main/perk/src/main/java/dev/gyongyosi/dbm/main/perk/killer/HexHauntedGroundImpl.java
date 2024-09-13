package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.WorldInitEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.HexHauntedGround;
import dev.gyongyosi.dbm.api.game.statuseffect.survivor.Exposed;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class HexHauntedGroundImpl implements HexHauntedGround {

    @Inject
    private Perk<HexHauntedGround> perk;

    @Inject
    private Totem totem1;

    @Inject
    private Totem totem2;

    private boolean cleansed = false;

    private long seconds = 60;

    @EventHandler
    public void onInit(WorldInitEvent e) {
        seconds = ((Number)perk.getConfig().get("seconds")).longValue();
        if (totem1 != null || totem2 != null) {
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onRemove(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk) && !cleansed) {
            cleansed = true;
            perk.getDbmPlayer().getTrial().getSurvivors().stream()
                    .filter(s -> s.getHealth().getState().isInGame())
                    .forEach(s -> {
                        var optE = s.getStatusEffectOfType(Exposed.class);
                        optE.ifPresent(ex -> ex.on(seconds*20));
                    });
            if (totem1 != null && totem1.isHex())
                totem1.setDull();
            if (totem2 != null && totem2.isHex())
                totem2.setDull();
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
        }
    }
}
