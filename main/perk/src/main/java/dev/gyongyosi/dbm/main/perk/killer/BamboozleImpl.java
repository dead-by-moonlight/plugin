package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.filter.EventFilter;
import dev.gyongyosi.dbm.api.event.filter.TargetEnum;
import dev.gyongyosi.dbm.api.event.player.both.VaultEvent;
import dev.gyongyosi.dbm.api.event.player.killer.modifiableevent.GetVaultSlownessEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.killer.Bamboozle;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.reflect.Inject;

@SuppressWarnings("unused")
public class BamboozleImpl implements Bamboozle {

    @Inject
    private Perk<Bamboozle> perk;

    private BlockCoordinate blockedVault = null;

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onVault(VaultEvent event) {
        if (blockedVault != null)
            event.getTrial().unblockVault(blockedVault);
        event.getTrial().blockVault(event.getBlockCoodinate(), 320);
        blockedVault = event.getBlockCoodinate();
    }

    @EventHandler
    @EventFilter(target = TargetEnum.THIS)
    public void onVaultSlowness(GetVaultSlownessEvent event) {
        event.addOperation(MathOperationEnum.SUBTRACT, 1);
    }
}
