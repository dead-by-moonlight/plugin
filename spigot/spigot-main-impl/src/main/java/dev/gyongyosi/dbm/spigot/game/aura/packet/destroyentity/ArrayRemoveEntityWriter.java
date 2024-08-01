package dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;

public class ArrayRemoveEntityWriter implements RemoveEntityWriter {
    @Override
    public PacketContainer destroyEntityPacket(int entityId) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer deletePacket = pm.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
        deletePacket.getIntegerArrays().write(0, new int[]{entityId});
        return deletePacket;
    }
}
