package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.config.CommonConfig;
import dev.gyongyosi.dbm.api.interfaces.ComponentWrapper;
import dev.gyongyosi.dbm.api.interfaces.perk.Perk;
import dev.gyongyosi.dbm.api.util.*;
import dev.gyongyosi.dbm.main.game.perk.PerkWrapper;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.FaceAttachable;
import org.bukkit.block.data.Rotatable;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class ConvertUtil {

    private ConvertUtil() {

    }
    public static void placeBlock(BlockCoordinate coordinate, Material material) {
        Block block = toLocation(coordinate).getBlock();
        block.setType(material);
        BlockData blockData = Bukkit.createBlockData(material);
        if (blockData instanceof FaceAttachable faceAttachable) {
            faceAttachable.setAttachedFace(FaceAttachable.AttachedFace.valueOf(coordinate.getFaceAttached()));
            block.setBlockData(faceAttachable);
        }
        if (blockData instanceof Directional directional){
            directional.setFacing(getFacing(coordinate));
            block.setBlockData(directional);
        }
        if (blockData instanceof Rotatable rotatable){
            rotatable.setRotation(getFacing(coordinate));
            block.setBlockData(rotatable);
        }
    }

    private static BlockFace getFacing(BlockCoordinate coordinate) {
        return Arrays.stream(BlockFace.values()).filter(f -> f.getModX() == coordinate.getFaceX() && f.getModY() == coordinate.getFaceY() && f.getModZ() == coordinate.getFaceZ()).findFirst().orElseThrow();
    }

    public static Location toLocation(BlockCoordinate coordinate) {
        return new Location(Bukkit.getWorld(coordinate.getWorldName()), coordinate.getX().intValue(), coordinate.getY().intValue(), coordinate.getZ().intValue());
    }
    public static Location toLocation(Position position) {
        return new Location(Bukkit.getWorld(position.getWorldName()), position.getX().doubleValue(), position.getY().doubleValue(), position.getZ().doubleValue(), (float) position.getYaw(), (float) position.getPitch());
    }

    public static Position toPosition(Location location) {
        return new Position(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
    }

    public static SpigotBlockCoordinate toBlockCoordinate(Block block) {
        BlockData blockData = block.getBlockData();
        String faceAttached = blockData instanceof FaceAttachable faceAttachable ? faceAttachable.getAttachedFace().toString() : null;
        if (blockData instanceof Directional d) {
            return new SpigotBlockCoordinate(block.getLocation(), d.getFacing().getModX(), d.getFacing().getModY(), d.getFacing().getModZ(), faceAttached);
        } else if (blockData instanceof Rotatable r) {
            return new SpigotBlockCoordinate(block.getLocation(), r.getRotation().getModX(), r.getRotation().getModY(), r.getRotation().getModZ(), faceAttached);
        }
        return new SpigotBlockCoordinate(block.getLocation(), 0, 0, 0, faceAttached);
    }

    public static TextComponent toTextComponent(ComponentWrapper componentWrapper) {
        TextComponent pComponent = new TextComponent(componentWrapper.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(componentWrapper.getDescription())));
        return pComponent;
    }

    public static TextComponent toTextComponent(CommonConfig config) {
        TextComponent pComponent = new TextComponent(config.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(config.getDescription())));
        return pComponent;
    }

    public static String toString(Message message) {
        return toChatColor(message.getColor()) + "" + toChatColor(message.getFormat()) + "" + message.getMessage();
    }

    public static String toString(Message... messages) {
        StringBuilder s = new StringBuilder();
        for (Message m : messages) {
            s.append(toString(m));
        }
        return s.toString();
    }

    private static ChatColor toChatColor(MessageColorEnum color) {
        return ChatColor.getByChar(color.getCode());
    }

    private static ChatColor toChatColor(MessageFormatEnum format) {
        return ChatColor.getByChar(format.getCode());
    }

    public static ItemStack getPerkItem(PerkWrapper perkWrapper) {
        ItemStack perkItem = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta im = perkItem.getItemMeta();
        im.setDisplayName(ChatColor.BOLD + perkWrapper.getDisplayName());
        im.setLore(Arrays.asList(perkWrapper.getDescription().split("\n")));
        im.getPersistentDataContainer().set(Objects.requireNonNull(NamespacedKey.fromString("classpath")), PersistentDataType.STRING, perkWrapper.getPerk().getClass().getName());
        perkItem.setItemMeta(im);
        return perkItem;
    }
}
