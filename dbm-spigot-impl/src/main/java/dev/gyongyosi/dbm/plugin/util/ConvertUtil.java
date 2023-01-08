package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.util.*;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.Directional;

public class ConvertUtil {

    private ConvertUtil() {

    }
    public static Location toLocation(BlockCoordinate coordinate) {
        return new Location(Bukkit.getWorld(coordinate.worldName()), coordinate.x(), coordinate.y(), coordinate.z());
    }

    public static Position toPosition(Location location) {
        return new Position(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
    }

    public static BlockCoordinate toBlockCoordinate(Block block) {
        if (block.getBlockData() instanceof Directional d) {
            return new BlockCoordinate(block.getLocation().getWorld().getName(), block.getX(), block.getY(), block.getZ(), d.getFacing().getModX(), d.getFacing().getModY(), d.getFacing().getModZ());
        }
        return new BlockCoordinate(block.getLocation().getWorld().getName(), block.getX(), block.getY(), block.getZ(), 0, 0, 0);
    }

    public static TextComponent toTextComponent(ComponentWrapper componentWrapper) {
        TextComponent pComponent = new TextComponent(componentWrapper.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(componentWrapper.getDescription())));
        return pComponent;
    }

    public static String toString(Message message) {
        return toChatColor(message.getColor()) + "" + toChatColor(message.getFormat()) + "" + message.getMessage();
    }

    public static String toString(Message... messages) {
        String s = "";
        for (Message m : messages) {
            s += toString(m);
        }
        return s;
    }

    private static ChatColor toChatColor(MessageColorEnum color) {
        return ChatColor.getByChar(color.getCode());
    }

    private static ChatColor toChatColor(MessageFormatEnum format) {
        return ChatColor.getByChar(format.getCode());
    }
}
