package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.progression.CollectionCatalog;
import com.soloskyblock.progression.CollectionCategory;
import com.soloskyblock.progression.CollectionItem;
import com.soloskyblock.progression.CollectionMath;
import com.soloskyblock.progression.SkyblockPlayerData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Collections menu and per-category submenus.
 */
public final class CollectionGUI {

    public static final int[] CATEGORY_SLOTS = {20, 21, 22, 23, 24, 31};
    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private CollectionGUI() {
    }

    public static int countUnlockedItems(SkyblockPlayerData data) {
        int unlocked = 0;
        for (CollectionItem item : CollectionCatalog.getAll()) {
            if (data.getCollectionCount(item.getKey()) > 0L) {
                unlocked++;
            }
        }
        return unlocked;
    }

    public static void open(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.COLLECTION);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Your Collections"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        int unlocked = countUnlockedItems(data);
        int total = CollectionCatalog.getTotalItems();
        int percent = total == 0 ? 0 : (unlocked * 100) / total;

        inv.setItem(4, new ItemBuilder(Material.PAINTING, 1)
                .name("&aCollection")
                .lore(
                        "&7View all of the items available in Skyblock.",
                        "&7Collect more of an item to unlock rewards",
                        "&7on your way to becoming a master of Skyblock!",
                        "",
                        "&7Collection Unlocked: &f" + percent + "%",
                        "&f" + unlocked + "&7/&f" + total,
                        "",
                        "&eClick a category to view!"
                )
                .build());

        CollectionCategory[] categories = CollectionCategory.values();
        for (int i = 0; i < categories.length; i++) {
            CollectionCategory category = categories[i];
            List<CollectionItem> items = CollectionCatalog.getByCategory(category);
            int catUnlocked = 0;
            for (CollectionItem item : items) {
                if (data.getCollectionCount(item.getKey()) > 0L) {
                    catUnlocked++;
                }
            }
            int catPercent = items.isEmpty() ? 0 : (catUnlocked * 100) / items.size();
            inv.setItem(CATEGORY_SLOTS[i], new ItemBuilder(category.getIcon(), 1, category.getIconData())
                    .name("&a" + category.getDisplayName() + " Collection")
                    .lore(
                            "&7View your " + category.getDisplayName() + " Collection!",
                            "",
                            "&7Collection unlocked: &f" + catPercent + "%",
                            "&f" + catUnlocked + "&7/&f" + items.size(),
                            "",
                            category == CollectionCategory.BOSS ? "&cBoss system is not available yet." : "&eClick to view!"
                    )
                    .build());
        }

        inv.setItem(50, new ItemBuilder(Material.SKULL_ITEM, 1, 3)
                .skullOwner(player.getName())
                .name("&aCrafted Minions")
                .lore(
                        "&7View all the unique minions that",
                        "&7you have crafted.",
                        "",
                        "&eClick to view!"
                )
                .build());
        inv.setItem(48, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Skyblock Menu").build());
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }

    public static void openCategory(SoloSkyblockPlugin plugin, Player player, CollectionCategory category) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.COLLECTION_CATEGORY, category.name());
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8" + category.getDisplayName() + " Collection"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        List<CollectionItem> items = CollectionCatalog.getByCategory(category);
        int unlocked = 0;
        for (CollectionItem item : items) {
            if (data.getCollectionCount(item.getKey()) > 0L) {
                unlocked++;
            }
        }
        int percent = items.isEmpty() ? 0 : (unlocked * 100) / items.size();
        inv.setItem(4, new ItemBuilder(category.getIcon(), 1, category.getIconData())
                .name("&a" + category.getDisplayName() + " Collection")
                .lore(
                        "&7Collection unlocked: &f" + percent + "%",
                        "&f" + unlocked + "&7/&f" + items.size(),
                        "",
                        "&7Tiers: I 10  II 25  III 50  IV 100",
                        "&7V 200  VI 500  VII 1,000  VIII 2,500  IX 5,000"
                )
                .build());

        for (int i = 0; i < items.size() && i < ITEM_SLOTS.length; i++) {
            CollectionItem item = items.get(i);
            long count = data.getCollectionCount(item.getKey());
            int tier = CollectionMath.tierForCount(count);

            java.util.List<String> lore = new java.util.ArrayList<String>();
            lore.add("&7Collected: &e" + ColorUtil.formatInt(count));
            if (!item.isTrackable()) {
                lore.add("&7Tier: &cNot available");
                lore.add("");
                lore.add("&cBoss collections are placeholders in this phase.");
            } else if (tier <= 0) {
                lore.add("&7Tier: &fNot started");
                lore.add("&7Next tier (I) at &e" + ColorUtil.formatInt(CollectionMath.thresholdForTier(1)) + " &7items.");
            } else if (tier >= CollectionMath.maxTier()) {
                lore.add("&7Tier: &6" + CollectionMath.tierName(tier) + " &a(MAX)");
            } else {
                lore.add("&7Tier: &6" + CollectionMath.tierName(tier));
                lore.add("&7Next tier (" + CollectionMath.tierName(tier + 1) + ") in &e"
                        + ColorUtil.formatInt(CollectionMath.amountToNextTier(count)) + " &7items.");
            }
            if (item.getMaterial() != Material.SKULL_ITEM) {
                inv.setItem(ITEM_SLOTS[i], new ItemBuilder(item.getMaterial(), 1, item.getData())
                        .name((count > 0 ? "&a" : "&f") + item.getDisplayName())
                        .lore(lore)
                        .build());
            } else {
                inv.setItem(ITEM_SLOTS[i], new ItemBuilder(item.getMaterial(), 1, item.getData())
                        .skullOwner(item.getDisplayName())
                        .name((count > 0 ? "&a" : "&f") + item.getDisplayName())
                        .lore(lore)
                        .build());
            }
        }

        inv.setItem(48, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Collections").build());
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }
}
