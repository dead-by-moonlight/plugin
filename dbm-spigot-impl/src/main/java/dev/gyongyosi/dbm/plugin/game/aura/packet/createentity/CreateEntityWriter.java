package dev.gyongyosi.dbm.plugin.game.aura.packet.createentity;

import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.util.Position;
import org.bukkit.entity.EntityType;

public interface CreateEntityWriter {
    PacketContainer createEntityPacket(EntityType entityType, int entityId, Position position);

    void writeEntityType(EntityType entityType, PacketContainer packet);
}
