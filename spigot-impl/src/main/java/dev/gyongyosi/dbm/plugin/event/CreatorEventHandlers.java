package dev.gyongyosi.dbm.plugin.event;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.language.SpigotLanguageTextEnum;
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
    public void onPlace(BlockPlaceEvent e) {
        Optional<CreationSession> optional = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (optional.isEmpty())
            return;
        CreationSession c = optional.get();
        if (c.isInTheWorld(e.getPlayer())) {
            if (!c.setWorldObject(e.getBlockPlaced(), e.getPlayer()))
                e.setCancelled(true);
        } else {
            e.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_WRONGWORLD));
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent e) {
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (c.isPresent() && c.get().isInTheWorld(e.getPlayer())) {
            c.get().removeWorldObject(e.getBlock(), e.getPlayer());
        } else if (c.isPresent()) {
            e.getPlayer().sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.CREATOR_WRONGWORLD));
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent e) {
        Optional<CreationSession> c = plugin.getCreationSession(e.getPlayer().getUniqueId());
        if (c.isPresent()) {
            boolean rightClick = e.getAction() == Action.RIGHT_CLICK_AIR || e.getAction() == Action.RIGHT_CLICK_BLOCK;
            if (e.hasItem()) {
                Material itemMaterial = Objects.requireNonNull(e.getItem()).getType();
                if (itemMaterial == CreationSession.SELECTION_WAND_MATERIAL) {
                    if (e.getAction() == Action.RIGHT_CLICK_BLOCK) {
                        c.get().selectWorldObject(e.getClickedBlock(), e.getPlayer());
                        e.setCancelled(true);
                    } else if (e.getAction() == Action.RIGHT_CLICK_AIR && e.getPlayer().isSneaking()) {
                        c.get().unselectWorldObject(e.getPlayer());
                        e.setCancelled(true);
                    }
                } else if (itemMaterial == CreationSession.HOOK_MATERIAL && rightClick && e.getPlayer().getLocation().getBlock().getType() != CreationSession.HOOK_BLOCK_MATERIAL) {
                    c.get().setHook(e.getPlayer().getLocation(), e.getPlayer());
                    e.getPlayer().getLocation().getBlock().setType(CreationSession.HOOK_BLOCK_MATERIAL);
                    e.setCancelled(true);
                }
            }
        }
    }
}
