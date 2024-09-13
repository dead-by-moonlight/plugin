package dev.gyongyosi.dbm.main.perk.killer;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.global.TotemPerkRemovedEvent;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.VaultEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.killer.HexCrowdControl;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Totem;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.reflect.Inject;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class HexCrowdControlImpl implements HexCrowdControl {
    @Inject
    private Perk<HexCrowdControl> perk;

    @Inject
    private Totem totem;

    private long seconds = 60;
    private final List<BlockCoordinate> blockedVaults = new ArrayList<>();

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        seconds = ((Number) perk.getConfig().get("seconds")).longValue();
        if (totem != null) {
            perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
        }
    }

    @EventHandler
    public void onVault(VaultEvent e) {
        if (totem != null && e.isFast() && e.getDbmPlayer() instanceof Survivor) {
            e.getTrial().blockVault(e.getBlockCoodinate(), (int)seconds * 20);
            blockedVaults.add(e.getBlockCoodinate());
            var t = e.getTrial().createToggleable(seconds * 20);
            t.addRunnable(ToggleableEventTypeEnum.OFF, () -> onOff(e.getBlockCoodinate()));
        }
    }

    private void onOff(BlockCoordinate bc) {
        blockedVaults.remove(bc);
    }

    @EventHandler
    public void onTotemRemove(TotemPerkRemovedEvent e) {
        if (e.getPerk().equals(perk)) {
            perk.getPerkItem().setStatus(PerkStatusEnum.DISABLED);
            totem = null;
            blockedVaults.forEach(bc -> e.getTrial().unblockVault(bc));
        }
    }
}
