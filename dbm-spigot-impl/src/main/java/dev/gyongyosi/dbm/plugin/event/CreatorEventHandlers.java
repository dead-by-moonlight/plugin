package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Objects;
import java.util.Optional;

public final class CreatorEventHandlers implements Listener {
    private final DbmPlugin plugin;

    public CreatorEventHandlers(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent e){
        Optional<CreationSession> optional = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (!optional.isPresent())
            return;
        CreationSession c = optional.get();
        if (c.isInTheWorld(e.getPlayer())) {
            c.setWorldObject(e.getBlockPlaced(), e.getPlayer());
        }
        else {
            e.getPlayer().sendMessage(LanguageHelper.getString("core.creator.wrongWorld"));
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e){
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (c.isPresent() && c.get().isInTheWorld(e.getPlayer())) {
            c.get().removeWorldObject(e.getBlock(), e.getPlayer());
        }
        else if (c.isPresent()) {
            e.getPlayer().sendMessage(LanguageHelper.getString("core.creator.wrongWorld"));
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e){
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (c.isPresent()){
            boolean rightClick = e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK;
            if (e.isBlockInHand()){
                if (Objects.requireNonNull(e.getItem()).getType() == Material.TRIPWIRE_HOOK) {
                    if (rightClick && e.getPlayer().getLocation().getBlock().getType() != Material.GLASS) {
                        c.get().setWorldObject(e.getPlayer().getLocation().getBlock(), e.getPlayer());
                        e.getPlayer().getLocation().getBlock().setType(Material.GLASS);
                        e.setCancelled(true);
                    }
                }
            }
        }
    }
}
