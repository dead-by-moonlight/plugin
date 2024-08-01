package dev.gyongyosi.dbm.spigot.game.aura.packet.createentity;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.location.Position;
import org.bukkit.entity.EntityType;

import java.util.UUID;

public class LegacyCreateEntityWriter implements CreateEntityWriter {

    @Override
    public PacketContainer createEntityPacket(EntityType entityType, int entityId, Position position) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer spawnPacket = pm.createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        writeEntityType(entityType, spawnPacket);
        spawnPacket.getIntegers().write(0, entityId).write(1, 0).write(2, 0).write(3, 0).write(4, 0).write(5, 0).write(6, 0);
        spawnPacket.getUUIDs().write(0, UUID.randomUUID());
        spawnPacket.getDoubles().write(0, position.getX().doubleValue()).
                write(1, position.getY().doubleValue()).
                write(2, position.getZ().doubleValue());
        return spawnPacket;
    }

    @Override
    public void writeEntityType(EntityType entityType, PacketContainer packet) {
        packet.getIntegers().write(6, (int) entityType.getTypeId());
    }
}
