package dev.gyongyosi.dbm.plugin.command.player;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.config.ItemConfig;
import dev.gyongyosi.dbm.api.config.PerkConfig;
import dev.gyongyosi.dbm.api.util.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.CreationSession;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.command.Executable;
import dev.gyongyosi.dbm.plugin.game.SpigotGame;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PermissionManager;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CommandList implements Executable {

    private final DbmPlugin plugin;
    private final String object;
    private static final List<String> acceptedParameters = Arrays.asList("arenas", "perks", "items", "worldobjects");
    public CommandList(DbmPlugin plugin, String s) {
        this.plugin = plugin;
        this.object = s;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player)sender;
        if (!PermissionManager.hasPlayerPermissions(player)) {
            player.sendMessage(LanguageHelper.getString("core.commands.permission"));
            return;
        }
        if (!acceptedParameters.contains(object.toLowerCase())) {
            sender.sendMessage(ChatColor.YELLOW + "\"" + object + "\" " + LanguageHelper.getString("core.commands.parameter"));
            return;
        }

        if (object.equalsIgnoreCase("arenas")) {
            player.sendMessage(LanguageHelper.getString("core.commands.list.arenas"));
            for (SpigotGame g : plugin.getGameList()) {
                TextComponent component = new TextComponent(g.getArenaName());
                component.setUnderlined(true);
                Optional<SpigotGame> gameOptional = plugin.getGame(g.getArenaName());
                if (gameOptional.isEmpty()) {
                    return;
                }
                SpigotGame game = gameOptional.get();
                if (game.getInProgress())
                    component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                else
                    component.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                Text[] components = new Text[2];
                components[0] = new Text(LanguageHelper.getString("core.commands.list.players") + " " + game.getPlayerCount() + "/" + g.getMaxPlayerAmount() + "\n");
                if (game.getInProgress())
                    components[1] = new Text(LanguageHelper.getString("core.commands.list.inProgress"));
                else if (game.isFull())
                    components[1] = new Text(LanguageHelper.getString("core.commands.list.full"));
                else
                    components[1] = new Text(LanguageHelper.getString("core.commands.list.join"));
                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, components));
                component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/dbm join " + g.getArenaName()));
                player.spigot().sendMessage(component);
            }
            for (CreationSession c : plugin.getCreationSessionList()) {
                TextComponent component = new TextComponent(c.getArenaName());
                component.setUnderlined(true);
                component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                Text eventMessage = new Text(LanguageHelper.getString("core.commands.arenaUnderConstruction"));
                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, eventMessage));
                player.spigot().sendMessage(component);
            }
            for (Map.Entry<String, String> e : ArenaLoader.getArenaErrorEntries()) {
                if (plugin.getCreationSessionList().stream().anyMatch(c -> c.getArenaName().equals(e.getKey()))) {
                    continue;
                }
                TextComponent component = new TextComponent(e.getKey());
                component.setUnderlined(true);
                component.setColor(net.md_5.bungee.api.ChatColor.RED);
                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(e.getValue())));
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
            for (ItemConfig item : DeadByMoonlightAPI.getItemConfigs()){
                // TODO: enable/disable configurations
                //if (item.isEnabled()) {
                    TextComponent c = ConvertUtil.toTextComponent(item);
                    c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                    player.spigot().sendMessage(c);
                //}
            }
        }
        else if (object.equalsIgnoreCase("worldobjects")) {
            sender.sendMessage(LanguageHelper.getString("core.commands.list.worldObjects"));
            for (var config : DeadByMoonlightAPI.getWorldObjectConfigs()){
                //if (config.isEnabled()) {
                    TextComponent c = ConvertUtil.toTextComponent(config);
                    c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                    player.spigot().sendMessage(c);
                //}
            }
        }
        else {

        }
    }

    private void sendPerks(Player player, boolean isSurvivor){
        for (PerkConfig config : DeadByMoonlightAPI.getPerkConfigs()){
            // if config.isEnabled
            if ((config.getPlayerTypes().contains(DbmPlayerTypeEnum.SURVIVOR) && isSurvivor) || (config.getPlayerTypes().contains(DbmPlayerTypeEnum.KILLER) && !isSurvivor)){
                TextComponent c = ConvertUtil.toTextComponent(config);
                c.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                player.spigot().sendMessage(c);
            }
        }
    }
}
