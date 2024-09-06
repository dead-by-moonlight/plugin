package dev.gyongyosi.dbm.spigot.command.player;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.*;
import dev.gyongyosi.dbm.api.game.player.DbmPlayerTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.spigot.ArenaLoader;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.command.Executable;
import dev.gyongyosi.dbm.spigot.command.PermissionManager;
import dev.gyongyosi.dbm.spigot.game.SpigotTrial;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

public class CommandList implements Executable {

    private final DbmPlugin plugin;
    private final String object;

    public CommandList(DbmPlugin plugin, String s) {
        this.plugin = plugin;
        this.object = s;
    }

    @Override
    public void execute(CommandSender sender) {
        Player player = (Player) sender;
        if (!PermissionManager.hasPlayerPermissions(player)) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_PERMISSION));
            return;
        }

        if (object.equalsIgnoreCase("arenas")) {
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_ARENAS));
            for (SpigotTrial g : plugin.getTrialList()) {
                TextComponent component = new TextComponent(g.getArenaName());
                component.setUnderlined(true);
                Optional<SpigotTrial> gameOptional = plugin.getGame(g.getArenaName());
                if (gameOptional.isEmpty()) {
                    return;
                }
                SpigotTrial trial = gameOptional.get();
                if (trial.getInProgress())
                    component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                else
                    component.setColor(net.md_5.bungee.api.ChatColor.GREEN);
                Text[] components = new Text[2];
                components[0] = new Text(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_PLAYERS) + " " + trial.getPlayerCount() + "/" + g.getMaxPlayerAmount() + "\n");
                if (trial.getInProgress())
                    components[1] = new Text(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_PROGRESS));
                else if (trial.isFull())
                    components[1] = new Text(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_FULL));
                else
                    components[1] = new Text(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_JOIN));
                component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, components));
                component.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/dbm join " + g.getArenaName()));
                player.spigot().sendMessage(component);
            }
            for (CreationSession c : plugin.getCreationSessionList()) {
                TextComponent component = new TextComponent(c.getArenaName());
                component.setUnderlined(true);
                component.setColor(net.md_5.bungee.api.ChatColor.YELLOW);
                Text eventMessage = new Text(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_EDITING));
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
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_PERKS_SURVIVOR));
            sendPerks(player, true);
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_PERKS_KILLER));
            sendPerks(player, false);
        } else if (object.equalsIgnoreCase("items")) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_ITEMS));
            var configs = new ArrayList<ComponentConfig>(ApiHolder.getApi().getConfigsOfType(ItemConfig.class));
            Collections.sort(configs);
            configs.forEach(c -> player.spigot().sendMessage(SpigotConverter.getInstance().toTextComponent(c)));
        } else if (object.equalsIgnoreCase("gamecomponents")) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_GAMECOMPONENTS));
            var configs = new ArrayList<ComponentConfig>(ApiHolder.getApi().getConfigsOfType(GameComponentConfig.class));
            Collections.sort(configs);
            configs.forEach(c -> player.spigot().sendMessage(SpigotConverter.getInstance().toTextComponent(c)));
        } else if (object.equalsIgnoreCase("worldobjects")) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_WORLDOBJECTS));
            var configs = new ArrayList<ComponentConfig>(ApiHolder.getApi().getConfigsOfType(WorldObjectConfig.class));
            Collections.sort(configs);
            configs.forEach(c -> player.spigot().sendMessage(SpigotConverter.getInstance().toTextComponent(c)));
        } else if (object.equalsIgnoreCase("statuseffects")) {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_STATUSEFFECTS));
            var configs = new ArrayList<ComponentConfig>(ApiHolder.getApi().getConfigsOfType(StatusEffectConfig.class));
            Collections.sort(configs);
            configs.forEach(c -> player.spigot().sendMessage(SpigotConverter.getInstance().toTextComponent(c)));
        } else {
            sender.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_LIST_PARAMETER, object));
        }
    }

    private void sendPerks(Player player, boolean isSurvivor) {
        var configs = new ArrayList<ComponentConfig>();
        for (var config : ApiHolder.getApi().getConfigsOfType(PerkConfig.class)) {
            if ((config.getPlayerTypes().contains(DbmPlayerTypeEnum.SURVIVOR) && isSurvivor) || (config.getPlayerTypes().contains(DbmPlayerTypeEnum.KILLER) && !isSurvivor)) {
                configs.add(config);
            }
        }
        Collections.sort(configs);
        configs.forEach(c -> player.spigot().sendMessage(SpigotConverter.getInstance().toTextComponent(c)));
    }
}
