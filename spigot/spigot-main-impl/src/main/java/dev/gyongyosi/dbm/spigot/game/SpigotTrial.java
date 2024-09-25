package dev.gyongyosi.dbm.spigot.game;

import dev.gyongyosi.dbm.api.game.Hook;
import dev.gyongyosi.dbm.api.game.player.*;
import dev.gyongyosi.dbm.api.game.reason.DeathReasonEnum;
import dev.gyongyosi.dbm.api.game.reason.SkillCheckReason;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheckSpeedEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.game.sound.SoundSource;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObject;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.api.util.Pair;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import dev.gyongyosi.dbm.main.event.player.killer.modifiableevent.GetAxeEfficiencyEventImpl;
import dev.gyongyosi.dbm.main.event.player.survivor.SkillCheckInitEventImpl;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.exception.InvalidArenaException;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.game.PlayArena;
import dev.gyongyosi.dbm.main.game.TrialImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.menu.MenuItemImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkItemImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.KillerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.spigot.ArenaLoader;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.SettingsLoader;
import dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.spigot.exception.WorldNotFoundException;
import dev.gyongyosi.dbm.spigot.game.aura.AuraFactory;
import dev.gyongyosi.dbm.spigot.game.aura.ObjectSpigotAura;
import dev.gyongyosi.dbm.spigot.game.aura.PlayerSpigotAura;
import dev.gyongyosi.dbm.spigot.game.player.PlayerUtil;
import dev.gyongyosi.dbm.spigot.game.player.SpigotHealth;
import dev.gyongyosi.dbm.spigot.game.player.SpigotKiller;
import dev.gyongyosi.dbm.spigot.game.player.SpigotSurvivor;
import dev.gyongyosi.dbm.spigot.integration.VaultIntegration;
import dev.gyongyosi.dbm.spigot.language.SpigotLanguageTextEnum;
import dev.gyongyosi.dbm.spigot.util.BlockBackup;
import dev.gyongyosi.dbm.spigot.util.PlayerBackup;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;

import java.util.*;
import java.util.stream.Collectors;

public class SpigotTrial extends TrialImpl {
    public static final float KILLER_LUNGE_MOVEMENT_SPEED = 0.43125f;
    public static final float KILLER_MOVEMENT_SPEED = 0.2875f;
    public static final float NORMAL_MOVEMENT_SPEED = 0.2f;

    private static final String SCOREBOARD_TITLE = "§f\uD83C\uDF14 §6§lDead by Moonlight§r§f \uD83C\uDF16";

    private final DbmPlugin dbmPlugin;
    private final List<PlayerBackup> playerBackupList = new ArrayList<>();
    private final Map<UUID, DbmPlayerImpl> playerMap = new HashMap<>();
    private final Stack<BlockBackup> toRestoreStack = new Stack<>();
    private final Map<MenuImpl, Inventory> inventoryMap = new HashMap<>();
    private final int entityViewDistance;
    private BukkitTask toggleableTask;

    private static final int MAX_ENDGAME_COLLAPSE_PROGRESS = 120;
    private Toggleable endgameCollapseTimer;
    private BossBar endgameCollapseBar;
    private double endgameCollapseProgress = MAX_ENDGAME_COLLAPSE_PROGRESS;

    private Scoreboard scoreboard;
    private Team team;
    private Objective objective;

    public SpigotTrial(DbmPlugin dbmPlugin, Map<String, Object> arenaConfiguration) {
        super(dbmPlugin.getLogger(), arenaConfiguration, SettingsLoader.getOnboardingStatus().areTipsEnabled());
        this.dbmPlugin = Objects.requireNonNull(dbmPlugin);
        setLobbyManager(new SpigotLobbyManager());
        setVaultManager(new SpigotVaultManager());
        YamlConfiguration config = Bukkit.spigot().getConfig();
        entityViewDistance = config.getInt("world-settings.default.entity-tracking-range.other");
        setupLobbyScoreboard();
    }

    private void setupLobbyScoreboard() {
        scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        team = scoreboard.registerNewTeam("lobby");
        updateLobbyScoreboard();
    }

    @Override
    public void announce(Message message) {
        playerMap.keySet().forEach(p -> Objects.requireNonNull(Bukkit.getPlayer(p)).sendMessage(ChatColor.YELLOW + "[" + ChatColor.GREEN + "Dead by Moonlight" + ChatColor.YELLOW + "]" + ChatColor.WHITE + " : " + SpigotConverter.getInstance().toString(message)));
    }

    @Override
    public void announce(String message) {
        playerMap.keySet().forEach(p -> Objects.requireNonNull(Bukkit.getPlayer(p)).sendMessage(ChatColor.YELLOW + "[" + ChatColor.GREEN + "Dead by Moonlight" + ChatColor.YELLOW + "]" + ChatColor.WHITE + " : " + message));
    }

