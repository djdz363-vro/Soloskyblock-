package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.item.RecipeManager;
import com.soloskyblock.progression.RecipeCatalog;
import com.soloskyblock.progression.RecipeCategory;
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
 * Recipe Book menu showing the Fakepixel categories. Category target counts are the
 * scan reference values; unlocked progress counts only the project's real recipes.
 */
public final class RecipeBookGUI {

    public static final int[] CATEGORY_SLOTS = {20, 21, 22, 23, 24, 30, 31, 32};

    private RecipeBookGUI() {
    }

    public static int countUnlockedProjectRecipes(SkyblockPlayerData data) {
        return data.getUnlockedRecipeCount();
    }

    public static void open(SoloSkyblockPlugin plugin, Player player) {
        ProgressionHolder holder = new ProgressionHolder(ProgressionHolder.Screen.RECIPE_BOOK);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.color("&8Recipe Book"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(15);
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, bg);
        }

        SkyblockPlayerData data = plugin.getProgressionManager().getData(player);
        int unlocked = countUnlockedProjectRecipes(data);
        int projectTotal = RecipeCatalog.getProjectTotal();
        int percent = projectTotal == 0 ? 0 : (unlocked * 100) / projectTotal;

        inv.setItem(4, new ItemBuilder(Material.BOOK, 1)
                .name("&aRecipe Book")
                .lore(
                        "&7Through your adventure, you will",
                        "&7unlock recipes for all kinds of",
                        "&7special items! You can view how",
                        "&7to craft these items here.",
                        "",
                        "&7SoloSkyblock recipes unlocked: &f" + percent + "%",
                        "&f" + unlocked + "&7/&f" + projectTotal,
                        "&7Fakepixel reference: &80/" + RecipeCatalog.REFERENCE_MENU_TARGET,
                        "",
                        "&8Only real SoloSkyblock recipes are counted."
                )
                .build());

        RecipeCategory[] categories = RecipeCategory.values();
        for (int i = 0; i < CATEGORY_SLOTS.length && i < categories.length; i++) {
            RecipeCategory category = categories[i];
            List<RecipeCatalog.RecipeDef> defs = RecipeCatalog.getByCategory(category);
            int catUnlocked = 0;
            for (RecipeCatalog.RecipeDef def : defs) {
                if (data.hasUnlockedRecipe(def.getKey())) {
                    catUnlocked++;
                }
            }
            inv.setItem(CATEGORY_SLOTS[i], new ItemBuilder(category.getIcon(), 1)
                    .name("&a" + category.getDisplayName() + " Recipes")
                    .lore(
                            "&7View all of the " + category.getDisplayName() + " Recipes",
                            "&7that you have unlocked!",
                            "",
                            "&7SoloSkyblock unlocked: &f" + catUnlocked + "&7/&f" + defs.size(),
                            "&7Fakepixel target: &80/" + category.getReferenceTargetCount(),
                            "",
                            defs.isEmpty() ? "&cNot available yet in this phase." : "&eClick to view!"
                    )
                    .build());
        }

        inv.setItem(50, new ItemBuilder(Material.EMERALD, 1)
                .name("&aTrades")
                .lore(
                        "&7View your available trades.",
                        "&7These trades are always",
                        "&7available and accessible through",
                        "&7the Skyblock Menu.",
                        "",
                        "&7Fakepixel target: &80/" + RecipeCategory.TRADES.getReferenceTargetCount(),
                        "&cTrades are not available yet in this phase."
                )
                .build());
        inv.setItem(48, new ItemBuilder(Material.ARROW, 1).name("&aGo Back").lore("&7To Skyblock Menu").build());
        inv.setItem(49, new ItemBuilder(Material.BARRIER, 1).name("&cClose").build());
        player.openInventory(inv);
    }

    /** Opens the existing recipe viewer at the first project recipe in this category, if any. */
    public static void openCategory(SoloSkyblockPlugin plugin, Player player, RecipeCategory category) {
        List<RecipeCatalog.RecipeDef> defs = RecipeCatalog.getByCategory(category);
        if (defs.isEmpty()) {
            player.sendMessage(ColorUtil.color("&cNo SoloSkyblock recipes exist in &e" + category.getDisplayName()
                    + " &cyet. &7(Fakepixel reference target: 0/" + category.getReferenceTargetCount() + ")"));
            return;
        }
        List<RecipeManager.CustomRecipe> recipes = plugin.getRecipeManager().getRecipes();
        for (int i = 0; i < recipes.size(); i++) {
            String key = recipes.get(i).key;
            if (key != null) {
                RecipeCatalog.RecipeDef def = RecipeCatalog.getByKey(key);
                if (def != null && def.getCategory() == category) {
                    RecipeViewerGUI.open(plugin, player, i);
                    return;
                }
            }
        }
        player.sendMessage(ColorUtil.color("&e" + category.getDisplayName() + " &7has &f" + defs.size()
                + " &7tracked project recipe(s), but they are vanilla crafting recipes."
                + " Craft them in a crafting table to unlock them."));
    }
}
