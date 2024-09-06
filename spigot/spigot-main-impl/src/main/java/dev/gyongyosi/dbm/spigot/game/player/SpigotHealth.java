package dev.gyongyosi.dbm.spigot.game.player;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.game.player.HealthStateEnum;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.exception.ImplementationException;
import dev.gyongyosi.dbm.main.game.player.HealthImpl;
import dev.gyongyosi.dbm.main.language.LanguageTextEnum;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException;
import dev.gyongyosi.dbm.spigot.game.player.effect.Effect;
import dev.gyongyosi.dbm.spigot.game.player.effect.EffectManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.Objects;

public class SpigotHealth extends HealthImpl {
    private final SpigotSurvivor survivor;
    private final DbmPlugin plugin;
    private final SpigotHookManager hookManager;
    private Effect effect = null;

    public SpigotHealth(SpigotSurvivor survivor, DbmPlugin plugin) {
        super(survivor);
        this.survivor = survivor;
        this.plugin = plugin;
        this.hookManager = new SpigotHookManager();
        SpigotHealManager healManager = new SpigotHealManager(survivor.getLogger(), survivor);
        setHookManager(hookManager);
        setHealManager(healManager);
        var effectTimer = survivor.getTrial().createToggleableTimer(0, 20);
        effectTimer.addRunnable(ToggleableEventTypeEnum.TICK, () -> {
            if (effect != null) {
                effect.tick(survivor.getLocation());
            }
        });
        effectTimer.on();
    }

    @Override
    protected void updatePlayer() throws ImplementationException {
        Player player = Bukkit.getPlayer(survivor.getId());
        if (player == null)
            throw new PlayerNotFoundException(survivor.getId());

        effect = EffectManager.getEffect(getState());

        if (isSelfHealAllowed())
            player.getInventory().setItemInOffHand(createRecoveryMelon());
        else
            player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));

        if (Objects.requireNonNull(getState()) == HealthStateEnum.DYING) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, Integer.MAX_VALUE, 5));
        } else {
            player.removePotionEffect(PotionEffectType.SLOWNESS);
        }
        survivor.updateBars();
    }

    private ItemStack createRecoveryMelon() {
        var item = new ItemStack(Material.GLISTERING_MELON_SLICE);
        var meta = item.getItemMeta();
        meta.setDisplayName(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_RECOVERY_NAME));
        meta.setLore(Arrays.asList(LanguageManager.getInstance().getString(LanguageTextEnum.SURVIVOR_RECOVERY_DESCRIPTION).split("\n")));
        meta.getPersistentDataContainer().set(plugin.getMelonKey(), PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    @Override
    protected void setPlayerOnGround() throws dev.gyongyosi.dbm.spigot.exception.PlayerNotFoundException {
        var player = Bukkit.getPlayer(survivor.getId());
        if (player == null)
            throw new PlayerNotFoundException(survivor.getId());
        player.setSwimming(true);
    }

    @Override
    public void setHealthy() {
        super.setHealthy();
        Player player = Bukkit.getPlayer(survivor.getId());
        assert player != null;
        player.setHealth(20f);
        player.setSaturation(1.5f);
        player.setFoodLevel(Math.round((survivor.getHealth().getBleedOutTimeLeft() + 0.0f) / HealthImpl.START_BLEED_OUT_VALUE * 17));
    }

    public int getSacrificeProgress() {
        return hookManager.getSacrificeProgress();
    }

    public int getHookCount() {
        return hookManager.getHookCount();
    }

    public final class SpigotHookManager extends HookManager {

        private SpigotHookManager() {
            super();
        }

        @Override
        protected void simulateDamage() throws ImplementationException {
            Player player = Bukkit.getPlayer(survivor.getId());
            if (player == null)
                throw new PlayerNotFoundException(survivor.getId());
            PacketContainer packet = ProtocolLibrary.getProtocolManager().createPacket(PacketType.Play.Server.ENTITY_STATUS);
            packet.getIntegers().write(0, player.getEntityId());
            packet.getBytes().write(0, (byte) 2);
            ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
        }

        @Override
        protected void updateHealthBar() throws ImplementationException {
            var player = Bukkit.getPlayer(survivor.getId());
            if (player == null)
                throw new PlayerNotFoundException(survivor.getId());
            float health = (20.0f - ((float) getSacrificeProgress() / HookManager.MAX_PROGRESS) * 20);
            player.setHealth(Math.min(health, 20.0f));
        }
    }
}