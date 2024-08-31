package dev.gyongyosi.dbm.spigot.game.aura.packet.entitymetadata;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.wrappers.WrappedDataValue;
import dev.gyongyosi.dbm.main.game.AuraImpl;
import dev.gyongyosi.dbm.main.util.Cache;
import dev.gyongyosi.dbm.spigot.DbmPlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.List;

public class NewMetadataHandler implements MetadataHandler {
    @Override
    public void createPacketListener(DbmPlugin dbmPlugin) {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(dbmPlugin, ListenerPriority.HIGHEST, List.of(PacketType.Play.Server.ENTITY_METADATA), ListenerOptions.SYNC, ListenerOptions.SKIP_PLUGIN_VERIFIER) {
            @Override
            public void onPacketSending(PacketEvent event) {
                var optPlayer = Cache.getPlayer(event.getPlayer().getUniqueId());
                if (optPlayer.isEmpty())
                    return;
                var receiver = optPlayer.get();
                PacketContainer packet = event.getPacket().deepClone();
                List<WrappedDataValue> watchableAccessor = packet.getDataValueCollectionModifier().read(0);
                for (WrappedDataValue obj : watchableAccessor) {
                    if (obj.getIndex() != 0)
                        break;
                    WrappedDataValue watchableObject = watchableAccessor.get(0);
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
                    if (((AuraImpl) target.getAura()).getPlayers().contains(receiver))
                        b |= 0b01000000;
                    else
                        b &= 0b10111111;
                    watchableObject.setValue(b);
                }
                event.setPacket(packet);
            }
        });
    }
}
