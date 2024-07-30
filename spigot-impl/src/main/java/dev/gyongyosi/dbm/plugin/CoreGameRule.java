package dev.gyongyosi.dbm.plugin;

import org.bukkit.Material;

import java.util.*;

public class CoreGameRule {
    private static final Set<Material> LIQUIDS = EnumSet.of(Material.WATER, Material.LAVA);
    private static final Map<Material, Material> PALLET_MATERIALS = new EnumMap<>(Material.class);

    static {
        PALLET_MATERIALS.put(Material.OAK_FENCE_GATE, Material.STRIPPED_OAK_WOOD);
        PALLET_MATERIALS.put(Material.ACACIA_FENCE_GATE, Material.STRIPPED_ACACIA_WOOD);
        PALLET_MATERIALS.put(Material.BIRCH_FENCE_GATE, Material.STRIPPED_BIRCH_WOOD);
        PALLET_MATERIALS.put(Material.CHERRY_FENCE_GATE, Material.STRIPPED_CHERRY_WOOD);
        PALLET_MATERIALS.put(Material.JUNGLE_FENCE_GATE, Material.STRIPPED_JUNGLE_WOOD);
        PALLET_MATERIALS.put(Material.SPRUCE_FENCE_GATE, Material.STRIPPED_SPRUCE_WOOD);
        PALLET_MATERIALS.put(Material.MANGROVE_FENCE_GATE, Material.STRIPPED_MANGROVE_WOOD);
        PALLET_MATERIALS.put(Material.DARK_OAK_FENCE_GATE, Material.STRIPPED_DARK_OAK_WOOD);
        PALLET_MATERIALS.put(Material.CRIMSON_FENCE_GATE, Material.STRIPPED_CRIMSON_HYPHAE);
        PALLET_MATERIALS.put(Material.WARPED_FENCE_GATE, Material.STRIPPED_WARPED_HYPHAE);
        PALLET_MATERIALS.put(Material.BAMBOO_FENCE_GATE, Material.STRIPPED_BAMBOO_BLOCK);
    }

    private CoreGameRule() {

    }

    public static Set<Material> getLiquids() {
        return Collections.unmodifiableSet(LIQUIDS);
    }

    public static Map<Material, Material> getPalletMaterials() {
        return Collections.unmodifiableMap(PALLET_MATERIALS);
    }
}
