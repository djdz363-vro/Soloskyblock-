package com.soloskyblock.gui;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.item.RecipeManager;
import com.soloskyblock.item.SkyblockItem;
import com.soloskyblock.progression.RecipeCatalog;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/**
 * Interactive 3x3 Recipe Viewer displaying all custom Skyblock recipes.
 */
public final class RecipeViewerGUI {

    private static final int[] GRID_SLOTS = {10, 11, 12, 19, 20, 21, 28, 29, 30};
    public static final int SLOT_PREV = 38;
    public static final int SLOT_NEXT = 42;
    public static final int SLOT_BACK = 40;

    private RecipeViewerGUI() {
    }

    public static void open(SoloSkyblockPlugin plugin, Player player, int index) {
        List<RecipeManager.CustomRecipe> recipes = plugin.getRecipeManager().getRecipes();
        if (recipes.isEmpty()) {
            return;
        }
        int safeIdx = ((index % recipes.size()) + recipes.size()) % recipes.size();
        RecipeManager.CustomRecipe recipe = recipes.get(safeIdx);

        RecipeHolder holder = new RecipeHolder(safeIdx);
        Inventory inv = Bukkit.createInventory(holder, 45, ColorUtil.color("&8Recipe (" + (safeIdx + 1) + "/" + recipes.size() + ")"));
        holder.setInventory(inv);

        ItemStack bg = ItemBuilder.glassPane(7);
        for (int i = 0; i < 45; i++) {
            inv.setItem(i, bg);
        }

        // Fill 3x3 crafting grid preview
        for (int i = 0; i < 9; i++) {
            RecipeManager.Ingredient ing = recipe.grid[i];
            if (ing == null) {
                inv.setItem(GRID_SLOTS[i], null);
            } else if (ing.skyblockId != null) {
                SkyblockItem def = plugin.getItemRegistry().getDefinition(ing.skyblockId);
                inv.setItem(GRID_SLOTS[i], def != null ? def.build(ing.amount) : new ItemStack(Material.BARRIER));
            } else {
                inv.setItem(GRID_SLOTS[i], new ItemStack(ing.material, Math.min(64, ing.amount), (short) ing.data));
            }
        }

        // Recipe info + unlock state (counts only the project's real recipes)
        RecipeCatalog.RecipeDef def = recipe.key == null ? null : RecipeCatalog.getByKey(recipe.key);
        boolean unlocked = recipe.key != null && plugin.getProgressionManager().isRecipeUnlocked(player, recipe.key);
        inv.setItem(4, new ItemBuilder(Material.BOOK, 1)
                .name("&a" + recipe.name)
                .lore(
                        "&7Category: &f" + (def == null ? "Uncategorized" : def.getCategory().getDisplayName()),
                        "&7Recipe Book: " + (unlocked ? "&aUnlocked" : "&cNot unlocked yet"),
                        "",
                        "&7Craft this recipe once to unlock it."
                )
                .build());

        // Crafting arrow / icon and result
        inv.setItem(22, new ItemBuilder(Material.WORKBENCH, 1).name("&e\u279C Crafts Into").build());
        inv.setItem(24, recipe.result.clone());

        inv.setItem(SLOT_PREV, new ItemBuilder(Material.ARROW, 1).name("&ePrevious Recipe").build());
        inv.setItem(SLOT_BACK, new ItemBuilder(Material.BARRIER, 1).name("&cBack to Menu").build());
        inv.setItem(SLOT_NEXT, new ItemBuilder(Material.ARROW, 1).name("&eNext Recipe").build());

        player.openInventory(inv);
    }

    public static class RecipeHolder implements InventoryHolder {
        public final int index;
        private Inventory inventory;

        public RecipeHolder(int index) {
            this.index = index;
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
