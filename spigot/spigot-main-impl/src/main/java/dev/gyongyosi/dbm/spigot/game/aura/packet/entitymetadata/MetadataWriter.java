package dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata;

import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.entity.EntityType;

public interface MetadataWriter {
    void createVisibilityPacket(int entityId, boolean value, PacketContainer packet);

    PacketContainer createNoGravityPacket(int entityId, EntityType entityType);
}
