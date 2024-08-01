package dev.gyongyosi.dbm.spigot.game.aura;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.MetadataWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter;
import org.bukkit.Bukkit;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class ObjectSpigotAura extends AbstractSpigotAura {
    private final Set<UUID> playersInViewDistance = new LinkedHashSet<>();
    private final dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter createEntityWriter;
    private final MetadataWriter metadataWriter;
    private final dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter removeEntityWriter;
    private final int entityId;
    private final Position auraPosition;
    private boolean created = false;

    ObjectSpigotAura(WorldObjectCore worldObjectCore, Position auraPosition, dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter createEntityWriter, MetadataWriter metadataWriter, dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter removeEntityWriter) {
        super(worldObjectCore);
        entityId = new Random().nextInt();
        this.auraPosition = auraPosition;
        this.createEntityWriter = createEntityWriter;
        this.metadataWriter = metadataWriter;
        this.removeEntityWriter = removeEntityWriter;
    }

    ObjectSpigotAura(HookImpl hook, Position auraPosition, CreateEntityWriter createEntityWriter, MetadataWriter metadataWriter, RemoveEntityWriter removeEntityWriter) {
        super(hook);
        entityId = new Random().nextInt();
        this.auraPosition = auraPosition;
        this.createEntityWriter = createEntityWriter;
        this.metadataWriter = metadataWriter;
        this.removeEntityWriter = removeEntityWriter;
    }

    protected PacketContainer createEntityPacket() {
        return createEntityWriter.createEntityPacket(EntityType.ENDER_PEARL, entityId, auraPosition);
    }

    @Override
    protected int getEntityId() {
        return entityId;
    }

    @Override
    protected void createVisibilityPacket(DbmPlayer player, int entityId, boolean value, PacketContainer packet) {
        if (value && !created)
            sendCreatePacket(player);
        else if (!value && created)
            sendDeletePacket(player);
        metadataWriter.createVisibilityPacket(entityId, value, packet);
    }

    public boolean isPlayerInDistance(DbmPlayer dbmPlayerImpl) {
        return playersInViewDistance.contains(dbmPlayerImpl.getId());
    }

    public void playerLeftDistance(DbmPlayer dbmPlayerImpl) {
        playersInViewDistance.remove(dbmPlayerImpl.getId());
        sendDeletePacket(dbmPlayerImpl);
    }

    public void playerInDistance(DbmPlayer dbmPlayerImpl) {
        playersInViewDistance.add(dbmPlayerImpl.getId());
        if (isSeenBy(dbmPlayerImpl))
            showAuraToPlayer(dbmPlayerImpl);
    }

    public void cleanUp() {
        playersInViewDistance.stream()
                .map(Cache::getPlayer)
                .filter(Optional::isPresent)
                .map(Optional::orElseThrow)
                .forEach(this::sendDeletePacket);
    }

    private void sendCreatePacket(DbmPlayer dbmPlayerImpl) {
        PacketContainer packet = createEntityPacket();
        ProtocolManager pm = ProtocolLibrary.getProtocolManager();
        Player player = Bukkit.getPlayer(dbmPlayerImpl.getId());
        pm.sendServerPacket(player, packet);
        packet = metadataWriter.createNoGravityPacket(entityId);
        if (packet != null)
            pm.sendServerPacket(player, packet);
        created = true;
    }

    private void sendDeletePacket(DbmPlayer dbmPlayerImpl) {
        PacketContainer packet = removeEntityWriter.destroyEntityPacket(getEntityId());
        ProtocolLibrary.getProtocolManager().sendServerPacket(Bukkit.getPlayer(dbmPlayerImpl.getId()), packet);
        created = false;
    }
}
