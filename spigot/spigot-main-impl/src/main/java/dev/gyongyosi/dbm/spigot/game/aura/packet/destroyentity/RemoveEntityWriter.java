package dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity;

import com.comphenix.protocol.events.PacketContainer;

public interface RemoveEntityWriter {
    PacketContainer destroyEntityPacket(int entityId);
}