    @Override
    public Optional<SkillCheck> createSkillCheck(Survivor survivor, SkillCheckReason reason, int goodSize, SkillCheckSpeedEnum speed) {
        if (goodSize > 16)
            throw new IllegalArgumentException("Good size cannot be greater than 16");
        SpigotSkillCheck sc = new SpigotSkillCheck(dbmPlugin, survivor.getId(), goodSize, speed, createToggleableTimer(0, speed.getDelay()));
        SkillCheckInitEventImpl e = new SkillCheckInitEventImpl(survivor, reason, sc);
        runEvent(e);
        if (e.isCancelled())
            return Optional.empty();
        return Optional.of(sc);
    }

    public void joinGame(Player player) {
        if (!contains(player.getUniqueId()) && !getInProgress() && dbmPlugin.getGame(player.getUniqueId()).isEmpty() && !isFull()) {
            playerBackupList.add(new PlayerBackup(player.getUniqueId()));
            player.teleport(SpigotConverter.getInstance().toLocation(getLobbyCoordinate()).setDirection(player.getLocation().getDirection()));
            player.setGameMode(GameMode.SURVIVAL);
            player.setExp(0);
            player.setLevel(0);
            player.getInventory().clear();
            for (PotionEffect effect : new ArrayList<>(player.getActivePotionEffects())) {
                player.removePotionEffect(effect.getType());
            }
            SurvivorImpl s = new SpigotSurvivor(dbmPlugin, player.getUniqueId(), this);
            var aura = AuraFactory.getInstance().instantiatePlayerSpigotAura(s);
            s.setAura(aura);
            joinGame(s);
            player.setWalkSpeed(NORMAL_MOVEMENT_SPEED);
            playerMap.put(player.getUniqueId(), s);
            addTeam(player);
            refreshLobbySidebar();
            player.sendMessage("§d=====================================================");
            player.sendMessage("                        §lDead by Moonlight§r");
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_JOIN_TIP));
            player.sendMessage("\n§d=====================================================");
        } else if (getInProgress())
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_INPROGRESS));
        else if (contains(player.getUniqueId()))
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_INGAME));
        else if (dbmPlugin.getGame(player.getUniqueId()).isPresent())
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_INANOTHERGAME));
        else if (isFull())
            player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_ARENAFULL));
    }

    private ItemStack[] makePlayerInventory(boolean isKiller) {
        ItemStack team = new ItemStack(Material.TRAPPED_CHEST);
        var im = Objects.requireNonNull(team.getItemMeta());
        im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_CHANGETEAM));
        team.setItemMeta(im);
        ItemStack perkList = new ItemStack(Material.CHEST);
        im = perkList.getItemMeta();
        assert im != null;
        im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_PERKLIST));
        perkList.setItemMeta(im);
        ItemStack emptySlot = new ItemStack(Material.BOOK);
        im = Objects.requireNonNull(emptySlot.getItemMeta());
        im.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_EMPTYSLOT));
        emptySlot.setItemMeta(im);
        return new ItemStack[]{team, getBook(isKiller), perkList, null, null, null, null, new ItemStack(Material.AIR), new ItemStack(Material.AIR)};
    }

    private ItemStack getBook(boolean isKiller) {
        var book = new ItemStack(Material.WRITTEN_BOOK);
        var bookMeta = (BookMeta) book.getItemMeta();
        bookMeta.setAuthor("Kikikan");
        var title = isKiller ?
                LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_BOOK_KILLER_TITLE)
                : LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_BOOK_SURVIVOR_TITLE);
        bookMeta.setDisplayName(title);
        bookMeta.setTitle(title);
        var contents = isKiller ?
                LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_BOOK_KILLER_CONTENT)
                : LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_BOOK_SURVIVOR_CONTENT);
        var lines = contents.split("\n");
        int page = 1;
        for (int i = 0; i < lines.length; i+=14) {
            StringBuilder pageContent = new StringBuilder();
            for (int j = i; j < i + 14 && j < lines.length; j++) {
                pageContent.append(lines[j]).append("\n");
            }
            bookMeta.addPage("");
            bookMeta.setPage(page++, pageContent.toString());
        }
        book.setItemMeta(bookMeta);
        return book;
    }

    public boolean switchTeam(Player player) {
        PlayerSpigotAura spigotPlayerAura;
        if (isKiller(player.getUniqueId())) {
            leaveGame((KillerImpl) getKiller().orElseThrow());
            var survivor = new SpigotSurvivor(dbmPlugin, player.getUniqueId(), this);
            spigotPlayerAura = AuraFactory.getInstance().instantiatePlayerSpigotAura(survivor);
            survivor.setAura(spigotPlayerAura);
            joinGame(survivor);
            player.setWalkSpeed(NORMAL_MOVEMENT_SPEED);
            refreshLobbySidebar();
            return true;
        } else if (isSurvivor(player.getUniqueId()) && getKiller().isEmpty()) {
            leaveGame(getSurvivor(player.getUniqueId()));
            var killer = new SpigotKiller(dbmPlugin, player.getUniqueId(), this);
            joinGame(killer);
            spigotPlayerAura = AuraFactory.getInstance().instantiatePlayerSpigotAura(killer);
            killer.setAura(spigotPlayerAura);
            player.setWalkSpeed(KILLER_MOVEMENT_SPEED);
            refreshLobbySidebar();
            return true;
        }
        return false;
    }

    public void leaveGame(Player player) {
        clearAurasFromPlayer(player);

        if (isKiller(player.getUniqueId())) {
            if (!leaveGame(getKillerImpl().orElseThrow()))
                player.sendMessage("There was an error while leaving the game.");
        } else {
            Optional<SurvivorImpl> optionalSurvivor = getSurvivorImpls().stream().filter(s -> s.getId().equals(player.getUniqueId())).findFirst();
            if (optionalSurvivor.isPresent() && (!leaveGame(optionalSurvivor.get())))
                player.sendMessage("There was an error while leaving the game.");
        }

        player.setWalkSpeed(NORMAL_MOVEMENT_SPEED);
        removeTeam(player);
        PlayerBackup e = null;
        for (PlayerBackup pb : playerBackupList) {
            if (pb.uuid.equals(player.getUniqueId())) {
                e = pb;
                break;
            }
        }
        if (e == null)
            throw new IllegalStateException();
        playerBackupList.remove(e);
        e.restore();
        player.sendMessage(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_LEFT));
        playerMap.remove(player.getUniqueId());
    }

    private void clearAurasFromPlayer(Player player) {
        DbmPlayer dbmPlayer;
        if (isKiller(player.getUniqueId()))
            dbmPlayer = getKiller().orElseThrow();
        else
            dbmPlayer = getSurvivor(player.getUniqueId());

        if (arena != null) {
            arena.getWorldObjectList().stream().map(WorldObject::getAura).map(a -> (ObjectSpigotAura) a).forEach(a -> a.playerLeftDistance(dbmPlayer));
            arena.getHookList().stream().map(Hook::getAura).map(a -> (ObjectSpigotAura) a).forEach(a -> a.playerLeftDistance(dbmPlayer));
        }

        getSurvivors().stream().map(Survivor::getAura).map(a -> (PlayerSpigotAura)a).forEach(a -> a.removePlayer(dbmPlayer));
        getKiller().map(Killer::getAura).map(a -> (PlayerSpigotAura)a).ifPresent(a -> a.removePlayer(dbmPlayer));
    }

    private boolean isKiller(UUID uuid) {
        return getKiller().map(killer -> killer.getId().equals(uuid)).orElse(false);
    }

    private boolean isSurvivor(UUID uuid) {
        return getSurvivors().stream().anyMatch(s -> s.getId().equals(uuid));
    }

    private SurvivorImpl getSurvivor(UUID uuid) {
        return getSurvivorImpls().stream().filter(s -> s.getId().equals(uuid)).findFirst().orElseThrow();
    }

    @Override
    protected PlayArena createArena() throws InvalidArenaException {
        var map = ArenaLoader.getArenaConfiguration(getArenaName());
        return new SpigotPlayArena(dbmPlugin, map, getSurvivors().size(), this);
    }

    @Override
    protected void finishStartArena() {
        arena.getWorldObjectList().stream().map(w -> (WorldObjectImpl<?>) w).forEach(this::worldObjectInit);
        arena.getHookList().forEach(this::initHookAura);
        toggleableTask = Bukkit.getScheduler().runTaskTimer(dbmPlugin, this::tick, 0, 1);
        getSpigotSurvivors().forEach(this::updateObjectAuras);
        getSpigotKiller().ifPresent(this::updateObjectAuras);
        getSpigotSurvivors().stream().map(DbmPlayer::getId).map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(this::removeTeam);
        getSpigotKiller().map(DbmPlayer::getId).map(Bukkit::getPlayer).ifPresent(this::removeTeam);
        team.unregister();
        team = null;
        objective.unregister();
        objective = null;
        scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        team = scoreboard.registerNewTeam(arena.getName());
        team.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.NEVER);
        getSpigotSurvivors().stream().map(DbmPlayer::getId).map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(this::addTeam);
        getSpigotKiller().map(DbmPlayer::getId).map(Bukkit::getPlayer).ifPresent(this::addTeam);
        updateObjectivesDisplay();
    }

    private void addTeam(Player player) {
        player.setScoreboard(scoreboard);
        team.addEntry(player.getName());

    }

    private void removeTeam(Player player) {
        if (team != null)
            team.removeEntry(player.getName());
        player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
    }

    @Override
    protected void addSpectator(Survivor survivor) throws ImplementationException {
        var player = Bukkit.getPlayer(survivor.getId());
        if (player == null)
            throw new PlayerNotFoundException(survivor.getId());
        player.setGameMode(GameMode.SPECTATOR);
    }

    private void tick() {
        toggleableTick();
        soundSourceTick();
    }

    @Override
    protected void playSound(SoundSource soundSource) {
        for (var dbmPlayer : soundSource.getAudibleFor()) {
            var player = Bukkit.getPlayer(dbmPlayer.getId());
            if (player != null) {
                var location = SpigotConverter.getInstance().toLocation(soundSource.getPosition());
                if (soundSource.getRange() == 0) {
                    player.playSound(location, SpigotConverter.getInstance().toSound(soundSource.getType()), SoundCategory.MASTER, (float) soundSource.getVolume(), 1);
                } else if (player.getLocation().distance(location) <= soundSource.getRange()) {
                    player.playSound(location, SpigotConverter.getInstance().toSound(soundSource.getType()), SoundCategory.MASTER, (float) (Math.max(0, 1 - (player.getLocation().distance(location) / soundSource.getRange())) * soundSource.getVolume()), 1);
                }
            }
        }
    }

    @Override
    protected void showEndgameCollapse() throws ImplementationException {
        endgameCollapseBar = Bukkit.createBossBar(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.PLAYERS_ENDGAME), BarColor.RED, BarStyle.SOLID, BarFlag.DARKEN_SKY);
        ImplementationException e = null;
        for (var s : getSurvivorImpls()) {
            var player = Bukkit.getPlayer(s.getId());
            if (player == null) {
                e = new PlayerNotFoundException(s.getId());
                continue;
            }
            endgameCollapseBar.addPlayer(player);
        }
        var optK = getKillerImpl();
        if (optK.isPresent()) {
            var player = Bukkit.getPlayer(optK.get().getId());
            if (player == null) {
                e = new PlayerNotFoundException(optK.get().getId());
            } else {
                endgameCollapseBar.addPlayer(player);
            }
        }
        endgameCollapseBar.setVisible(true);
        endgameCollapseTimer = this.createToggleableTimer(0, 20);
        endgameCollapseTimer.addRunnable(ToggleableEventTypeEnum.TICK, this::endgameCollapseTick);
        endgameCollapseTimer.on();
        for (var p : playerMap.values()) {
            var sound = this.createSoundSource(SoundEffectTypeEnum.END_GAME_COLLAPSE_START, List.of(p), p.getLocation(), 0, 1, 0);
            sound.on();
        }

        if (e != null)
            throw e;
    }

    private void endgameCollapseTick() {
        double addProgress = getSurvivorsWithState(HealthStateEnum.DYING, HealthStateEnum.ON_KILLER, HealthStateEnum.ON_HOOK).isEmpty() ? 1 : 0.5;
        endgameCollapseProgress -= addProgress;
        if (endgameCollapseProgress > 0)
            endgameCollapseBar.setProgress(endgameCollapseProgress / MAX_ENDGAME_COLLAPSE_PROGRESS);
        else {
            var aliveSurvivors = getSurvivorsWithState(HealthStateEnum.HEALTHY, HealthStateEnum.INJURED, HealthStateEnum.DEEP_WOUND, HealthStateEnum.DYING, HealthStateEnum.ON_KILLER, HealthStateEnum.ON_HOOK);
            if (!aliveSurvivors.isEmpty()) {
                getKiller().ifPresent(k -> k.addPoints(PointCategoryEnum.SACRIFICE, 500, LanguageManager.getInstance().getString(LanguageTextEnum.POINTS_TIMEUP), true));
                announce(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_ANNOUNCE_TIMEUP));
            }
            aliveSurvivors.forEach(s -> s.getHealth().setDead(null, DeathReasonEnum.SACRIFICED));
        }
    }

    private void initHookAura(Hook hook) {
        var h = (HookImpl) hook;
        var playerPos = h.getPlayerPosition();
        var auraPos = new Position(playerPos.getWorldName(), playerPos.getX().doubleValue(), playerPos.getY().doubleValue() + 1.5, playerPos.getZ().doubleValue(), playerPos.getYaw(), playerPos.getPitch());
        h.setAura(AuraFactory.getInstance().instantiateObjectSpigotAura(h, auraPos));
    }

    private void worldObjectInit(WorldObjectImpl<?> worldObjectImpl) {
        BlockCoordinate bc = worldObjectImpl.getBlockCoordinate();
        Position auraPosition = new Position(bc.getWorldName(), bc.getX().doubleValue() + 0.5, bc.getY().doubleValue(), bc.getZ().doubleValue() + 0.5, 0, 0);
        worldObjectImpl.setAura(AuraFactory.getInstance().instantiateObjectSpigotAura(worldObjectImpl.getCore(), auraPosition));
    }

    @Override
    public void cleanUp() {
        toggleableTask.cancel();
        arena.getWorldObjectList().stream().map(WorldObject::getAura).map(a -> (ObjectSpigotAura) a).forEach(ObjectSpigotAura::cleanUp);
        arena.getHookList().stream().map(Hook::getAura).map(a -> (ObjectSpigotAura) a).forEach(ObjectSpigotAura::cleanUp);
        inventoryMap.clear();
        while (!toRestoreStack.isEmpty()) {
            var b = toRestoreStack.pop();
            b.restore();
        }
        if (endgameCollapseBar != null) {
            endgameCollapseBar.removeAll();
            endgameCollapseBar = null;
            endGame = false;
        }
        endgameCollapseProgress = MAX_ENDGAME_COLLAPSE_PROGRESS;
        getSpigotSurvivors().stream()
                .map(DbmPlayer::getId)
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> {
                    p.setGameMode(GameMode.SURVIVAL);
                    p.removePotionEffect(PotionEffectType.SLOWNESS);
                    p.removePotionEffect(PotionEffectType.BLINDNESS);
                    p.removePotionEffect(PotionEffectType.DOLPHINS_GRACE);
                    removeTeam(p);
                });
        getSpigotKiller().stream()
                .map(DbmPlayer::getId)
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .forEach(p -> {
                    p.setGameMode(GameMode.SURVIVAL);
                    p.removePotionEffect(PotionEffectType.SLOWNESS);
                    p.removePotionEffect(PotionEffectType.BLINDNESS);
                    p.removePotionEffect(PotionEffectType.DOLPHINS_GRACE);
                    removeTeam(p);
                });

        VaultIntegration.addBalance(dbmPlugin, this);

        setupLobbyScoreboard();
        getSpigotSurvivors().stream().map(DbmPlayer::getId).map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(this::addTeam);
        getSpigotKiller().map(DbmPlayer::getId).map(Bukkit::getPlayer).ifPresent(this::addTeam);
    }

    @Override
    protected void announcePoints(){
        List<TextComponent> message = new ArrayList<>();
        message.add(new TextComponent(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_RESULTS)));
        for (SpigotSurvivor survivor : getSpigotSurvivors()){
            List<Double> points = survivor.getPoints();
            TextComponent textComponent = new TextComponent((survivor.getHealth().getState() == HealthStateEnum.ESCAPED ? ChatColor.GREEN : ChatColor.RED) + "" + ChatColor.UNDERLINE + survivor.getDisplayName() + ChatColor.RESET + ChatColor.WHITE + ": " + points.get(0) + " + " + points.get(1) + " + " + points.get(2) + " + " + points.get(3) + " = " + points.get(4));
            getEndGameText(survivor, textComponent);
            message.add(textComponent);
        }
        var optK = getSpigotKiller();
        if (optK.isPresent()) {
            var killer = optK.get();
            List<Double> points = killer.getPoints();
            TextComponent textComponent = new TextComponent(ChatColor.GRAY + "" + ChatColor.UNDERLINE + killer.getDisplayName() + ChatColor.RESET + ChatColor.WHITE + ": " + points.get(0) + " + " + points.get(1) + " + " + points.get(2) + " + " + points.get(3) + " = " + points.get(4));
            getEndGameText(killer, textComponent);
            message.add(textComponent);
        }
        sendAll(message);
    }

    private void getEndGameText(DbmPlayer player, TextComponent textComponent){
        var perks = player.getPerks().stream().toList();
        TextComponent[] components = new TextComponent[perks.size() + 1];
        if (!perks.isEmpty()) {
            components[0] = new TextComponent(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_PERKS_YES));
            for (int i = 0; i < perks.size(); i++){
                components[i+1] = new TextComponent("\n" + ChatColor.GREEN + perks.get(i).getDisplayName());
            }
        }
        else {
            components[0] = new TextComponent(LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_PERKS_NO));
        }
        textComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, components));
    }

    private void sendAll(List<TextComponent> list){
        getSurvivors().stream().map(DbmPlayer::getId).map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(p ->
                list.forEach(msg -> p.spigot().sendMessage(msg)));
        getKiller().map(DbmPlayer::getId).map(Bukkit::getPlayer).ifPresent(p ->
                list.forEach(msg -> p.spigot().sendMessage(msg)));
    }

    //region Object Aura
    public void updateObjectAuras(DbmPlayerImpl dbmPlayerImpl) {
        getArena().getWorldObjectList().stream().map(w -> (WorldObjectImpl<?>) w).forEach(
                w -> updateWorldObjectAuraForPlayer(w, dbmPlayerImpl)
        );
        getArena().getHookList().forEach(h -> updateHookAuraForPlayer(h, dbmPlayerImpl));
    }

    private void updateWorldObjectAuraForPlayer(WorldObjectImpl<?> w, DbmPlayerImpl dbmPlayerImpl) {
        ObjectSpigotAura a = (ObjectSpigotAura) w.getAura();
        boolean inNow = dbmPlayerImpl.getLocation().distance(w.getBlockCoordinate().toPosition()) < entityViewDistance;
        boolean wasIn = a.isPlayerInDistance(dbmPlayerImpl);
        if (inNow == wasIn)
            return;
        if (inNow)
            a.playerInDistance(dbmPlayerImpl);
        else
            a.playerLeftDistance(dbmPlayerImpl);
    }

    private void updateHookAuraForPlayer(Hook h, DbmPlayerImpl dbmPlayerImpl) {
        var a = (ObjectSpigotAura) h.getAura();
        boolean inNow = dbmPlayerImpl.getLocation().distance(h.getPlayerPosition()) < entityViewDistance;
        boolean wasIn = a.isPlayerInDistance(dbmPlayerImpl);
        if (inNow == wasIn)
            return;
        if (inNow)
            a.playerInDistance(dbmPlayerImpl);
        else
            a.playerLeftDistance(dbmPlayerImpl);
    }
    //endregion


    @Override
    protected int getMinimumSurvivorAmount() {
        return (int) ArenaLoader.getArenaConfiguration(getArenaName()).get("players.minimumSurvivors");
    }

    @Override
    protected void setGameBaseInventory(DbmPlayerImpl dbmPlayerImpl) throws ImplementationException {
        var player = Bukkit.getPlayer(dbmPlayerImpl.getId());
        if (player == null)
            throw new PlayerNotFoundException(dbmPlayerImpl.getId());
        PlayerInventory pi = player.getInventory();
        pi.remove(Material.ENDER_CHEST);
        pi.remove(Material.DIAMOND_SWORD);
        pi.remove(Material.CHEST);
        pi.remove(Material.WRITTEN_BOOK);
        pi.setItem(8, null);
        pi.setItem(0, null);

        if (dbmPlayerImpl instanceof Killer) {
            pi.setItemInOffHand(getWeapon());
            pi.setItem(0, getAxe());
        }

        int slot = 3;
        for (var p : dbmPlayerImpl.getPerks()) {
            pi.setItem(slot++, SpigotConverter.getInstance().toItemStack(p.getPerkItem()));
        }
        for (int i = slot; i < 7; i++) {
            if (Objects.requireNonNull(pi.getItem(i)).getType() == Material.BOOK) {
                pi.setItem(i, null);
            }
        }
    }

    @Override
    protected void setLobbyInventory(DbmPlayerImpl dbmPlayer) throws ImplementationException {
        var player = Bukkit.getPlayer(dbmPlayer.getId());
        if (player == null)
            throw new PlayerNotFoundException(dbmPlayer.getId());
        player.getInventory().setContents(makePlayerInventory(dbmPlayer instanceof Killer));
        PlayerUtil.updatePerkItems(dbmPlayer);
        dbmPlayer.setReady(false);
    }

    @Override
    protected void refreshLobbySidebar() {
        updateLobbyScoreboard();
    }

    public void updateLobbyScoreboard() {
        if (!getInProgress()) {
            if (objective != null)
                objective.unregister();
            objective = scoreboard.registerNewObjective(getArenaName(), Criteria.DUMMY, SCOREBOARD_TITLE, RenderType.INTEGER);
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            int index = 0;
            for (var s : getSurvivorImpls()) {
                objective.getScore("| " + s.getDisplayName() + " " + getReadyTag(s.getReady())).setScore(index++);
            }
            var optK = getKillerImpl();
            if (optK.isPresent()) {
                var k = optK.get();
                if (!getSurvivors().isEmpty())
                    objective.getScore(" ").setScore(index++);
                objective.getScore("| " + k.getDisplayName() + " " + getReadyTag(k.getReady())).setScore(index++);
            }
            objective.getScore("  ").setScore(index++);
            objective.getScore("| " + LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_COUNTDOWN_SCOREBOARD)  + ": §e" + getRemainingCountdown()).setScore(index++);
            objective.getScore("| " + LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_SCOREBOARD_ARENANAME) + ": §9" + getArenaName()).setScore(index++);
            objective.getScore("   ").setScore(index);
        }
    }

    private String getReadyTag(boolean isReady) {
        if (isReady)
            return "§a[✔]";
        else
            return "§c[❌]";
    }

    @Override
    public void updateObjectivesDisplay() {
        if (scoreboard != null) {
            if (objective != null)
                objective.unregister();
            objective = scoreboard.registerNewObjective(getArenaName(), Criteria.DUMMY, SCOREBOARD_TITLE, RenderType.INTEGER);
            objective.setDisplaySlot(DisplaySlot.SIDEBAR);
            int index = 0;
            for (var s : getSurvivors()) {
                objective.getScore(getObjectiveForSurvivor(s)).setScore(index++);
            }

            var optK = getKillerImpl();
            if (optK.isPresent()) {
                var k = optK.get();
                if (!getSurvivors().isEmpty())
                    objective.getScore(" ").setScore(index++);
                objective.getScore("| " + k.getDisplayName() + " " + getReadyTag(k.getReady())).setScore(index++);
            }

            for (var e : getObjectivesMap().entrySet()) {
                objective.getScore(e.getKey()).setScore(e.getValue());
            }
            if (arena != null) {
                var repairAmount = (int) arena.getWorldObjectsOfType(Generator.class).stream().findFirst().orElseThrow().getGlobalConfigMap().get("repairAmount");
                repairAmount -= (int) arena.getWorldObjectsOfType(Generator.class).stream().filter(g -> g.getCore().isDone()).count();
                objective.getScore("| " + LanguageManager.getInstance().getString(LanguageTextEnum.PLAYERS_SCOREBOARD_GENERATOR)).setScore(repairAmount);
            }
            getSpigotSurvivors().forEach(s -> {
                String color = "";
                switch (s.getHealth().getState()) {
                    case HEALTHY:
                        color += ChatColor.GREEN;
                        break;
                    case INJURED:
                        color += ChatColor.YELLOW;
                        break;
                    case DEEP_WOUND:
                        color += ChatColor.LIGHT_PURPLE;
                        break;
                    case DYING:
                        color += ChatColor.RED;
                        break;
                    case ON_KILLER:
                        color += ChatColor.GRAY;
                        break;
                    case ON_HOOK:
                        color += ChatColor.DARK_RED;
                        break;
                    case ESCAPED:
                        color += ChatColor.GOLD;
                        break;
                    case DEAD:
                        color += ChatColor.STRIKETHROUGH;
                        break;
                }
                Player p = Bukkit.getPlayer(s.getId());
                int score;
                switch (s.getHealth().getState()) {
                    case DYING -> score = s.getHealth().getBleedOutTimeLeft();
                    case DEEP_WOUND -> score = s.getHealth().getDeepWoundTimeLeft();
                    case ON_HOOK -> score = SpigotHealth.SpigotHookManager.MAX_PROGRESS - ((SpigotHealth)s.getHealth()).getSacrificeProgress();
                    default -> score = 2 - p.getLevel() + (s.getHealth().getState() == HealthStateEnum.DEAD ? 1 : 0);
                }
                objective.getScore(color + s.getDisplayName()).setScore(score);
            });
            Optional<Killer> k = getKiller();
            if (k.isPresent()) {
                int points = getSurvivors().stream().mapToInt(s -> 2 - Bukkit.getPlayer(s.getId()).getPlayer().getLevel() + (s.getHealth().getState() == HealthStateEnum.DEAD ? 1 : 0)).sum();
                objective.getScore(ChatColor.DARK_PURPLE + k.get().getDisplayName()).setScore(points);
            }
        }
    }

    private String getObjectiveForSurvivor(Survivor s) {
        String result = (s.getHealth().getState().isInGame() ? "" : ChatColor.STRIKETHROUGH.toString())
                + "| " + getHealthStateColor(s.getHealth().getState()) + s.getDisplayName() + " "
                + ChatColor.DARK_GRAY + "[" + getHealthStateColor(s.getHealth().getState()) +
                getHealthStateTag(s.getHealth().getState()) + ChatColor.DARK_GRAY + "]"
                + getHealthStateColor(s.getHealth().getState());
        switch (s.getHealth().getState()) {
            case DYING -> result += " " + s.getHealth().getBleedOutTimeLeft();
            case DEEP_WOUND -> result += " " + s.getHealth().getDeepWoundTimeLeft();
            case ON_HOOK -> result += " " + (SpigotHealth.SpigotHookManager.MAX_PROGRESS - ((SpigotHealth)s.getHealth()).getSacrificeProgress());
        }
        return result;
    }

    private ChatColor getHealthStateColor(HealthStateEnum state) {
        switch (state) {
            case HEALTHY -> {
                return ChatColor.GREEN ;
            }
            case INJURED -> {
                return ChatColor.YELLOW;
            }
            case DEEP_WOUND -> {
                return ChatColor.LIGHT_PURPLE;
            }
            case DYING -> {
                return ChatColor.RED;
            }
            case ON_KILLER -> {
                return ChatColor.GRAY;
            }
            case ON_HOOK -> {
                return ChatColor.DARK_RED;
            }
            case ESCAPED -> {
                return ChatColor.DARK_GREEN;
            }
            case DEAD -> {
                return ChatColor.DARK_GRAY;
            }
            default -> throw new IllegalArgumentException("Unknown health state: " + state);
        }
    }

    private String getHealthStateTag(HealthStateEnum state) {
        switch (state) {
            case HEALTHY -> {
                return "♥";
            }
            case INJURED -> {
                return "♡";
            }
            case DEEP_WOUND -> {
                return "\uD83D\uDDE1";
            }
            case DYING -> {
                return "\uD83D\uDC94";
            }
            case ON_KILLER -> {
                return "\uD83C\uDF92";
            }
            case ON_HOOK -> {
                return "\uD83E\uDE9D";
            }
            case ESCAPED -> {
                return "\uD83D\uDC5F";
            }
            case DEAD -> {
                return "\uD83D\uDC80";
            }
            default -> throw new IllegalArgumentException("Unknown health state: " + state);
        }
    }

    private ItemStack getAxe() {
        ItemStack axe = new ItemStack(Material.IRON_AXE, 1);
        ItemMeta c = Bukkit.getItemFactory().getItemMeta(Material.IRON_AXE);
        if (c == null)
            throw new NullPointerException();
        c.setDisplayName(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_AXE_NAME));
        c.setLore(Arrays.asList(LanguageManager.getInstance().getString(SpigotLanguageTextEnum.KILLER_AXE_LORE).split("\n")));
        c.setUnbreakable(true);
        NamespacedKey key = dbmPlugin.getAxeKey();
        c.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        var e = new GetAxeEfficiencyEventImpl(getKillerImpl().orElseThrow());
        runEvent(e);
        var res = Math.clamp(Math.round(e.calculateResult()), 0, 5);
        c.addEnchant(Enchantment.EFFICIENCY, res, true);

        axe.setItemMeta(c);
        return axe;
    }

    private ItemStack getWeapon() {
        ItemStack weapon = new ItemStack(Material.DIAMOND_SWORD, 1);
        ItemMeta meta = Bukkit.getItemFactory().getItemMeta(Material.DIAMOND_SWORD);
        if (meta == null)
            throw new NullPointerException();
        meta.getPersistentDataContainer().set(dbmPlugin.getWeaponKey(), PersistentDataType.BYTE, (byte) 1);
        weapon.setItemMeta(meta);
        return weapon;
    }

    public Set<SpigotSurvivor> getSpigotSurvivors() {
        return getSurvivorImpls().stream().map(s -> (SpigotSurvivor) s).collect(Collectors.toSet());
    }

    public Optional<SpigotKiller> getSpigotKiller() {
        return Optional.ofNullable((SpigotKiller) getKillerImpl().orElse(null));
    }

    public void addRecoverBlock(Block block) {
        BlockBackup bp = new BlockBackup(block);
        toRestoreStack.push(bp);
    }

    public Inventory getInventory(MenuImpl menuImpl) {
        inventoryMap.computeIfAbsent(menuImpl, SpigotConverter.getInstance()::toInventory);
        return inventoryMap.get(menuImpl);
    }

    @Override
    protected void updateMenus() {
        for (var menu : inventoryMap.keySet()) {
            if (menu.isChanged()) {
                refreshMenu(menu);
                menu.resetChanged();
            }
        }
    }

    @Override
    protected void updatePerkItems() {
        if (!getInProgress())
            throw new IllegalStateException("MI A FASZ?");
        getSpigotSurvivors().forEach(this::updatePerkItem);
        getKiller().ifPresent(this::updatePerkItem);
    }

    private void updatePerkItem(DbmPlayer player) {
        var iter = player.getPerks().iterator();
        for (int i = 3; i < 7 && iter.hasNext(); i++) {
            var pi = (PerkItemImpl) iter.next().getPerkItem();
            if (pi.isChanged()) {
                Bukkit.getPlayer(player.getId()).getInventory().setItem(i, SpigotConverter.getInstance().toItemStack(pi));
                pi.resetChanged();
            }
        }
    }

    private void refreshMenu(MenuImpl menuImpl) {
        Inventory inv = inventoryMap.get(menuImpl);
        for (int i = 0; i < menuImpl.getSize(); i++) {
            var menuItem = menuImpl.getMenuItem(i);
            if (menuItem == null || ((MenuItemImpl) menuItem).isChanged()) {
                inv.setItem(i, SpigotConverter.getInstance().toItemStack(menuItem));
            }
        }
    }

    private class SpigotLobbyManager extends LobbyManager {
        private final List<Runnable> runnables = new ArrayList<>();
        private boolean isOn = false;

        public SpigotLobbyManager() {
            // TODO: Remove this timer on Arena removal
            Bukkit.getScheduler().runTaskTimer(dbmPlugin, this::tick, 0, 20);
        }

        private void tick() {
            if (isOn)
                runnables.forEach(Runnable::run);
        }

        @Override
        protected Toggleable createTimer() {
            return new Toggleable() {

                @Override
                public void on() {
                    isOn = true;
                }

                @Override
                public void off() {
                    isOn = false;
                }

                @Override
                public boolean isOn() {
                    return isOn;
                }

                @Override
                public void reset() {
                    throw new UnsupportedOperationException("This Toggleable cannot be reset.");
                }

                @Override
                public boolean isTimer() {
                    return true;
                }

                @Override
                public List<Pair<Integer, Runnable>> getRunnableList(ToggleableEventTypeEnum toggleableEventTypeEnum) {
                    return List.of();
                }

                @Override
                public int addRunnable(ToggleableEventTypeEnum toggleableEventTypeEnum, Runnable runnable, int i) {
                    runnables.add(runnable);
                    return 0;
                }

                @Override
                public Runnable removeRunnable(int i) {
                    return null;
                }
            };
        }
    }

    private class SpigotVaultManager extends VaultManager {
        public SpigotVaultManager() {
            super();
        }

        @Override
        protected void displayBlock(BlockCoordinate blockCoordinate) throws ImplementationException {
            var location = SpigotConverter.getInstance().toLocation(blockCoordinate);
            var world = location.getWorld();
            if (world == null)
                throw new WorldNotFoundException(location);
            world.spawnParticle(Particle.BLOCK_MARKER, location.getX() + 0.5, location.getY() + 1.5, location.getZ() + 0.5, 1, Bukkit.createBlockData(Material.BARRIER));
        }
    }
}
