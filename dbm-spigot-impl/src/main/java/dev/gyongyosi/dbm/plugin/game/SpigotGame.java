package dev.gyongyosi.dbm.plugin.game;

import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.Game;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import dev.gyongyosi.dbm.main.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.player.Killer;
import dev.gyongyosi.dbm.main.game.player.Survivor;
import dev.gyongyosi.dbm.main.util.GameStartTypeEnum;
import dev.gyongyosi.dbm.plugin.ArenaLoader;
import dev.gyongyosi.dbm.plugin.DbmPlugin;
import dev.gyongyosi.dbm.plugin.game.player.SpigotKiller;
import dev.gyongyosi.dbm.plugin.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.plugin.language.LanguageHelper;
import dev.gyongyosi.dbm.plugin.timer.effect.TickableBukkitTimer;
import dev.gyongyosi.dbm.plugin.util.BlockBackup;
import dev.gyongyosi.dbm.plugin.util.ConvertUtil;
import dev.gyongyosi.dbm.plugin.util.PlayerBackup;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.stream.Collectors;

public class SpigotGame extends Game {
    private final DbmPlugin dbmPlugin;
    private final List<PlayerBackup> playerBackupList = new ArrayList<>();
    private final Map<UUID, DbmPlayer> playerMap = new HashMap<>();
    public static final String KILLER_AXE_ID = "killer-axe";
    private final Stack<BlockBackup> toRestoreStack = new Stack<>();
    private final List<TickableBukkitTimer> effectList = new ArrayList<>();
    private final LobbyCountdownController lobbyCountdownController;

    public SpigotGame(DbmPlugin dbmPlugin, Map<String, Object> arenaConfiguration) {
        super(dbmPlugin.getLogger(), arenaConfiguration);
        this.dbmPlugin = Objects.requireNonNull(dbmPlugin);
        lobbyCountdownController = new LobbyCountdownController();
    }

    @Override
    public void announce(String message) {
        playerMap.keySet().forEach(p -> Objects.requireNonNull(Bukkit.getPlayer(p)).sendMessage(ChatColor.YELLOW + "[" + ChatColor.GREEN + "Dead by Moonlight" + ChatColor.YELLOW + "]" + ChatColor.WHITE + " : " + message));
    }

    public void joinGame(Player player) {
        if (!contains(player.getUniqueId()) && !getInProgress() && dbmPlugin.getGame(player.getUniqueId()).isEmpty() && !isFull()) {
            playerBackupList.add(new PlayerBackup(player.getUniqueId()));
            player.teleport(ConvertUtil.toLocation(getLobbyCoordinate()).setDirection(player.getLocation().getDirection()));
            player.setGameMode(GameMode.ADVENTURE);
            player.setExp(0);
            player.setLevel(0);
            player.getInventory().clear();
            Survivor s = new SpigotSurvivor(dbmPlugin, player.getUniqueId(), this);
            joinGame(s);
            playerMap.put(player.getUniqueId(), s);
            player.getInventory().setContents(makePlayerInventory());
            s.setReady(false);
            // TODO
            //game.updateObjective();
        }
        else if (getInProgress())
            player.sendMessage(LanguageHelper.getString("core.players.inProgress"));
        else if (contains(player.getUniqueId()))
            player.sendMessage(LanguageHelper.getString("core.players.inGame"));
        else if (dbmPlugin.getGame(player.getUniqueId()).isPresent())
            player.sendMessage(LanguageHelper.getString("core.players.inAnotherGame"));
        else if (isFull())
            player.sendMessage(LanguageHelper.getString("core.players.arenaFull"));
    }

    private ItemStack[] makePlayerInventory() {
        ItemStack team = new ItemStack(Material.TRAPPED_CHEST);
        ItemMeta im = team.getItemMeta();
        im.setDisplayName(LanguageHelper.getString("core.players.changeTeam"));
        team.setItemMeta(im);
        ItemStack perkList = new ItemStack(Material.CHEST);
        im = perkList.getItemMeta();
        assert im != null;
        im.setDisplayName(LanguageHelper.getString("core.players.perkList"));
        perkList.setItemMeta(im);
        ItemStack emptySlot = new ItemStack(Material.BOOK);
        im = emptySlot.getItemMeta();
        im.setDisplayName(LanguageHelper.getString("core.players.emptySlot"));
        emptySlot.setItemMeta(im);
        return new ItemStack[] {team, new ItemStack(Material.AIR), perkList, emptySlot, emptySlot, emptySlot, emptySlot, new ItemStack(Material.AIR), new ItemStack(Material.AIR)};
    }

    public boolean switchTeam(Player player) {
        if (isKiller(player.getUniqueId())){
            leaveGame((Killer) getKiller().orElseThrow());
            joinGame(new SpigotSurvivor(dbmPlugin, player.getUniqueId(), this));
            return true;
        } else if (isSurvivor(player.getUniqueId()) && getKiller().isEmpty()) {
            leaveGame(getSurvivor(player.getUniqueId()));
            joinGame(new SpigotKiller(dbmPlugin, player.getUniqueId(), this));
            return true;
        }
        player.getInventory().setContents(makePlayerInventory());
        return false;
    }

