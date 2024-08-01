package dev.gyongyosi.dbm.spigot.game.aura;

import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.MetadataWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter;

public class ObjectSpigotAuraBuilder {
    private final HookImpl hook;
    private final WorldObjectCore worldObjectCore;
    private dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.CreateEntityWriter createEntityWriter;
    private MetadataWriter metadataWriter;
    private dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.RemoveEntityWriter removeEntityWriter;

    public ObjectSpigotAuraBuilder(WorldObjectCore worldObjectCore) {
        this.worldObjectCore = worldObjectCore;
        this.hook = null;
    }

    public ObjectSpigotAuraBuilder(HookImpl hook) {
        this.worldObjectCore = null;
        this.hook = hook;
    }

    public ObjectSpigotAura build(Position position) {
        if (worldObjectCore != null)
            return new ObjectSpigotAura(worldObjectCore, position, createEntityWriter, metadataWriter, removeEntityWriter);
        else if (hook != null)
            return new ObjectSpigotAura(hook, position, createEntityWriter, metadataWriter, removeEntityWriter);
        else
            throw new IllegalStateException("Aura has no owner.");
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
