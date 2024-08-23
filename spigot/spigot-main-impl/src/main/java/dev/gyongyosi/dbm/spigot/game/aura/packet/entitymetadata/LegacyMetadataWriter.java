package dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.helper.spigot.util.SpigotConverter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class LegacyMetadataWriter implements MetadataWriter {

    private final Position auraPosition;

    public LegacyMetadataWriter(Position auraPosition) {
        this.auraPosition = auraPosition;
    }

    @Override
    public void createVisibilityPacket(int entityId, boolean value, PacketContainer packet) {
        var pl = getPlayerFromEntityId(entityId);
        byte b;
        WrappedDataWatcher watcher;
        if (pl != null) {
            watcher = WrappedDataWatcher.getEntityWatcher(pl).deepClone();
            b = watcher.getByte(0);

        } else {
            watcher = new WrappedDataWatcher();
            b = 0b00100000;
        }
        WrappedDataWatcher.Serializer serializer = WrappedDataWatcher.Registry.get(Byte.class);

        if (value)
            b |= 0b01000000;
        else
            b &= 0b10111111;
        watcher.setObject(0, serializer, b);
        packet.getWatchableCollectionModifier().write(0, watcher.getWatchableObjects());
    }

    @Override
    public PacketContainer createNoGravityPacket(int entityId, EntityType entityType) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer packet = pm.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getModifier().write(0, entityId);
        Entity e = Bukkit.getWorld(auraPosition.getWorldName()).spawnEntity(SpigotConverter.getInstance().toLocation(auraPosition), entityType);
        e.setGravity(false);
        e.setSilent(true);
        WrappedDataWatcher watcher = WrappedDataWatcher.getEntityWatcher(e).deepClone();
        watcher.setObject(4, true);
        watcher.setObject(5, true);
        packet.getWatchableCollectionModifier().write(0, watcher.getWatchableObjects());
        e.remove();
        return packet;
    }

    private Player getPlayerFromEntityId(int entityId) {
        var pl = Bukkit.getOnlinePlayers().stream().filter(p -> p.getEntityId() == entityId).findFirst();
        return pl.orElse(null);
    }
}
