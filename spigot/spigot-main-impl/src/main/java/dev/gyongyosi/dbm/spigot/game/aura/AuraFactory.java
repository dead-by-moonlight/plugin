package dev.gyongyosi.dbm.spigot.game.aura;

import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.main.game.HookImpl;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.LegacyMetadataHandler;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.NewMetadataHandler;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.NewMetadataWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.LegacyCreateEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.createentity.NewCreateEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.ArrayRemoveEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.IntRemoveEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.destroyentity.ListRemoveEntityWriter;
import dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.LegacyMetadataWriter;

public class AuraFactory {
    private static AuraFactory instance;

    public static AuraFactory getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AuraFactory instance is null.");
        } else return instance;
    }

    public static void setInstance(String version) {
        if (instance != null)
            throw new IllegalStateException("AuraFactory instance is already set.");
        instance = new AuraFactory(version);
    }

    private final int major;
    private final int minor;
    private final int patch;

    private AuraFactory(String version) {
        var s = version.split("\\.");
        this.major = Integer.parseInt(s[0]);
        this.minor = Integer.parseInt(s[1]);
        if (s.length > 2)
            this.patch = Integer.parseInt(s[2]);
        else
            this.patch = 0;
    }

    public dev.gyongyosi.dbm.spigot.game.aura.PlayerSpigotAura instantiatePlayerSpigotAura(DbmPlayerImpl dbmPlayerImpl) {
        if ((minor == 19 && patch >= 3) || minor > 19)
            return new dev.gyongyosi.dbm.spigot.game.aura.PlayerSpigotAura(dbmPlayerImpl, new NewMetadataWriter());
        else {
            return new PlayerSpigotAura(dbmPlayerImpl, new dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata.LegacyMetadataWriter(null));
        }
    }

    public ObjectSpigotAura instantiateObjectSpigotAura(WorldObjectCore worldObjectCore, Position auraPosition) {
        ObjectSpigotAuraBuilder builder = new ObjectSpigotAuraBuilder(worldObjectCore);
        return createAura(builder, auraPosition);
    }

    public ObjectSpigotAura instantiateObjectSpigotAura(HookImpl hook, Position auraPosition) {
        ObjectSpigotAuraBuilder builder = new ObjectSpigotAuraBuilder(hook);
        return createAura(builder, auraPosition);
    }

    private ObjectSpigotAura createAura(ObjectSpigotAuraBuilder builder, Position auraPosition) {
        //#region CreateEntityWriter
        if (minor == 13 || minor == 14)
            builder.setCreateEntityWriter(new LegacyCreateEntityWriter());
        else
            builder.setCreateEntityWriter(new NewCreateEntityWriter());
        //#endregion

        //#region MetadataWriter
        if (minor < 19 || (minor == 19 && patch < 3))
            builder.setMetadataWriter(new LegacyMetadataWriter(auraPosition));
        else
            builder.setMetadataWriter(new NewMetadataWriter());
        //#endregion

        //#region RemoveEntityWriter
        if (minor < 17)
            builder.setRemoveEntityWriter(new ArrayRemoveEntityWriter());
        else if (minor == 17 && patch == 0)
            builder.setRemoveEntityWriter(new IntRemoveEntityWriter());
        else
            builder.setRemoveEntityWriter(new ListRemoveEntityWriter());
        //#endregion

        return builder.build(auraPosition);
    }

    public void createPacketListener(DbmPlugin dbmPlugin) {
        if ((minor == 19 && patch >= 3) || minor > 19)
            new NewMetadataHandler().createPacketListener(dbmPlugin);
        else {
            new LegacyMetadataHandler().createPacketListener(dbmPlugin);
        }
    }
}
