package dev.gyongyosi.dbm.spigot.sign;

import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.spigot.util.SpigotBlockCoordinate;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.spigot.ArenaLoader;
import dev.gyongyosi.dbm.spigot.CreationSession;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.SpigotGame;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class Sign implements ConfigurationSerializable {
    private DbmPlugin plugin;
    private final String arenaname;
    private final BlockCoordinate coordinate;

    public Sign(DbmPlugin plugin, BlockCoordinate coordinate, String arenaname) {
        this.plugin = plugin;
        this.coordinate = coordinate;
        this.arenaname = arenaname;
    }

    public Sign(Map<String, Object> map) {
        this.coordinate = (SpigotBlockCoordinate) map.get("coordinate");
        this.arenaname = (String) map.get("arena");
    }

    public Location getLocation() {
        return SpigotConverter.getInstance().toLocation(coordinate);
    }

    void setPlugin(DbmPlugin plugin) {
        this.plugin = plugin;
    }

    void updateSign(org.bukkit.block.Sign s) {
        String arenaName = s.getLine(1);
        s.setLine(0, ChatColor.GOLD + "[DbM]");
        Optional<SpigotGame> optGame = plugin.getGame(arenaName);
        Optional<CreationSession> optCreation = plugin.getCreationSession(arenaName);
        String errorMessage = ArenaLoader.getErrorMessage(arenaName);

        if (optGame.isPresent()) {
            SpigotGame game = optGame.get();
            if (!game.isFull())
                s.setLine(2, game.getInProgress() ? (LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_PROGRESS)) : (LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_JOIN)));
            else if (game.isFull())
                s.setLine(2, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_FULL));
            s.setLine(3, ChatColor.YELLOW + "( " + game.getPlayerCount() + " / " + game.getMaxPlayerAmount() + " )");
        } else if (optCreation.isPresent()) {
            s.setLine(2, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_EDITED));
        } else if (errorMessage != null) {
            s.setLine(2, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_INVALID));
        } else {
            s.setLine(2, LanguageManager.getInstance().getString(SpigotLanguageTextEnum.SIGNS_NOTFOUND));
        }

        s.update();
    }

    public void join(Player player) {
        Optional<SpigotGame> optGame = plugin.getGame(arenaname);
        Optional<CreationSession> optCreation = plugin.getCreationSession(arenaname);
        String errorMessage = ArenaLoader.getErrorMessage(arenaname);
        if (optGame.isPresent())
            optGame.get().joinGame(player);
        else if (optCreation.isPresent())
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_EDITING));
        else if (errorMessage != null)
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_ERROR) + "\n" + ChatColor.RED + errorMessage);
        else
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.COMMANDS_ARENA_NOTFOUND));
    }

    @Override
    public Map<String, Object> serialize() {
        Map<String, Object> map = new HashMap<>();
        map.put("coordinate", coordinate);
        map.put("arena", arenaname);
        return map;
    }
}

