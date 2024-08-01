package dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;

public class IntRemoveEntityWriter implements RemoveEntityWriter {
    @Override
    public PacketContainer destroyEntityPacket(int entityId) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer deletePacket = pm.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        deletePacket.getIntegers().write(0, entityId);
        return deletePacket;
    }
}
