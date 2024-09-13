package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.WorldObjectInteractionStopped;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.HexRuin;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class HexRuinImpl implements HexRuin {

    @Inject
    private Perk<HexRuin> perk;

    @Inject
    private Totem totem;

    private double percentage = 9;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        percentage = ((Number) perk.getConfig().get("percentage")).doubleValue();
        if (totem != null) {
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onGeneratorStop(WorldObjectInteractionStopped event){
        var wo = event.getWorldObject();
        if (totem != null && wo.getCore() instanceof Generator generator){
            if (wo.getInteractingPlayers().isEmpty()) {
                // TODO: Notification of HEX
                generator.regressStart(0, percentage);
            }
        }
    }

    @EventHandler
    public void onTotemRemove(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
            totem = null;
        }
    }
}
