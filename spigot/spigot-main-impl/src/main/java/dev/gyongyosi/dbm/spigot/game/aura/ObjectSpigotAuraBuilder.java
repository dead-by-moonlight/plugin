package dev.gyongyosi.dbm.spigot.game.aura;

import dev.gyongyosi.dbm.api.game.worldobject.Chest;
import dev.gyongyosi.dbm.api.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.MetadataWriter;
import org.bukkit.entity.EntityType;

public class ObjectSpigotAuraBuilder {
    private final HookImpl hook;
    private final WorldObjectCore worldObjectCore;
    private final EntityType entityType;
    private CreateEntityWriter createEntityWriter;
    private MetadataWriter metadataWriter;
    private RemoveEntityWriter removeEntityWriter;

    public ObjectSpigotAuraBuilder(WorldObjectCore worldObjectCore) {
        this.worldObjectCore = worldObjectCore;
        this.hook = null;
        if (worldObjectCore instanceof Generator || worldObjectCore instanceof Chest)
            entityType = EntityType.SHULKER;
        else
            entityType = EntityType.SHULKER_BULLET;
    }

    public ObjectSpigotAuraBuilder(HookImpl hook) {
        this.worldObjectCore = null;
        this.hook = hook;
        this.entityType = EntityType.ENDER_PEARL;
    }

    public ObjectSpigotAura build(Position position) {
        if (worldObjectCore != null)
            return new ObjectSpigotAura(worldObjectCore, entityType == EntityType.SHULKER ? createPosition(position, -0.5) : createPosition(position, 0.5), createEntityWriter, metadataWriter, removeEntityWriter, entityType);
        else if (hook != null)
            return new ObjectSpigotAura(hook, position, createEntityWriter, metadataWriter, removeEntityWriter);
        else
            throw new IllegalStateException("Aura has no owner.");
    }

    private Position createPosition(Position position, double y) {
        return new Position(position.getWorldName(), position.getX().doubleValue(), position.getY().doubleValue() + y, position.getZ().doubleValue(), position.getYaw(), position.getPitch());
    }

    public void setCreateEntityWriter(CreateEntityWriter createEntityWriter) {
        this.createEntityWriter = createEntityWriter;
    }

    public void setMetadataWriter(MetadataWriter metadataWriter) {
        this.metadataWriter = metadataWriter;
    }

    public void setRemoveEntityWriter(RemoveEntityWriter removeEntityWriter) {
        this.removeEntityWriter = removeEntityWriter;
    }
}
