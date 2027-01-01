package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.progression.StorageManager;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

/**
 * Storage menu (Ender Chest pages 1-3 unlocked, 4-6 locked, Backpacks placeholder)
 * and the working per-player Ender Chest page inventories.
 */
public final class StorageGUI {

    private StorageGUI() {
    }

    public static void openMenu(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.STORAGE);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Storage"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        inv.setItem(4, new ItemBuilder(Material.ENDER_CHEST, 1)
                .name("&aEnder Chest")
                .lore(
                        "&7Store global items you can",
                        "&7access anywhere in your ender",
                        "&7chest."
                )
                .build());

        for (int page = 1; page <= StorageManager.TOTAL_PAGES; page++) {
            int slot = 8 + page;
            if (page <= StorageManager.UNLOCKED_PAGES) {
                inv.setItem(slot, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 5)
                        .name("&aEnder Chest Page " + page)
                        .lore("&7Click to open!")
                        .build());
            } else {
                inv.setItem(slot, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 14)
                        .name("&cLocked Page")
                        .lore("&7Unlock more Ender Chest pages in", "&7the community shop!", "", "&cNot available in this phase.")
                        .build());
            }
        }

        inv.setItem(22, new ItemBuilder(Material.CHEST, 1)
                .name("&aBackpacks")
                .lore(
                        "&7Place backpack items in these slots to use them",
                        "&7as additional storage that can be accessed anywhere.",
                        "",
                        "&cBackpacks are not available yet in this phase."
                )
                .build());

        for (int i = 0; i < 18; i++) {
            inv.setItem(27 + i, new ItemBuilder(Material.STAINED_GLASS_PANE, 1, 14)
                    .name("&cEmpty Backpack Slot " + (i + 1))
                    .lore("&7Backpacks are not available yet in this phase.")
                    .build());
        }

        inv.setItem(48, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Skyblock Menu").build());
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }

    public static void openPage(SoloSkyblockPlugin plugin, Player player, int page) {
        if (!plugin.getStorageManager().isPageUnlocked(page)) {
            player.sendMessage(ColorUtil.color("&cThis Ender Chest page is locked!"));
            return;
        }
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.STORAGE_PAGE, String.valueOf(page), page);
        Inventory inv = Bukkit.createInventory(holder, StorageManager.PAGE_SIZE,
                ColorUtil.color("&8Ender Chest Page " + page));
        holder.setInventory(inv);

        ItemStack[] stored = plugin.getStorageManager().getPage(player.getUniqueId(), page);
        for (int i = 0; i < StorageManager.STORAGE_SLOTS; i++) {
            if (stored != null && i < stored.length && stored[i] != null) {
                inv.setItem(i, stored[i].clone());
            }
        }

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = StorageManager.STORAGE_SLOTS; i < StorageManager.PAGE_SIZE; i++) {
            inv.setItem(i, bg);
        }
        if (page > 1) {
            inv.setItem(45, new ItemBuilder(Material.ARROW, 1).name("&aPrevious Page").lore("&7Page " + (page - 1)).build());
        }
        inv.setItem(48, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Storage").build());
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        if (page < StorageManager.UNLOCKED_PAGES) {
            inv.setItem(53, new ItemBuilder(Material.ARROW, 1).name("&aNext Page").lore("&7Page " + (page + 1)).build());
        }
        player.openInventory(inv);
    }

    public static void saveOpenPage(SoloSkyblockPlugin plugin, Player player, ProgressionHolder holder, Inventory inventory) {
        if (player == null || holder == null || inventory == null
                || holder.getScreen() != ProgressionHolder.Screen.STORAGE_PAGE) {
            return;
        }
        plugin.getStorageManager().updatePage(player.getUniqueId(), holder.getPage(), inventory);
        plugin.getStorageManager().save();
    }
}
