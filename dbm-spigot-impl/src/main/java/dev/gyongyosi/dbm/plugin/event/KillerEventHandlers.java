package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.api.interfaces.game.Hook;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Hatch;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.language.LanguageTextEnum;
import dev.gyongyosi.dbm.api.util.HealthStateEnum;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.main.event.player.killer.KillerBrokePalletEventImpl;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetVaultSlownessEventImpl;
import dev.gyongyosi.dbm.main.game.GameImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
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
    public void onInteractEntity(PlayerInteractAtEntityEvent e) {
        Player p = e.getPlayer();
        var killerOptional = getKiller(p);
        if (killerOptional.isEmpty())
            return;

        if (e.getHand() == EquipmentSlot.OFF_HAND)
            return;

        KillerImpl killerImpl = killerOptional.get();

        if (e.getRightClicked() instanceof Player p2) {
            Optional<SurvivorImpl> optionalSurvivor = killerImpl.getGame().getSurvivors().stream()
                    .map(s -> (SurvivorImpl) s)
                    .filter(s -> s.getId().equals(p2.getUniqueId())).findFirst();
            if (optionalSurvivor.isEmpty())
                return;

            SurvivorImpl s = optionalSurvivor.get();
            if (s.getHealth().getState() == HealthStateEnum.DOWNED && p.getLocation().distance(p2.getLocation()) < 1.3) {
                killerImpl.pickup(s);
            } else if (s.getHealth().getState() == HealthStateEnum.DOWNED) {
                killerImpl.sendMessage(LanguageManager.getString(SpigotLanguageTextEnum.PLAYERS_FARAWAY));
            }
        }
    }

    @EventHandler
    public void onKillerBreak(BlockBreakEvent e) {
        var optionalKiller = getKiller(e.getPlayer());
        if (optionalKiller.isEmpty())
            return;

        KillerImpl killerImpl = optionalKiller.get();

        if (e.getBlock().getType() == Material.STRIPPED_OAK_WOOD) {
            killerImpl.addPoints(PointCategoryEnum.BRUTALITY, 100, LanguageManager.getString(LanguageTextEnum.POINTS_DESTRUCTION), true);
            e.setDropItems(false);
            KillerBrokePalletEventImpl event = new KillerBrokePalletEventImpl(killerImpl, ConvertUtil.toBlockCoordinate(e.getBlock()));
            killerImpl.getGame().runEvent(event);
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        var optionalKiller = getKiller(e.getPlayer());
        if (optionalKiller.isEmpty())
            return;

        KillerImpl killerImpl = optionalKiller.get();
        GameImpl gameImpl = (GameImpl) killerImpl.getGame();
        Player p = e.getPlayer();
        if (p.getFoodLevel() != 6)
            p.setFoodLevel(6);
        if (p.getHealth() != 20f)
            p.setHealth(20f);

        for (dev.gyongyosi.dbm.api.interfaces.game.player.Survivor s : killerImpl.getGame().getSurvivors()) {
            SpigotSurvivor s1 = (SpigotSurvivor) s;
            s1.updateBars();
        }
        Block vaultB = plugin.getBlockInFront(p, false);
        if (killerImpl.getCarrying().isEmpty() && plugin.isVault(vaultB) && vaultB.getType() != Material.STRIPPED_OAK_WOOD && !p.hasPotionEffect(PotionEffectType.SLOW) && !p.isOnGround() && e.getFrom().getY() < e.getTo().getY()) {
            GetVaultSlownessEventImpl event = new GetVaultSlownessEventImpl(killerImpl);
            killerImpl.getGame().runEvent(event);
            double result = event.calculateResult();
            if (result >= 0)
                p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, 30, (int) Math.round(result)));
        }
        if (!p.hasPotionEffect(PotionEffectType.SLOW_DIGGING))
            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_DIGGING, Integer.MAX_VALUE, 0));
        var optC = killerImpl.getCarrying();
        if (optC.isPresent()) {
            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOW, Integer.MAX_VALUE, 2));
            List<Hook> hooks = gameImpl.getArena().getAvailableHooks(ConvertUtil.toPosition(p.getLocation()));
            if (!optC.get().getMenuManager().hasMenuOpen())
                hooks.stream()
                        .filter(Hook::isFree)
                        .findFirst()
                        .ifPresent(h -> {
                            killerImpl.hang(h);
                            p.removePotionEffect(PotionEffectType.SLOW);
                        });
        }

        //EXIT GATE
        if (killerImpl.getGame().getExitGatesPowered()) {
            for (var lever : gameImpl.getArena().getExitGateList()) {
                if (lever.getIsOpen()) {
                    var bottomLeft = lever.getBottomLeft();
                    var topRight = lever.getTopRight();
                    if (plugin.isInRow(ConvertUtil.toPosition(e.getTo()), bottomLeft, topRight)) {
                        p.getPlayer().teleport(e.getFrom());
                        e.setCancelled(true);
                    }
                }
            }
        }
        //HATCH
        List<WorldObject<Hatch>> hatches = gameImpl.getArena().getWorldObjectsOfType(Hatch.class);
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
        GameImpl gameImpl = (GameImpl) player.getGame();
        var optK = gameImpl.getKiller();
        KillerImpl killerImpl = (KillerImpl) optK.orElse(null);

        if (killerImpl == null || !killerImpl.equals(player) || !gameImpl.getInProgress())
            return Optional.empty();
        return Optional.of(killerImpl);
    }
}
