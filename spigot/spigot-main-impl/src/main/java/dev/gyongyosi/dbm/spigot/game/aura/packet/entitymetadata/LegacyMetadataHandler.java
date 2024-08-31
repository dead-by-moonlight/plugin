package dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedWatchableObject;
import dev.gyongyosi.dbm.main.game.AuraImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public class LegacyMetadataHandler implements MetadataHandler {
    @Override
    public void createPacketListener(DbmPlugin dbmPlugin) {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(dbmPlugin, PacketType.Play.Server.ENTITY_METADATA) {
            @Override
            public void onPacketSending(PacketEvent event) {
                var optPlayer = Cache.getPlayer(event.getPlayer().getUniqueId());
                if (optPlayer.isEmpty())
                    return;
                var receiver = optPlayer.get();
                PacketContainer packet = event.getPacket().deepClone();

                List<WrappedWatchableObject> watchableObjectList = packet.getWatchableCollectionModifier().read(0);
                for (WrappedWatchableObject obj : watchableObjectList) {
                    if (obj.getIndex() == 0) {
                        WrappedWatchableObject watchableObject = watchableObjectList.get(0);
                        byte b = (byte) watchableObject.getValue();
                        int id = packet.getIntegers().read(0);
                        Player player = null;
                        for (Player p : Bukkit.getServer().getOnlinePlayers()) {
                            if (p.getEntityId() == id) {
                                player = p;
                                break;
                            }
                        }
                        if (player == null)
                            return;
                        var opt = Cache.getPlayer(player.getUniqueId());
                        if (opt.isEmpty())
                            continue;
                        var target = opt.get();
                        if (!target.getTrial().equals(receiver.getTrial()))
                            break;
                        if (((AuraImpl) target.getAura()).getPlayers().contains(receiver)) {
                            b |= 0b01000000;
                        } else {
                            b &= 0b10111111;
                        }
                        watchableObject.setValue(b);
                    }
                }
                event.setPacket(packet);
            }
        });
    }
}
