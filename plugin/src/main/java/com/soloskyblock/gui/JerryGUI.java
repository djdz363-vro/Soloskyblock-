package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

/**
 * Jerry NPC GUI and Island Biome Selector.
 */
public final class JerryGUI {

    public static final Biome[] AVAILABLE_BIOMES = {
            Biome.PLAINS, Biome.FOREST, Biome.TAIGA, Biome.JUNGLE,
            Biome.DESERT, Biome.SAVANNA, Biome.SWAMPLAND, Biome.EXTREME_HILLS,
            Biome.ICE_PLAINS, Biome.MUSHROOM_ISLAND, Biome.HELL, Biome.SKY
    };

    private JerryGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player, IslandData island) {
        JerryHolder holder = new JerryHolder(false, island);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Jerry"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, bg);
        }

        inv.setItem(10, new ItemBuilder(Material.MONSTER_EGG, 1, 120)
                .name("&aMove Jerry")
                .lore("&7Receive a &eMove Jerry &7egg to", "&7relocate Jerry on your island!", "", "&eClick to receive!")
                .build());

        inv.setItem(12, new ItemBuilder(Material.SAPLING, 1)
                .name("&aChange Island Biome")
                .lore("&7Current biome: &b" + island.getBiome().name(), "", "&eClick to browse biomes!")
                .build());

        inv.setItem(14, new ItemBuilder(Material.REDSTONE_COMPARATOR, 1)
                .name("&aIsland Settings")
                .lore("&7Configure Time, Mobs, Void Save,", "&7and PvP for your island.", "", "&eClick to open!")
                .build());

        inv.setItem(16, new ItemBuilder(Material.EMERALD, 1)
                .name("&aIsland Merchant")
                .lore("&7Need extra lava, ice, or blocks?", "&7Open the Island Shop!", "", "&eClick to open!")
                .build());

        inv.setItem(31, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }

    public static void openBiomes(Player player, IslandData island) {
        JerryHolder holder = new JerryHolder(true, island);
        Inventory inv = Bukkit.createInventory(holder, 36, ColorUtil.color("&8Select Island Biome"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 36; i++) {
            inv.setItem(i, bg);
        }

        int[] slots = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23};
        for (int i = 0; i < AVAILABLE_BIOMES.length && i < slots.length; i++) {
            Biome biome = AVAILABLE_BIOMES[i];
            boolean current = biome == island.getBiome();
            inv.setItem(slots[i], new ItemBuilder(getBiomeIcon(biome), 1)
                    .name((current ? "&a" : "&e") + biome.name().replace('_', ' '))
                    .lore(current ? "&aCurrently selected!" : "&eClick to apply biome!")
                    .glow(current)
                    .build());
            holder.getBiomeSlots().put(slots[i], biome);
        }

        inv.setItem(31, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").build());
        player.openInventory(inv);
    }

    private static Material getBiomeIcon(Biome biome) {
        switch (biome) {
            case DESERT: return Material.SAND;
            case TAIGA: return Material.SPRUCE_WOOD_STAIRS;
            case JUNGLE: return Material.VINE;
            case SAVANNA: return Material.ACACIA_STAIRS;
            case ICE_PLAINS: return Material.SNOW_BLOCK;
            case MUSHROOM_ISLAND: return Material.RED_MUSHROOM;
            case SWAMPLAND: return Material.WATER_LILY;
            case HELL: return Material.NETHERRACK;
            case SKY: return Material.ENDER_STONE;
            case EXTREME_HILLS: return Material.STONE;
            case FOREST: return Material.SAPLING;
            default: return Material.GRASS;
        }
    }

    public static class JerryHolder implements InventoryHolder {
        private final boolean biomeView;
        private final IslandData island;
        private Inventory inventory;
        private final java.util.Map<Integer, Biome> biomeSlots = new java.util.HashMap<Integer, Biome>();

        public JerryHolder(boolean biomeView, IslandData island) {
            this.biomeView = biomeView;
            this.island = island;
        }

        public boolean isBiomeView() {
            return biomeView;
        }

        public IslandData getIsland() {
            return island;
        }

        public java.util.Map<Integer, Biome> getBiomeSlots() {
            return biomeSlots;
        }

        public void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }
}