    public void leaveGame(Player player) {
        if (isKiller(player.getUniqueId())) {
            if (leaveGame(getKillerImpl().orElseThrow()))
                player.sendMessage("You have left the game.");
            else
                player.sendMessage("There was an error while leaving the game.");
        } else {
            Optional<Survivor> optionalSurvivor = getSurvivorImpls().stream().filter(s -> s.getId().equals(player.getUniqueId())).findFirst();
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
        playerMap.remove(player.getUniqueId());
    }

    private boolean isKiller(UUID uuid) {
        return getKiller().isPresent() && getKiller().get().getId().equals(uuid);
    }

    private boolean isSurvivor(UUID uuid) {
        return getSurvivors().stream().anyMatch(s -> s.getId().equals(uuid));
    }

    private Survivor getSurvivor(UUID uuid) {
        return getSurvivorImpls().stream().filter(s -> s.getId().equals(uuid)).findFirst().orElseThrow();
    }

    public void start(GameStartTypeEnum startType) {
        try {
            if (startType == GameStartTypeEnum.ADMIN || startType == GameStartTypeEnum.TIMER_UP) {
                super.start(new SpigotPlayArena(dbmPlugin, ArenaLoader.getArenaConfiguration(getArenaName()), getSurvivors().size()));
                getArena().placeBlocks();
                controlLobbyCountdown();
            } else if (startType == GameStartTypeEnum.READY) {
                if (isEveryoneReady())
                    this.start(GameStartTypeEnum.TIMER_UP);
                else
                    controlLobbyCountdown();
            } else
                throw new IllegalStateException("StartType unknown: " + startType);
        } catch (InvalidArenaException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean isEveryoneReady() {
        boolean res = getSpigotSurvivors().stream().allMatch(DbmPlayer::getReady);
        return res && getSpigotKiller().isPresent() && getSpigotKiller().get().getReady();
    }

    private boolean playerCountRequirementFulfilled() {
        if (getKiller().isPresent()){
            return getSurvivors().size() >= (Integer)ArenaLoader.getArenaConfiguration(getArenaName()).get("players.minimumSurvivors");
        }
        return false;
    }

    private boolean hasReady() {
        if (getKiller().isPresent() && ((Killer)getKiller().get()).getReady())
            return true;
        for (SpigotSurvivor survivor : getSpigotSurvivors())
            if (survivor.getReady())
                return true;
        return false;
    }

    private void controlLobbyCountdown() {
        if (getInProgress())
            lobbyCountdownController.off();
        else if (hasReady() && playerCountRequirementFulfilled())
            lobbyCountdownController.on();
        else
            lobbyCountdownController.off();
    }

    @Override
    protected void setGameBaseInventory(DbmPlayer dbmPlayer) {
        PlayerInventory pi = Objects.requireNonNull(Bukkit.getPlayer(dbmPlayer.getId())).getInventory();
        pi.remove(Material.ENDER_CHEST);
        pi.remove(Material.DIAMOND_SWORD);
        pi.remove(Material.CHEST);
        pi.setItem(8, null);

        if (dbmPlayer instanceof dev.gyongyosi.dbm.api.interfaces.player.Killer) {
            pi.setItemInOffHand(new ItemStack(Material.DIAMOND_SWORD, 1));
            pi.setItem(0, getAxe());
        }

        for (int i = 3; i < 7; i++){
            if (Objects.requireNonNull(pi.getItem(i)).getType() == Material.BOOK){
                pi.setItem(i, null);
            }
        }
        for(PerkWrapper pw : dbmPlayer.getPerkWrappers()){
            pw.init();
        }
    }

    @Override
    public void updateObjectivesDisplay() {
        // TODO
    }

    private ItemStack getAxe(){
        ItemStack axe = new ItemStack(Material.IRON_AXE, 1);
        ItemMeta c = Bukkit.getItemFactory().getItemMeta(Material.IRON_AXE);
        assert c != null;
        c.setDisplayName(LanguageHelper.getString("core.killer.axe.name"));
        c.setLore(LanguageHelper.getStringList("core.killer.axe.lore"));
        c.setUnbreakable(true);

        NamespacedKey key = new NamespacedKey(dbmPlugin, KILLER_AXE_ID);
        c.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        axe.setItemMeta(c);
        return axe;
    }

    public Set<SpigotSurvivor> getSpigotSurvivors() {
        return getSurvivorImpls().stream().map(s -> (SpigotSurvivor)s).collect(Collectors.toSet());
    }

    public Optional<SpigotKiller> getSpigotKiller() {
        return Optional.ofNullable((SpigotKiller) getKillerImpl().orElse(null));
    }

    public void addRecoverBlock(Block block) {
        BlockBackup bp = new BlockBackup(block.getLocation(), block.getType(), block.getBlockData());
        toRestoreStack.push(bp);
    }

    public void showEffect(TickableBukkitTimer effect) {
        addToggleable(effect.getTimer());
        effect.getTimer().on();
    }

    private final class LobbyCountdownController extends TickableBukkitTimer {
        private static final long SECONDS = 60;
        private long remaining = SECONDS;
        LobbyCountdownController(){
            super(dbmPlugin, 5, 20);
        }

        void on() {
            if (!getTimer().isOn())
                announceTime();
            getTimer().on();

        }

        void off() {
            if (getTimer().isOn() && !getInProgress())
                announce(LanguageHelper.getString("core.players.countdown.stopped"));
            getTimer().off();
            reset();
        }

        private void announceTime() {
            announce(remaining + " " + LanguageHelper.getString("core.players.countdown.left"));
        }

        void reset() {
            remaining = SECONDS;
        }

        @Override
        protected void tick() {
            remaining--;
            if (remaining == 0) {
                if(hasReady())
                    start(GameStartTypeEnum.TIMER_UP);
                getTimer().off();
            }
            else {
                if (remaining % 10 == 0) {
                    announceTime();
                }
            }
        }
    }
}
