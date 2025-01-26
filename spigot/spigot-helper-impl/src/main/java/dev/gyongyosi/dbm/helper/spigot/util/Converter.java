package dev.gyongyosi.dbm.helper.spigot.util;

import dev.gyongyosi.dbm.api.Component;
import dev.gyongyosi.dbm.api.config.ComponentConfig;
import dev.gyongyosi.dbm.api.game.menu.Menu;
import dev.gyongyosi.dbm.api.game.menu.MenuItem;
import dev.gyongyosi.dbm.api.game.menu.MenuItemTypeEnum;
import dev.gyongyosi.dbm.api.game.perk.Perk;
import dev.gyongyosi.dbm.api.game.perk.PerkItem;
import dev.gyongyosi.dbm.api.game.perk.PerkStatusEnum;
import dev.gyongyosi.dbm.api.game.player.InteractionType;
import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.api.location.BlockCoordinate;
import dev.gyongyosi.dbm.api.location.Position;
import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.api.message.MessageBuilder;
import dev.gyongyosi.dbm.api.message.MessageColorEnum;
import dev.gyongyosi.dbm.api.message.MessageFormatEnum;
import dev.gyongyosi.dbm.spigot.util.SpigotBlockCoordinate;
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
import org.bukkit.event.block.Action;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

public class Converter implements SpigotConverter {

    private static final Set<Material> TRASH_MATERIALS = EnumSet.of(
            Material.DIRT, Material.COBBLESTONE, Material.STONE, Material.GRANITE, Material.DIORITE, Material.ANDESITE,
            Material.COARSE_DIRT, Material.PODZOL, Material.SAND, Material.RED_SAND, Material.GRAVEL, Material.GLASS, Material.SANDSTONE,
            Material.MOSSY_COBBLESTONE, Material.MYCELIUM, Material.COAL_ORE, Material.IRON_ORE, Material.LAPIS_ORE, Material.OBSIDIAN,
            Material.RED_MUSHROOM, Material.BROWN_MUSHROOM, Material.VINE, Material.COBWEB, Material.OAK_SAPLING,
            Material.SPRUCE_SAPLING, Material.BIRCH_SAPLING, Material.DEAD_BUSH, Material.FERN, Material.FERMENTED_SPIDER_EYE, Material.SPIDER_EYE,
            Material.GHAST_TEAR, Material.ZOMBIE_HEAD, Material.SKELETON_SKULL, Material.WITHER_SKELETON_SKULL, Material.CREEPER_HEAD
    );

    private static final Map<MenuItemTypeEnum, Supplier<Material>> MENU_ITEM_TO_MATERIAL = new EnumMap<>(MenuItemTypeEnum.class);

    private static final Map<SoundEffectTypeEnum, Supplier<Sound>> SOUND_TYPE_TO_SOUND = new EnumMap<>(SoundEffectTypeEnum.class);
    private static final Map<SoundEffectTypeEnum, Sound> SOUND_MAP = new EnumMap<>(SoundEffectTypeEnum.class);
    private static final Set<Sound> CHEST_SEARCH_SOUNDS = Set.of(Sound.BLOCK_GRASS_HIT, Sound.BLOCK_GRAVEL_HIT,
            Sound.BLOCK_METAL_HIT, Sound.BLOCK_SAND_HIT, Sound.BLOCK_STONE_HIT, Sound.BLOCK_WOOD_HIT, Sound.BLOCK_MUD_HIT);
    private static final Set<Sound> GENERATOR_SOUNDS = Set.of(Sound.BLOCK_PISTON_CONTRACT, Sound.BLOCK_PISTON_EXTEND);

