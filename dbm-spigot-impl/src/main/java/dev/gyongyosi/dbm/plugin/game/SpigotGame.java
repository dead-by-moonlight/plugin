package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.Game;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PlayerBackup;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

import java.util.*;

public class SpigotGame extends Game {
    private final DbmPlugin dbmPlugin;
    private final List<PlayerBackup> playerBackupList = new ArrayList<>();
    private final Map<Player, DbmPlayer> playerMap = new HashMap<>();

    public SpigotGame(DbmPlugin dbmPlugin, Map<String, Object> arenaConfiguration) {
        super(dbmPlugin.getLogger(), arenaConfiguration);
        this.dbmPlugin = dbmPlugin;
    }

    @Override
    public void announce(String message) {
        playerMap.keySet().stream().forEach(p -> p.sendMessage(ChatColor.YELLOW + "[" + ChatColor.GREEN + "Dead by Moonlight" + ChatColor.YELLOW + "]" + ChatColor.WHITE + " : " + message));
    }

    public void joinGame(Player player) {
        if (!contains(player.getUniqueId()) && !getInProgress() && dbmPlugin.getGame(player.getUniqueId()).isEmpty() && !isFull() && dbmPlugin.getCreationSession(player.getUniqueId()).isEmpty()) {
            playerBackupList.add(new PlayerBackup(player.getUniqueId()));
            player.teleport(ConvertUtil.toLocation(getLobbyCoordinate()).setDirection(player.getLocation().getDirection()));
            player.setGameMode(GameMode.ADVENTURE);
            player.setExp(0);
            player.setLevel(0);
            player.getInventory().clear();
            Survivor s = new SpigotSurvivor(dbmPlugin, player.getUniqueId(), this);
            joinGame(s);
            playerMap.put(player, s);
            // TODO
            //game.updateObjective();
        }
        else if (getInProgress())
            player.sendMessage(LanguageHelper.getString("core.players.inProgress"));
        else if (contains(player.getUniqueId()))
            player.sendMessage(LanguageHelper.getString("core.players.inGame"));
        else if (dbmPlugin.getGame(player.getUniqueId()).isPresent())
            player.sendMessage(LanguageHelper.getString("core.players.inAnotherGame"));
        else if (dbmPlugin.getCreationSession(player.getUniqueId()).isPresent())
            player.sendMessage(LanguageHelper.getString("core.players.editingArena"));
        else if (isFull())
            player.sendMessage(LanguageHelper.getString("core.players.arenaFull"));
    }

    public void leaveGame(Player player) {
        boolean isKiller = getKiller().isPresent() && getKiller().get().getId().equals(player.getUniqueId());
        if (isKiller) {
            if (leaveGame(getKiller().get()))
                player.sendMessage("You have left the game.");
            else
                player.sendMessage("There was an error while leaving the game.");
        } else {
            Optional<Survivor> optionalSurvivor = getSurvivors().stream().filter(s -> s.getId().equals(player.getUniqueId())).findFirst();
            if (optionalSurvivor.isPresent()) {
                if (leaveGame(optionalSurvivor.get()))
                    player.sendMessage("You have left the game.");
                else
                    player.sendMessage("There was an error while leaving the game.");
            }
        }
        //game.getAuraManager().clearPlayer(player);
        // TODO
        // game.updateObjective();
        PlayerBackup e = null;
        for(PlayerBackup pb : playerBackupList){
            if (pb.uuid.equals(player.getUniqueId())){
                e = pb;
                break;
            }
        }
        playerBackupList.remove(e);
        assert e != null;
        e.restore();
        player.sendMessage(LanguageHelper.getString("core.players.left"));
        playerMap.remove(player);
    }

    public void start() {
        try {
            super.start(new SpigotPlayArena(dbmPlugin, ArenaLoader.getArenaConfiguration(getArenaName()), getSurvivors().size()));
            getArena().placeBlocks();
        } catch (InvalidArenaException e) {
            throw new RuntimeException(e);
        }
    }
}
