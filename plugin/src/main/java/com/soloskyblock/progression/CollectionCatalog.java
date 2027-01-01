package com.soloskyblock.progression;

import org.bukkit.Material;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Catalog of the 77 scanned collection entries, split into the 6 categories.
 * Item counts per category match the Fakepixel scan exactly.
 */
public final class CollectionCatalog {

    private static final List<CollectionItem> ITEMS = new ArrayList<CollectionItem>();
    private static final Map<String, CollectionItem> BY_KEY = new HashMap<String, CollectionItem>();
    private static final Map<String, CollectionItem> BY_ITEM = new HashMap<String, CollectionItem>();

    static {
        // Farming (20)
        add("wheat", "Wheat", CollectionCategory.FARMING, Material.WHEAT, 0, true);
        add("carrot", "Carrot", CollectionCategory.FARMING, Material.CARROT_ITEM, 0, true);
        add("potato", "Potato", CollectionCategory.FARMING, Material.POTATO_ITEM, 0, true);
        add("pumpkin", "Pumpkin", CollectionCategory.FARMING, Material.PUMPKIN, 0, true);
        add("melon", "Melon Slice", CollectionCategory.FARMING, Material.MELON, 0, true);
        add("seeds", "Seeds", CollectionCategory.FARMING, Material.SEEDS, 0, true);
        add("sugar_cane", "Sugar Cane", CollectionCategory.FARMING, Material.SUGAR_CANE, 0, true);
        add("cactus", "Cactus", CollectionCategory.FARMING, Material.CACTUS, 0, true);
        add("cocoa_beans", "Cocoa Beans", CollectionCategory.FARMING, Material.INK_SACK, 3, true);
        add("nether_wart", "Nether Wart", CollectionCategory.FARMING, Material.NETHER_STALK, 0, true);
        add("red_mushroom", "Red Mushroom", CollectionCategory.FARMING, Material.RED_MUSHROOM, 0, true);
        add("brown_mushroom", "Brown Mushroom", CollectionCategory.FARMING, Material.BROWN_MUSHROOM, 0, true);
        add("rabbit", "Raw Rabbit", CollectionCategory.FARMING, Material.RABBIT, 0, true);
        add("mutton", "Raw Mutton", CollectionCategory.FARMING, Material.MUTTON, 0, true);
        add("raw_chicken", "Raw Chicken", CollectionCategory.FARMING, Material.RAW_CHICKEN, 0, true);
        add("porkchop", "Raw Porkchop", CollectionCategory.FARMING, Material.PORK, 0, true);
        add("raw_beef", "Raw Beef", CollectionCategory.FARMING, Material.RAW_BEEF, 0, true);
        add("leather", "Leather", CollectionCategory.FARMING, Material.LEATHER, 0, true);
        add("feather", "Feather", CollectionCategory.FARMING, Material.FEATHER, 0, true);
        add("wool", "Wool", CollectionCategory.FARMING, Material.WOOL, 0, true);

        // Mining (22)
        add("cobblestone", "Cobblestone", CollectionCategory.MINING, Material.COBBLESTONE, 0, true);
        add("stone", "Stone", CollectionCategory.MINING, Material.STONE, 0, true);
        add("coal", "Coal", CollectionCategory.MINING, Material.COAL, 0, true);
        add("iron", "Iron Ingot", CollectionCategory.MINING, Material.IRON_INGOT, 0, true);
        add("gold", "Gold Ingot", CollectionCategory.MINING, Material.GOLD_INGOT, 0, true);
        add("diamond", "Diamond", CollectionCategory.MINING, Material.DIAMOND, 0, true);
        add("emerald", "Emerald", CollectionCategory.MINING, Material.EMERALD, 0, true);
        add("lapis", "Lapis Lazuli", CollectionCategory.MINING, Material.INK_SACK, 4, true);
        add("redstone", "Redstone Dust", CollectionCategory.MINING, Material.REDSTONE, 0, true);
        add("quartz", "Nether Quartz", CollectionCategory.MINING, Material.QUARTZ, 0, true);
        add("obsidian", "Obsidian", CollectionCategory.MINING, Material.OBSIDIAN, 0, true);
        add("glowstone_dust", "Glowstone Dust", CollectionCategory.MINING, Material.GLOWSTONE_DUST, 0, true);
        add("gravel", "Gravel", CollectionCategory.MINING, Material.GRAVEL, 0, true);
        add("flint", "Flint", CollectionCategory.MINING, Material.FLINT, 0, true);
        add("coal_block", "Block of Coal", CollectionCategory.MINING, Material.COAL_BLOCK, 0, true);
        add("iron_block", "Block of Iron", CollectionCategory.MINING, Material.IRON_BLOCK, 0, true);
        add("gold_block", "Block of Gold", CollectionCategory.MINING, Material.GOLD_BLOCK, 0, true);
        add("diamond_block", "Block of Diamond", CollectionCategory.MINING, Material.DIAMOND_BLOCK, 0, true);
        add("emerald_block", "Block of Emerald", CollectionCategory.MINING, Material.EMERALD_BLOCK, 0, true);
        add("lapis_block", "Lapis Block", CollectionCategory.MINING, Material.LAPIS_BLOCK, 0, true);
        add("redstone_block", "Block of Redstone", CollectionCategory.MINING, Material.REDSTONE_BLOCK, 0, true);
        add("quartz_block", "Block of Quartz", CollectionCategory.MINING, Material.QUARTZ_BLOCK, 0, true);

        // Combat (11)
        add("rotten_flesh", "Rotten Flesh", CollectionCategory.COMBAT, Material.ROTTEN_FLESH, 0, true);
        add("bone", "Bone", CollectionCategory.COMBAT, Material.BONE, 0, true);
        add("string", "String", CollectionCategory.COMBAT, Material.STRING, 0, true);
        add("spider_eye", "Spider Eye", CollectionCategory.COMBAT, Material.SPIDER_EYE, 0, true);
        add("gunpowder", "Gunpowder", CollectionCategory.COMBAT, Material.SULPHUR, 0, true);
        add("ender_pearl", "Ender Pearl", CollectionCategory.COMBAT, Material.ENDER_PEARL, 0, true);
        add("blaze_rod", "Blaze Rod", CollectionCategory.COMBAT, Material.BLAZE_ROD, 0, true);
        add("ghast_tear", "Ghast Tear", CollectionCategory.COMBAT, Material.GHAST_TEAR, 0, true);
        add("magma_cream", "Magma Cream", CollectionCategory.COMBAT, Material.MAGMA_CREAM, 0, true);
        add("slimeball", "Slimeball", CollectionCategory.COMBAT, Material.SLIME_BALL, 0, true);
        add("arrow", "Arrow", CollectionCategory.COMBAT, Material.ARROW, 0, true);

        // Foraging (6)
        add("oak_wood", "Oak Wood", CollectionCategory.FORAGING, Material.LOG, 0, true);
        add("spruce_wood", "Spruce Wood", CollectionCategory.FORAGING, Material.LOG, 1, true);
        add("birch_wood", "Birch Wood", CollectionCategory.FORAGING, Material.LOG, 2, true);
        add("jungle_wood", "Jungle Wood", CollectionCategory.FORAGING, Material.LOG, 3, true);
        add("acacia_wood", "Acacia Wood", CollectionCategory.FORAGING, Material.LOG_2, 0, true);
        add("dark_oak_wood", "Dark Oak Wood", CollectionCategory.FORAGING, Material.LOG_2, 1, true);

        // Fishing (11)
        add("raw_fish", "Raw Fish", CollectionCategory.FISHING, Material.RAW_FISH, 0, true);
        add("raw_salmon", "Raw Salmon", CollectionCategory.FISHING, Material.RAW_FISH, 1, true);
        add("clownfish", "Clownfish", CollectionCategory.FISHING, Material.RAW_FISH, 2, true);
        add("pufferfish", "Pufferfish", CollectionCategory.FISHING, Material.RAW_FISH, 3, true);
        add("prismarine_shard", "Prismarine Shard", CollectionCategory.FISHING, Material.PRISMARINE_SHARD, 0, true);
        add("prismarine_crystals", "Prismarine Crystals", CollectionCategory.FISHING, Material.PRISMARINE_CRYSTALS, 0, true);
        add("water_lily", "Lily Pad", CollectionCategory.FISHING, Material.WATER_LILY, 0, true);
        add("ink_sac", "Ink Sac", CollectionCategory.FISHING, Material.INK_SACK, 0, true);
        add("sponge", "Sponge", CollectionCategory.FISHING, Material.SPONGE, 0, true);
        add("clay_ball", "Clay Ball", CollectionCategory.FISHING, Material.CLAY_BALL, 0, true);
        add("name_tag", "Name Tag", CollectionCategory.FISHING, Material.NAME_TAG, 0, true);

        // Boss (7) - placeholder entries, no boss system exists yet in this phase
        add("boss_bonzo", "Bonzo", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_scarf", "Scarf", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_professor", "The Professor", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_thorn", "Thorn", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_livid", "Livid", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_sadan", "Sadan", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
        add("boss_necron", "Necron", CollectionCategory.BOSS, Material.SKULL_ITEM, 3, false);
    }

    private CollectionCatalog() {
    }

    private static void add(String key, String name, CollectionCategory category,
                            Material material, int data, boolean trackable) {
        CollectionItem item = new CollectionItem(key, name, category, material, data, trackable);
        ITEMS.add(item);
        BY_KEY.put(key, item);
        // Boss placeholders share SKULL_ITEM:3, so only index trackable items for pickup matching.
        if (trackable && !BY_ITEM.containsKey(item.getItemLookupKey())) {
            BY_ITEM.put(item.getItemLookupKey(), item);
        }
    }

    public static List<CollectionItem> getAll() {
        return Collections.unmodifiableList(ITEMS);
    }

    public static List<CollectionItem> getByCategory(CollectionCategory category) {
        List<CollectionItem> result = new ArrayList<CollectionItem>();
        for (CollectionItem item : ITEMS) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return result;
    }

    public static CollectionItem getByKey(String key) {
        return key == null ? null : BY_KEY.get(key.toLowerCase());
    }

    public static CollectionItem getByItem(Material material, int data) {
        if (material == null) {
            return null;
        }
        return BY_ITEM.get(material.name() + ":" + data);
    }

    public static int getTotalItems() {
        return ITEMS.size();
    }

    public static int countItemsInCategory(CollectionCategory category) {
        return getByCategory(category).size();
    }
}
