package com.soloskyblock.progression;

import org.bukkit.Material;

import java.util.Collections;
import java.util.List;

/**
 * Fast Travel destinations from the Fakepixel scan.
 * Only Private Island has a real destination in SoloSkyblock; all other warps are
 * clearly marked as not available yet.
 */
public final class WarpCatalog {

    public static final class Warp {
        private final String id;
        private final String commandName;
        private final List<String> aliases;
        private final String displayName;
        private final String description;
        private final String mainSkill;
        private final String islandTier;
        private final int slot;
        private final boolean available;
        private final Material material;
        private final int data;

        Warp(String id, String commandName, List<String> aliases, String displayName, String description,
             String mainSkill, String islandTier, int slot, boolean available, Material material, int data) {
            this.id = id;
            this.commandName = commandName;
            this.aliases = aliases;
            this.displayName = displayName;
            this.description = description;
            this.mainSkill = mainSkill;
            this.islandTier = islandTier;
            this.slot = slot;
            this.available = available;
            this.material = material;
            this.data = data;
        }

        public String getId() {
            return id;
        }

        public String getCommandName() {
            return commandName;
        }

        public List<String> getAliases() {
            return Collections.unmodifiableList(aliases);
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getDescription() {
            return description;
        }

        public String getMainSkill() {
            return mainSkill;
        }

        public String getIslandTier() {
            return islandTier;
        }

        public int getSlot() {
            return slot;
        }

        public boolean isAvailable() {
            return available;
        }

        public Material getMaterial() {
            return material;
        }

        public int getData() {
            return data;
        }
    }

    private static final java.util.List<Warp> WARPS = new java.util.ArrayList<Warp>();

    static {
        add(new Warp("hub", "hub", java.util.Arrays.asList("hub"), "Skyblock Hub",
                "Where everything happens and anything is possible.",
                null, null, 11, false, Material.SKULL_ITEM, 3));
        add(new Warp("dungeon_hub", "dungeon_hub", java.util.Arrays.asList("dungeon_hub", "dungeon", "dhub"), "Dungeon Hub",
                "Group up with friends and take on challenging Dungeons.",
                null, null, 12, false, Material.SKULL_ITEM, 3));
        add(new Warp("barn", "barn", java.util.Arrays.asList("barn"), "The Barn",
                "Collect basic farming resources from plentiful crops or the local animal population.",
                "Farming", "I", 13, false, Material.SKULL_ITEM, 3));
        add(new Warp("park", "park", java.util.Arrays.asList("park"), "The Park",
                "Chop down trees and explore to meet various characters across different biome layers.",
                "Foraging", "I", 14, false, Material.SKULL_ITEM, 3));
        add(new Warp("gold", "gold", java.util.Arrays.asList("gold", "goldmine", "gold_mine"), "Gold Mine",
                "Your first stop for extended mining related activities and home to Skyblock's local janitor Rusty.",
                "Mining", "I", 15, false, Material.SKULL_ITEM, 3));
        add(new Warp("is", "is", java.util.Arrays.asList("is", "island", "home", "private_island"), "Private Island",
                "Your very own chunk of Skyblock. Nice housing for your minions.",
                null, null, 20, true, Material.SKULL_ITEM, 3));
        add(new Warp("dwarven", "dwarven", java.util.Arrays.asList("dwarven", "dwarven_mines", "mines"), "Dwarven Mines",
                "Discover new ores and minerals and level up your Heart of the Mountain whilst completing commissions from the Dwarven King himself.",
                "Mining", "II", 21, false, Material.SKULL_ITEM, 3));
        add(new Warp("hollows", "hollows", java.util.Arrays.asList("hollows", "crystal_hollows", "crystal"), "Crystal Hollows",
                "A vast series of caves and random structures with tougher Stone and special gems!",
                "Mining", "III", 22, false, Material.SKULL_ITEM, 3));
        add(new Warp("spider", "spider", java.util.Arrays.asList("spider", "spiders_den"), "Spider's Den",
                "Explore a dangerous nest, discover the Bestiary, hunt for Relics, and fight all kinds of Spiders!",
                "Combat", "I", 23, false, Material.SKULL_ITEM, 3));
        add(new Warp("deep", "deep", java.util.Arrays.asList("deep", "deep_caverns"), "Deep Caverns",
                "An island that gets progressively deeper and contains 6 layers of dangerous mobs and new resources.",
                "Mining", "II", 24, false, Material.SKULL_ITEM, 3));
        add(new Warp("end", "end", java.util.Arrays.asList("end", "the_end"), "The End",
                "Fight Zealots, mine End Stone, and defeat ancient Dragons!",
                "Combat", "III", 30, false, Material.SKULL_ITEM, 3));
        add(new Warp("garden", "garden", java.util.Arrays.asList("garden", "the_garden"), "The Garden",
                "Your personal garden plot. Grow crops and tend to your plants.",
                "Farming", "I", 31, false, Material.SKULL_ITEM, 3));
        add(new Warp("nether", "nether", java.util.Arrays.asList("nether", "crimson", "crimson_isle", "crimson_isles"), "Crimson Isle",
                "Fight challenging bosses, discover new Sea Creatures, complete epic quests, and join your favourite faction!",
                "Combat", "IV", 32, false, Material.SKULL_ITEM, 3));
    }

    private WarpCatalog() {
    }

    private static void add(Warp warp) {
        WARPS.add(warp);
    }

    public static List<Warp> getAll() {
        return Collections.unmodifiableList(WARPS);
    }

    public static Warp getById(String id) {
        if (id == null) {
            return null;
        }
        for (Warp warp : WARPS) {
            if (warp.getId().equalsIgnoreCase(id)) {
                return warp;
            }
        }
        return null;
    }

    public static Warp resolve(String input) {
        if (input == null) {
            return null;
        }
        String low = input.toLowerCase();
        if (low.startsWith("/")) {
            low = low.substring(1);
        }
        for (Warp warp : WARPS) {
            if (warp.getId().equals(low) || warp.getCommandName().equals(low)) {
                return warp;
            }
            for (String alias : warp.getAliases()) {
                if (alias.equals(low)) {
                    return warp;
                }
            }
        }
        return null;
    }

    public static Warp getBySlot(int slot) {
        for (Warp warp : WARPS) {
            if (warp.getSlot() == slot) {
                return warp;
            }
        }
        return null;
    }
}
