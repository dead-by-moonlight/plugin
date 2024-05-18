package dev.gyongyosi.dbm.plugin.game.aura.packet.entitymetadata;

import com.comphenix.protocol.events.PacketContainer;

public interface MetadataWriter {
    void createVisibilityPacket(int entityId, boolean value, PacketContainer packet);

    PacketContainer createNoGravityPacket(int entityId);
}
