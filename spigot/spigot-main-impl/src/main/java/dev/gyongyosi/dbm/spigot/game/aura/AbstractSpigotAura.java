package dev.gyongyosi.dbm.spigot.game.aura;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.AuraImpl;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.game.worldobject.WorldObjectImpl;
import org.bukkit.Bukkit;

public abstract class AbstractSpigotAura extends AuraImpl {

    protected AbstractSpigotAura(DbmPlayer owner) {
        super(owner);
    }

    protected AbstractSpigotAura(WorldObjectImpl<?> owner) {
        super(owner);
    }

    protected AbstractSpigotAura(HookImpl owner) {
        super(owner);
    }

    @Override
    protected final void showAuraToPlayer(DbmPlayer player) {
        setEntityAuraVisibility(player, getEntityId(), true);
    }

    @Override
    protected final void hideAuraFromPlayer(DbmPlayer player) {
        setEntityAuraVisibility(player, getEntityId(), false);
    }

    private void setEntityAuraVisibility(DbmPlayer see, int entityId, boolean value) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer packet = pm.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getModifier().write(0, entityId);
        createVisibilityPacket(see, entityId, value, packet);
        pm.sendServerPacket(Bukkit.getPlayer(see.getId()), packet);
    }

    protected abstract int getEntityId();

    protected abstract void createVisibilityPacket(DbmPlayer player, int entityId, boolean value, PacketContainer packet);
}