    static {
        MENU_ITEM_TO_MATERIAL.put(MenuItemTypeEnum.TRASH, () -> TRASH_MATERIALS.stream().skip(ThreadLocalRandom.current().nextInt(TRASH_MATERIALS.size())).findFirst().orElseThrow());
        SOUND_TYPE_TO_SOUND.put(SoundEffectTypeEnum.CHEST_SEARCH, () -> CHEST_SEARCH_SOUNDS.stream().skip(ThreadLocalRandom.current().nextInt(CHEST_SEARCH_SOUNDS.size())).findFirst().orElseThrow());
        SOUND_TYPE_TO_SOUND.put(SoundEffectTypeEnum.GENERATOR_RUNNING, () -> GENERATOR_SOUNDS.stream().skip(ThreadLocalRandom.current().nextInt(GENERATOR_SOUNDS.size())).findFirst().orElseThrow());
        SOUND_MAP.put(SoundEffectTypeEnum.CHEST_OPEN, Sound.BLOCK_CHEST_OPEN);
        SOUND_MAP.put(SoundEffectTypeEnum.CHEST_CLOSE, Sound.BLOCK_CHEST_CLOSE);
        SOUND_MAP.put(SoundEffectTypeEnum.END_GAME_COLLAPSE_START, Sound.ENTITY_ENDER_DRAGON_GROWL);
        SOUND_MAP.put(SoundEffectTypeEnum.GENERATOR_REPAIR, Sound.BLOCK_ANVIL_USE);
        SOUND_MAP.put(SoundEffectTypeEnum.KILLER_ALERT, Sound.ENTITY_GENERIC_EXPLODE);
        SOUND_MAP.put(SoundEffectTypeEnum.SKILL_CHECK_NOTIFICATION, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
        SOUND_MAP.put(SoundEffectTypeEnum.HEAL_SKILL_CHECK_FAIL, Sound.ENTITY_PLAYER_ATTACK_CRIT);
        SOUND_MAP.put(SoundEffectTypeEnum.GENERATOR_SKILL_CHECK_FAIL, Sound.ENTITY_GENERIC_EXPLODE);
        SOUND_MAP.put(SoundEffectTypeEnum.TOTEM_CLEANSE, Sound.ENTITY_GENERIC_EXPLODE);
        SOUND_MAP.put(SoundEffectTypeEnum.TOTEM_BLESS, Sound.ENTITY_LIGHTNING_BOLT_THUNDER);
        SOUND_MAP.put(SoundEffectTypeEnum.HATCH, Sound.ENTITY_GUARDIAN_AMBIENT);
    }

    @Override
    public void placeBlock(BlockCoordinate coordinate, Material material) {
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

    private BlockFace getFacing(BlockCoordinate coordinate) {
        return Arrays.stream(BlockFace.values()).filter(f -> f.getModX() == coordinate.getFaceX() && f.getModY() == coordinate.getFaceY() && f.getModZ() == coordinate.getFaceZ()).findFirst().orElseThrow();
    }

    @Override
    public Location toLocation(BlockCoordinate coordinate) {
        return new Location(Bukkit.getWorld(coordinate.getWorldName()), coordinate.getX().intValue(), coordinate.getY().intValue(), coordinate.getZ().intValue());
    }

    @Override
    public Location toLocation(Position position) {
        return new Location(Bukkit.getWorld(position.getWorldName()), position.getX().doubleValue(), position.getY().doubleValue(), position.getZ().doubleValue(), (float) position.getYaw(), (float) position.getPitch());
    }

    @Override
    public Position toPosition(Location location) {
        return new Position(location.getWorld().getName(), location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
    }

    @Override
    public SpigotBlockCoordinate toBlockCoordinate(Block block) {
        BlockData blockData = block.getBlockData();
        String faceAttached = blockData instanceof FaceAttachable faceAttachable ? faceAttachable.getAttachedFace().toString() : null;
        if (blockData instanceof Directional d) {
            return new SpigotBlockCoordinate(block.getLocation(), d.getFacing().getModX(), d.getFacing().getModY(), d.getFacing().getModZ(), faceAttached);
        } else if (blockData instanceof Rotatable r) {
            return new SpigotBlockCoordinate(block.getLocation(), r.getRotation().getModX(), r.getRotation().getModY(), r.getRotation().getModZ(), faceAttached);
        }
        return new SpigotBlockCoordinate(block.getLocation(), 0, 0, 0, faceAttached);
    }

    @Override
    public Block getBlock(BlockCoordinate blockCoordinate) {
        return Objects.requireNonNull(Bukkit.getWorld(blockCoordinate.getWorldName()))
                .getBlockAt(blockCoordinate.getX().intValue(), blockCoordinate.getY().intValue(), blockCoordinate.getZ().intValue());
    }

    @Override
    public TextComponent toTextComponent(Component component) {
        TextComponent pComponent = new TextComponent(component.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(component.getDescription())));
        return pComponent;
    }

    @Override
    public TextComponent toTextComponent(ComponentConfig config) {
        TextComponent pComponent = new TextComponent(config.getDisplayName());
        pComponent.setUnderlined(true);
        pComponent.setColor(config.isEnabled() ? net.md_5.bungee.api.ChatColor.GREEN : net.md_5.bungee.api.ChatColor.RED);
        pComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(config.getDescription())));
        return pComponent;
    }

    @Override
    public String toString(Message message) {
        return toChatColor(message.getColor()) + String.valueOf(toChatColor(message.getFormat())) + message.getText();
    }

