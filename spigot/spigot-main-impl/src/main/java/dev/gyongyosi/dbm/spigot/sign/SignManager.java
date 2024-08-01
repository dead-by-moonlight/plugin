package dev.gyongyosi.dbm.spigot.sign;

import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.WallSign;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SignManager extends Thread {

    private static SignManager instance = null;
    private final DbmPlugin plugin;
    private final File file;
    private final FileConfiguration configuration;
    private ArrayList<dev.gyongyosi.dbm.spigot.sign.Sign> signs;
    private final BukkitTask task;

    public static SignManager getInstance(DbmPlugin plugin) {
        if (instance == null)
            SignManager.instance = new SignManager(plugin);
        return SignManager.instance;
    }

    public static void reset() {
        if (SignManager.instance != null) {
            SignManager.instance.task.cancel();
            SignManager.instance = null;
        }
    }

    private SignManager(DbmPlugin plugin) {
        this.plugin = plugin;
        task = Bukkit.getScheduler().runTaskTimer(plugin, this, 0, 20);
        file = new File(plugin.getDataFolder(), "signs.yml");
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        configuration = YamlConfiguration.loadConfiguration(file);
        signs = (ArrayList<dev.gyongyosi.dbm.spigot.sign.Sign>) configuration.get("signs");
        if (signs == null)
            signs = new ArrayList<>();
        signs.forEach(s -> s.setPlugin(plugin));

        // Was the Minecraft world loaded in by Spigot?
        for (dev.gyongyosi.dbm.spigot.sign.Sign sign : new ArrayList<>(signs)) {
            if (sign.getLocation().getWorld() == null) {
                plugin.getLogger().severe("There is supposed to be a Join Sign at 'x:" + sign.getLocation().getBlockX() +
                        "; y:" + sign.getLocation().getBlockY() +
                        "; z:" + sign.getLocation().getBlockZ() +
                        ";', but the Minecraft world is not loaded in by the server. This Join Sign is ignored.");
                signs.remove(sign);
            }
        }
    }

    public List<dev.gyongyosi.dbm.spigot.sign.Sign> getSigns() {
        return new ArrayList<>(signs);
    }

    public void add(Block sign, String arenaname) {
        Location location = sign.getLocation();
        signs.add(new dev.gyongyosi.dbm.spigot.sign.Sign(plugin, SpigotConverter.getInstance().toBlockCoordinate(location.getBlock()), arenaname));
        updateConfig();
    }

    private void updateConfig() {
        configuration.set("signs", signs);
        try {
            configuration.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Optional<dev.gyongyosi.dbm.spigot.sign.Sign> getSign(Block signBlock) {
        if (signs.isEmpty())
            return Optional.empty();
        int i = 0;
        while (i < signs.size() && !signs.get(i).getLocation().equals(signBlock.getLocation())) {
            i++;
        }
        if (i < signs.size())
            return Optional.of(signs.get(i));
        return Optional.empty();
    }

    public boolean isSign(Block signBlock) {
        return getSign(signBlock).isPresent();
    }

    public boolean hasSignOnIt(Block attached) {
        for (dev.gyongyosi.dbm.spigot.sign.Sign sign : getSigns()) {
            Block block = sign.getLocation().getBlock();
            if (block.getBlockData() instanceof org.bukkit.block.data.type.Sign) {
                if (attached.getLocation().clone().add(0, 1, 0).equals(block.getLocation()))
                    return true;
            } else if (block.getBlockData() instanceof WallSign s) {
                BlockFace attach = s.getFacing().getOppositeFace();
                Block blockAttached = block.getRelative(attach);
                if (blockAttached.getLocation().equals(attached.getLocation()))
                    return true;
            }
        }
        return false;
    }

    public boolean remove(Block signBlock) {
        Optional<dev.gyongyosi.dbm.spigot.sign.Sign> optional = getSign(signBlock);
        optional.ifPresent(sign -> signs.remove(sign));
        updateConfig();
        return optional.isPresent();
    }

    @Override
    public void run() {
        if (signs != null) {
            List<dev.gyongyosi.dbm.spigot.sign.Sign> signsList = getSigns();
            for (Sign sign : signsList) {
                Block signB = sign.getLocation().getBlock();
                if (signB.getBlockData() instanceof org.bukkit.block.data.type.Sign || signB.getBlockData() instanceof WallSign) {
                    org.bukkit.block.Sign s = (org.bukkit.block.Sign) signB.getState();
                    sign.updateSign(s);
                } else
                    remove(signB);
            }
        }
    }
}