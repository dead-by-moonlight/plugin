package dev.gyongyosi.dbm.main.perk.survivor;

import dev.gyongyosi.dbm.api.event.EventHandler;
import dev.gyongyosi.dbm.api.event.MathOperationEnum;
import dev.gyongyosi.dbm.api.event.global.TrialStartedEvent;
import dev.gyongyosi.dbm.api.event.player.both.PlayerMoveEvent;
import dev.gyongyosi.dbm.api.event.player.survivor.modifiableevent.GetItemRarityEvent;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.perk.survivor.PlunderersInstinct;
import dev.gyongyosi.dbm.api.game.reason.AuraReason;
import dev.gyongyosi.dbm.api.game.reason.AuraReasonBuilder;
import dev.gyongyosi.dbm.api.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.reflect.Inject;
import dev.gyongyosi.dbm.api.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("unused")
public class PlunderersInstinctImpl implements PlunderersInstinct {

    private final List<Pair<WorldObject<Chest>, UUID>> auras = new ArrayList<>();

    @Inject
    private Perk<PlunderersInstinct> perk;

    private double range = 32;

    @EventHandler
    public void onStart(TrialStartedEvent e) {
        range = ((Number)perk.getConfig().get("selfRange")).doubleValue();
        perk.getPerkItem().setStatus(PerkStatusEnum.ENABLED);
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.getDbmPlayer().equals(perk.getDbmPlayer())) {
            var chests = perk.getDbmPlayer().getTrial().getArena().getWorldObjectsOfType(Chest.class);
            for (var chest : chests) {
                var optAura = auras.stream().filter(p -> p.first().equals(chest)).findFirst();
                if (optAura.isPresent() && (chest.getCore().isOpen() || chest.getBlockCoordinate().distance(perk.getDbmPlayer().getLocation()).doubleValue() >= range)) {
                    var aura = optAura.get();
                    aura.first().getAura().removeVisibility(aura.second());
                    auras.remove(aura);
                } else if (optAura.isEmpty() && !chest.getCore().isOpen() && chest.getBlockCoordinate().distance(perk.getDbmPlayer().getLocation()).doubleValue() < range) {
                    chest.getAura().setVisibility(createReason()).ifPresent(id -> auras.add(new Pair<>(chest, id)));
                }
            }
        }
    }

    @EventHandler
    public void onRarity(GetItemRarityEvent e) {
        switch (e.getRarity()) {
            case ULTRA_RARE -> e.addOperation(MathOperationEnum.MULTIPLY, 7.5);
            case VERY_RARE -> e.addOperation(MathOperationEnum.MULTIPLY, 6.2);
            case RARE -> e.addOperation(MathOperationEnum.MULTIPLY, 1.375);
            case UNCOMMON -> e.addOperation(MathOperationEnum.MULTIPLY, 0.545);
            default -> {
                // No modification needed
            }
        }
    }

    private AuraReason createReason() {
        return new AuraReasonBuilder().setPerk(perk).setDbmPlayer(perk.getDbmPlayer()).setVisibility(true).build();
    }
}