    @Override
    public String toString(Message... messages) {
        StringBuilder s = new StringBuilder();
        for (Message m : messages) {
            s.append(toString(m));
        }
        return s.toString();
    }

    private ChatColor toChatColor(MessageColorEnum color) {
        return ChatColor.getByChar(color.getCode());
    }

    private ChatColor toChatColor(MessageFormatEnum format) {
        return ChatColor.getByChar(format.getCode());
    }

    @Override
    public ItemStack getPerkItem(Perk<?> perk) {
        ItemStack perkItem = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta im = perkItem.getItemMeta();
        im.setDisplayName(ChatColor.BOLD + perk.getConfig().getDisplayName());
        im.setLore(Arrays.asList(perk.getConfig().getDescription().split("\n")));
        im.getPersistentDataContainer().set(Objects.requireNonNull(NamespacedKey.fromString("classpath")), PersistentDataType.STRING, perk.getCore().getClass().getName());
        perkItem.setItemMeta(im);
        return perkItem;
    }

    @Override
    public Inventory toInventory(Menu menu) {
        Objects.requireNonNull(menu);
        return Bukkit.createInventory(null, menu.getSize(), menu.getTitle());
    }

    @Override
    public ItemStack toItemStack(MenuItem menuItem) {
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
        var lore = getLore(menuItem);
        if (!lore.isEmpty())
            meta.setLore(lore);
        if (menuItem.isGlowing()) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }
        if (meta instanceof Damageable d) {
            var max = stack.getType().getMaxDurability();
            d.setDamage(max - (int) Math.round(menuItem.getProgress() * max));
        }
        stack.setItemMeta(meta);
        return stack;
    }

    private List<String> getLore(MenuItem menuItem) {
        if (menuItem.getDescription() == null)
            return List.of();
        List<String> lore = new ArrayList<>(Arrays.asList(menuItem.getDescription().split("\n")));
        lore.add(getProgressLine(menuItem.getProgress()));
        return lore;
    }

    private String getProgressLine(double progress) {
        int length = 20;
        int index = (int)Math.ceil(progress * length);
        String color;
        if (progress > 0.666)
            color =  ChatColor.GREEN.toString();
        else if (progress > 0.333)
            color = ChatColor.YELLOW.toString();
        else if (progress > 0)
            color = ChatColor.RED.toString();
        else
            color = ChatColor.GRAY.toString();
        var builder = new StringBuilder(color);
        builder.append("[");
        for (int i = 0; i < length; i++) {
            builder.append(i < index ? "=" : " ");
        }
        return builder.append("]").toString();
    }

    @Override
    public ItemStack toItemStack(PerkItem perkItem) {
        var itemStack = new ItemStack(perkItem.getStatus() == PerkStatusEnum.ENABLED ? Material.ENCHANTED_BOOK : Material.BOOK);
        itemStack.setAmount(perkItem.getAmount());
        var meta = itemStack.getItemMeta();
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        var m = new MessageBuilder().setMessage(perkItem.getName());
        m.setFormat(MessageFormatEnum.BOLD);
        switch (perkItem.getStatus()) {
            case DISABLED -> {
                m.setColor(MessageColorEnum.RED);
                meta.removeEnchant(Enchantment.UNBREAKING);
            }
            case READY -> {
                m.setColor(MessageColorEnum.YELLOW);
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            }
            case ENABLED -> {
                m.setColor(MessageColorEnum.GREEN);
                meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            }
            default -> throw new IllegalArgumentException("Unknown status: " + perkItem.getStatus());
        }
        meta.setDisplayName(toString(m.toMessage()));
        itemStack.setItemMeta(meta);
        return itemStack;
    }

    @Override
    public Sound toSound(SoundEffectTypeEnum type) {
        if (SOUND_TYPE_TO_SOUND.containsKey(type))
            return SOUND_TYPE_TO_SOUND.get(type).get();
        if (SOUND_MAP.containsKey(type)) return SOUND_MAP.get(type);
        throw new IllegalArgumentException("Unsupported sound type: " + type);
    }

    @Override
    public InteractionType toInteraction(Action action) {
        return switch (action) {
            case Action.LEFT_CLICK_AIR, Action.LEFT_CLICK_BLOCK -> InteractionType.LEFT_CLICK;
            case Action.RIGHT_CLICK_AIR, Action.RIGHT_CLICK_BLOCK -> InteractionType.RIGHT_CLICK;
            default -> null;
        };
    }

}
