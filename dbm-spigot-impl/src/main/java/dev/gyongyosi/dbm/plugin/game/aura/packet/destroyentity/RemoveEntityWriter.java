package dev.gyongyosi.dbm.plugin.game.aura.packet.destroyentity;

import com.comphenix.protocol.events.PacketContainer;

public interface RemoveEntityWriter {
    PacketContainer destroyEntityPacket(int entityId);
}
