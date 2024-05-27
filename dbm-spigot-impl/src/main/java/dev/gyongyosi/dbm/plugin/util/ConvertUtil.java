package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.config.CommonConfig;
import dev.gyongyosi.dbm.api.interfaces.Component;
import dev.gyongyosi.dbm.api.interfaces.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.util.*;
import dev.gyongyosi.dbm.api.util.menu.MenuItemType;
import dev.gyongyosi.dbm.main.game.menu.MenuImpl;
import dev.gyongyosi.dbm.main.game.perk.PerkImpl;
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
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public class ConvertUtil {

    private static final Set<Material> TRASH_MATERIALS = EnumSet.of(
            Material.DIRT, Material.COBBLESTONE, Material.STONE, Material.GRANITE, Material.DIORITE, Material.ANDESITE,
            Material.COARSE_DIRT, Material.PODZOL, Material.SAND, Material.RED_SAND, Material.GRAVEL, Material.GLASS, Material.SANDSTONE,
            Material.MOSSY_COBBLESTONE, Material.MYCELIUM, Material.COAL_ORE, Material.IRON_ORE, Material.LAPIS_ORE, Material.OBSIDIAN,
            Material.RED_MUSHROOM, Material.BROWN_MUSHROOM, Material.VINE, Material.COBWEB, Material.OAK_SAPLING,
            Material.SPRUCE_SAPLING, Material.BIRCH_SAPLING, Material.DEAD_BUSH, Material.FERN, Material.FERMENTED_SPIDER_EYE, Material.SPIDER_EYE,
            Material.GHAST_TEAR, Material.ZOMBIE_HEAD, Material.SKELETON_SKULL, Material.WITHER_SKELETON_SKULL, Material.CREEPER_HEAD
    );

    private static final Map<MenuItemType, Supplier<Material>> MENU_ITEM_TO_MATERIAL = new EnumMap<>(MenuItemType.class);

    static {
        MENU_ITEM_TO_MATERIAL.put(MenuItemType.TRASH, ConvertUtil::fromTrash);
    }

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
        if (blockData instanceof Directional directional) {
            directional.setFacing(getFacing(coordinate));
            block.setBlockData(directional);
        }
        if (blockData instanceof Rotatable rotatable) {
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

    public static Block getBlock(BlockCoordinate blockCoordinate) {
        return Objects.requireNonNull(Bukkit.getWorld(blockCoordinate.getWorldName()))
                .getBlockAt(blockCoordinate.getX().intValue(), blockCoordinate.getY().intValue(), blockCoordinate.getZ().intValue());
    }

    public static TextComponent toTextComponent(Component component) {
        TextComponent pComponent = new TextComponent(component.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(component.getDescription())));
        return pComponent;
    }

    public static TextComponent toTextComponent(CommonConfig config) {
        TextComponent pComponent = new TextComponent(config.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(config.getDescription())));
        return pComponent;
    }

    public static String toString(Message message) {
        return toChatColor(message.getColor()) + String.valueOf(toChatColor(message.getFormat())) + message.getText();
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

    public static ItemStack getPerkItem(PerkImpl<?> perkImplWrapper) {
        ItemStack perkItem = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta im = perkItem.getItemMeta();
        im.setDisplayName(ChatColor.BOLD + perkImplWrapper.getDisplayName());
        im.setLore(Arrays.asList(perkImplWrapper.getDescription().split("\n")));
        im.getPersistentDataContainer().set(Objects.requireNonNull(NamespacedKey.fromString("classpath")), PersistentDataType.STRING, perkImplWrapper.getCore().getClass().getName());
        perkItem.setItemMeta(im);
        return perkItem;
    }

    public static Inventory toInventory(MenuImpl menuImpl) {
        Objects.requireNonNull(menuImpl);
        return Bukkit.createInventory(null, menuImpl.getSize(), menuImpl.getTitle());
    }

    public static ItemStack toItemStack(MenuItem menuItem) {
        if (menuItem == null)
            return null;
        ItemStack stack;
        if (menuItem.getMenuItemType().isMaterialExists()) {
            stack = new ItemStack(Material.valueOf(menuItem.getMenuItemType().toString()), menuItem.getNumber());
        } else {
            stack = new ItemStack(MENU_ITEM_TO_MATERIAL.get(menuItem.getMenuItemType()).get(), menuItem.getNumber());
        }
        var meta = stack.getItemMeta();
        meta.setDisplayName(menuItem.getTitle());
        if (menuItem.getDescription() != null)
            meta.setLore(Arrays.asList(menuItem.getDescription().split("\n")));
        if (menuItem.isGlowing()) {
            meta.addEnchant(Enchantment.DURABILITY, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        if (meta instanceof Damageable d) {
            var max = stack.getType().getMaxDurability();
            d.setDamage(max - (int) Math.round(menuItem.getProgress() * max));
        }
        stack.setItemMeta(meta);
        return stack;
    }


    private static Material fromTrash() {
        return TRASH_MATERIALS.stream().skip(ThreadLocalRandom.current().nextInt(TRASH_MATERIALS.size())).findFirst().orElseThrow();
    }
}
