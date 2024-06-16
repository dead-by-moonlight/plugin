package dev.gyongyosi.dbm.plugin.game.aura;

import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.plugin.game.aura.packet.entitymetadata.MetadataWriter;
import org.bukkit.Bukkit;

import java.util.UUID;

public class PlayerSpigotAura extends AbstractSpigotAura {

    private final UUID uuid;
    private final MetadataWriter metadataWriter;

    protected PlayerSpigotAura(DbmPlayerImpl dbmPlayerImpl, MetadataWriter metadataWriter) {
        super(dbmPlayerImpl);
        this.uuid = dbmPlayerImpl.getId();
        this.metadataWriter = metadataWriter;
    }

    @Override
    protected int getEntityId() {
        return Bukkit.getEntity(uuid).getEntityId();
    }

    @Override
    protected void createVisibilityPacket(DbmPlayer player, int entityId, boolean value, PacketContainer packet) {
        metadataWriter.createVisibilityPacket(entityId, value, packet);
    }
}
