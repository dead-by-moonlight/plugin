package dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import com.google.common.collect.Lists;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.List;

public class NewMetadataWriter implements MetadataWriter {
    @Override
    public void  createVisibilityPacket(int entityId, boolean value, PacketContainer packet) {
        var pl = Bukkit.getOnlinePlayers().stream().filter(p -> p.getEntityId() == entityId).findFirst();
        byte metadata0 = constructMetadata0(pl.orElse(null));
        if (value)
            metadata0 |= 0b01000000;
        else
            metadata0 &= 0b10111111;

        StructureModifier<List<WrappedDataValue>> watchableAccessor = packet.getDataValueCollectionModifier();
        List<WrappedDataValue> values = Lists.newArrayList(new WrappedDataValue(0, WrappedDataWatcher.Registry.get(Byte.class), metadata0));
        watchableAccessor.write(0, values);
    }

    @Override
    public PacketContainer createNoGravityPacket(int entityId, EntityType entityType) {
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        PacketContainer packet = pm.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        packet.getModifier().write(0, entityId);
        StructureModifier<List<WrappedDataValue>> watchableAccessor = packet.getDataValueCollectionModifier();

        watchableAccessor.write(0, Lists.newArrayList(
                new WrappedDataValue(4, WrappedDataWatcher.Registry.get(Boolean.class), true),
                new WrappedDataValue(5, WrappedDataWatcher.Registry.get(Boolean.class), true)
        ));
        return packet;
    }

    private byte constructMetadata0(Player player) {
        byte metadata0 = 0b00000000;
        if (player == null) {
            metadata0 |= 0b00100000;
            return metadata0;
        }
        if (player.isVisualFire())
            metadata0 |= 0b00000001;
        if (player.isSneaking())
            metadata0 |= 0b00000010;
        if (player.isSprinting())
            metadata0 |= 0b00001000;
        if (player.isSwimming())
            metadata0 |= 0b00010000;
        if (player.isInvisible())
            metadata0 |= 0b00100000;
        return metadata0;
    }
}
