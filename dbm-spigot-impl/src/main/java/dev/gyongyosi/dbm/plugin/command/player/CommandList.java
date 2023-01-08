package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.exception.ConstructorException;
import dev.gyongyosi.dbm.api.interfaces.game.Arena;
import dev.gyongyosi.dbm.api.interfaces.game.Game;
import dev.gyongyosi.dbm.api.interfaces.game.Item;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.main.game.ItemWrapper;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectWrapper;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ApiHelper;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;

public class CommandList implements Executable {

    private final DbmPlugin plugin;
    private final String object;
    public CommandList(DbmPlugin plugin, String s) {
        this.plugin = plugin;
        this.object = s;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player)sender;
        if (PermissionManager.hasPlayerPermissions(player)) {
            if (object.equalsIgnoreCase("arenas")) {
                player.sendMessage(LanguageHelper.getString("core.commands.list.arenas"));
                for (Arena a : ArenaLoader.getArenas()) {
                    TextComponent component = new TextComponent(a.getName());
                    component.setUnderlined(true);
                    if (a.isUsable()) {
                        Optional<Arena> arenaOptional = plugin.getArena(a.getName());
                        if (arenaOptional.isPresent() && !arenaOptional.get().isUsable()) {
                            Optional<SpigotGame> gameOptional = plugin.getGame(arenaOptional.get());
                            if (gameOptional.isEmpty()) {
                                player.sendMessage("Error, game not found.");
                                plugin.getLogger().severe("Game for Arena not found: " + arenaOptional.get().getName());
                                return;
                            }
                            Game game = gameOptional.get();
                            if (game.getInProgress())
                                component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                            else
                                component.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                            Text[] components = new Text[2];
                            components[0] = new Text(LanguageHelper.getString("core.commands.list.players") + " " + game.getPlayerCount() + "/" + a.getMaxPlayerAmount() + "\n");
                            if (game.getInProgress())
                                components[1] = new Text(LanguageHelper.getString("core.commands.list.inProgress"));
                            else if (game.isFull())
                                components[1] = new Text(LanguageHelper.getString("core.commands.list.full"));
                            else
                                components[1] = new Text(LanguageHelper.getString("core.commands.list.join"));
                            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, components));

                        } else if (arenaOptional.isPresent()){
                            component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                            Text[] components = new Text[2];
                            components[0] = new Text(LanguageHelper.getString("core.commands.arenaUnderConstruction"));
                            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, components));
                        }
                        else
                            component.setColor(net.md_5.bungee.api.ChatColor.RED);
                    } else {
                        component.setColor(net.md_5.bungee.api.ChatColor.RED);
                        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(a.errorMessage())));
                    }
                    player.spigot().sendMessage(component);
                }
            } else if (object.equalsIgnoreCase("perks")) {
                sender.sendMessage(LanguageHelper.getString("core.commands.list.perks.survivor"));
                sendPerks(player, true);
                sender.sendMessage(LanguageHelper.getString("core.commands.list.perks.killer"));
                sendPerks(player, false);
            }
            else if (object.equalsIgnoreCase("items")){
                sender.sendMessage(LanguageHelper.getString("core.commands.list.items"));
                List<ItemWrapper> itemWrapperList = new ArrayList<>();
                for (Class<? extends Item> itemClass : DeadByMoonlightAPI.getItems()) {
                    try {
                        itemWrapperList.add(ApiHelper.getItemWrapper(itemClass));
                    } catch (ConstructorException e) {
                        plugin.getLogger().log(Level.SEVERE,  "Could not instantiate Item '" + itemClass.getName() + "'!", e);
                        player.sendMessage("There was an error retrieving " + itemClass.getName() + "'s information.");
                    }
                }
                for (ItemWrapper item : itemWrapperList){
                    if (item.isEnabled()) {
                        TextComponent c = ConvertUtil.toTextComponent(item);
                        c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                        player.spigot().sendMessage(c);
                    }
                }
            }
            else if (object.equalsIgnoreCase("worldobjects")) {
                sender.sendMessage(LanguageHelper.getString("core.commands.list.worldObjects"));
                List<WorldObjectWrapper> worldObjectWrapperList = new ArrayList<>();
                for (Class<? extends WorldObject> worldObjectClass : DeadByMoonlightAPI.getWorldObjects()) {
                    try {
                        worldObjectWrapperList.add(ApiHelper.getWorldObjectWrapper(worldObjectClass, null));
                    } catch (ConstructorException e) {
                        plugin.getLogger().log(Level.SEVERE,  "Could not instantiate Item '" + worldObjectClass.getName() + "'!", e);
                        player.sendMessage("There was an error retrieving " + worldObjectClass.getName() + "'s information.");
                    }
                }
                for (WorldObjectWrapper worldObject : worldObjectWrapperList){
                    if (worldObject.isEnabled()) {
                        TextComponent c = ConvertUtil.toTextComponent(worldObject);
                        c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                        player.spigot().sendMessage(c);
                    }
                }
            }
            else {
                sender.sendMessage(ChatColor.YELLOW + "\"" + object + "\" " + LanguageHelper.getString("core.commands.parameter"));
            }
        }
        else
            player.sendMessage(LanguageHelper.getString("core.commands.permission"));
    }

    private void sendPerks(Player player, boolean isSurvivor){
        List<PerkWrapper> perkWrapperList = new ArrayList<>();
        for (Class<? extends Perk> perkClass : DeadByMoonlightAPI.getPerks()) {
            try {
                perkWrapperList.add(ApiHelper.getPerkWrapper(perkClass));
            } catch (ConstructorException e) {
                plugin.getLogger().log(Level.SEVERE, "Could not instantiate Perk '" + perkClass.getName() + "'!", e);
                player.sendMessage("There was an error retrieving " + perkClass.getName() + "'s information.");
            }
        }
        for (PerkWrapper perkWrapper : perkWrapperList){
            if (perkWrapper.isEnabled() && ((perkWrapper.getPerk().canUse().contains(DbmPlayerTypeEnum.SURVIVOR) && isSurvivor) || (perkWrapper.getPerk().canUse().contains(DbmPlayerTypeEnum.KILLER) && !isSurvivor))){
                TextComponent c = ConvertUtil.toTextComponent(perkWrapper);
                c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                player.spigot().sendMessage(c);
            }
        }
    }
}
