package dev.gyongyosi.dbm.spigot.event;

import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.player.Survivor;
import dev.gyongyosi.dbm.api.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetVaultSlownessEventImpl;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.CoreGameRule;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Optional;

public final class KillerEventHandlers implements Listener {

    private final DbmPlugin plugin;

    public KillerEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onInteractEntity(PlayerInteractAtEntityEvent e) {
        Player p = e.getPlayer();
        var killerOptional = getKiller(p);
        if (killerOptional.isEmpty())
            return;

        if (e.getHand() == EquipmentSlot.OFF_HAND)
            return;

        KillerImpl killerImpl = killerOptional.get();

        if (e.getRightClicked() instanceof Player p2) {
            Optional<SurvivorImpl> optionalSurvivor = killerImpl.getTrial().getSurvivors().stream()
                    .map(s -> (SurvivorImpl) s)
                    .filter(s -> s.getId().equals(p2.getUniqueId())).findFirst();
            if (optionalSurvivor.isEmpty())
                return;

            SurvivorImpl s = optionalSurvivor.get();
            if (s.getHealth().getState() == HealthStateEnum.DYING && p.getLocation().distance(p2.getLocation()) < 1.3) {
                killerImpl.pickup(s);
            } else if (s.getHealth().getState() == HealthStateEnum.DYING) {
                killerImpl.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
            }
        }
    }

    @EventHandler
    @SuppressWarnings("unused")
    public void onMove(PlayerMoveEvent e) {
        var optionalKiller = getKiller(e.getPlayer());
        if (optionalKiller.isEmpty())
            return;

        KillerImpl killerImpl = optionalKiller.get();
        TrialImpl trialImpl = (TrialImpl) killerImpl.getTrial();
        Player p = e.getPlayer();
        if (p.getFoodLevel() != 6)
            p.setFoodLevel(6);
        if (p.getHealth() != 20f)
            p.setHealth(20f);

        for (Survivor s : killerImpl.getTrial().getSurvivors()) {
            SpigotSurvivor s1 = (SpigotSurvivor) s;
            s1.updateBars();
        }
        Block vaultB = plugin.getBlockInFront(p, false);
        if (killerImpl.getCarrying().isEmpty() && plugin.isVault(vaultB) && !CoreGameRule.getPalletMaterials().containsValue(vaultB.getType()) && !p.hasPotionEffect(PotionEffectType.SLOWNESS) && !p.isOnGround() && e.getFrom().getY() < e.getTo().getY()) {
            GetVaultSlownessEventImpl event = new GetVaultSlownessEventImpl(killerImpl);
            killerImpl.getTrial().runEvent(event);
            double result = event.calculateResult();
            if (result >= 0)
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 30, (int) Math.round(result)));
        }
        if (!p.hasPotionEffect(PotionEffectType.MINING_FATIGUE))
            p.addPotionEffect(new PotionEffect(PotionEffectType.MINING_FATIGUE, Integer.MAX_VALUE, 0));
        var optC = killerImpl.getCarrying();
        if (optC.isPresent()) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 2));
            List<Hook> hooks = trialImpl.getArena().getAvailableHooks(SpigotConverter.getInstance().toPosition(p.getLocation()));
            if (!optC.get().getMenuManager().hasMenuOpen())
                hooks.stream()
                        .filter(Hook::isFree)
                        .findFirst()
                        .ifPresent(h -> {
                            killerImpl.hang(h);
                            p.removePotionEffect(PotionEffectType.SLOWNESS);
                        });
        }

        //EXIT GATE
        if (killerImpl.getTrial().getExitGatesPowered()) {
            for (var lever : trialImpl.getArena().getExitGateList()) {
                if (lever.getIsOpen()) {
                    var bottomLeft = lever.getBottomLeft();
                    var topRight = lever.getTopRight();
                    if (plugin.isInRow(SpigotConverter.getInstance().toPosition(e.getTo()), bottomLeft, topRight)) {
                        p.getPlayer().teleport(e.getFrom());
                        e.setCancelled(true);
                    }
                }
            }
        }
        //HATCH
        List<WorldObject<Hatch>> hatches = trialImpl.getArena().getWorldObjectsOfType(Hatch.class);
        hatches.stream()
                .filter(h -> h.getCore().isOpen())
                .forEach(h -> {
                    int x = h.getBlockCoordinate().getX().intValue();
                    int y = h.getBlockCoordinate().getY().intValue();
                    int z = h.getBlockCoordinate().getZ().intValue();

                    if (Math.abs(e.getTo().getY() - y) < 2 && e.getTo().getX() - x <= 1 && e.getTo().getX() - x >= 0 && e.getTo().getZ() - z <= 1 && e.getTo().getZ() - z >= 0) {
                        if (!p.teleport(e.getFrom()))
                            e.setCancelled(true);
                    }
                });
    }

    private Optional<KillerImpl> getKiller(Player p) {
        Optional<DbmPlayerImpl> optionalPlayer = Cache.getPlayer(p.getUniqueId());
        if (optionalPlayer.isEmpty())
            return Optional.empty();

        DbmPlayerImpl player = optionalPlayer.get();
        TrialImpl trialImpl = (TrialImpl) player.getTrial();
        var optK = trialImpl.getKiller();
        KillerImpl killerImpl = (KillerImpl) optK.orElse(null);

        if (killerImpl == null || !killerImpl.equals(player) || !trialImpl.getInProgress())
            return Optional.empty();
        return Optional.of(killerImpl);
    }
}
