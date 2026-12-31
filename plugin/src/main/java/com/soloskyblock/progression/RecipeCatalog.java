package com.soloskyblock.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Catalog of the project's REAL unlockable recipes: the 23 custom stacked recipes from
 * RecipeManager plus 9 common vanilla crafting recipes. Each entry maps to a category.
 * The Fakepixel scan counts are kept only as reference targets in RecipeCategory.
 */
public final class RecipeCatalog {

    public static final int REFERENCE_MENU_TARGET = 642;
    public static final int REFERENCE_DETAIL_TARGET = 1461;

    public static final class RecipeDef {
        private final String key;
        private final String displayName;
        private final RecipeCategory category;
        private final boolean custom;

        RecipeDef(String key, String displayName, RecipeCategory category, boolean custom) {
            this.key = key;
            this.displayName = displayName;
            this.category = category;
            this.custom = custom;
        }

        public String getKey() {
            return key;
        }

        public String getDisplayName() {
            return displayName;
        }

        public RecipeCategory getCategory() {
            return category;
        }

        /** True for RecipeManager custom stacked recipes, false for vanilla crafting recipes. */
        public boolean isCustom() {
            return custom;
        }
    }

    private static final Map<String, RecipeDef> BY_KEY = new LinkedHashMap<String, RecipeDef>();

    static {
        // Custom stacked recipes (must match RecipeManager keys)
        custom("enchanted_cobblestone", "Enchanted Cobblestone", RecipeCategory.MINING);
        custom("enchanted_coal", "Enchanted Coal", RecipeCategory.MINING);
        custom("enchanted_iron", "Enchanted Iron", RecipeCategory.MINING);
        custom("enchanted_gold", "Enchanted Gold", RecipeCategory.MINING);
        custom("enchanted_diamond", "Enchanted Diamond", RecipeCategory.MINING);
        custom("enchanted_oak_wood", "Enchanted Oak Wood", RecipeCategory.FORAGING);
        custom("enchanted_hay_bale", "Enchanted Hay Bale", RecipeCategory.FARMING);
        custom("minion_cobblestone", "Cobblestone Minion I", RecipeCategory.MINING);
        custom("minion_coal", "Coal Minion I", RecipeCategory.MINING);
        custom("minion_iron", "Iron Minion I", RecipeCategory.MINING);
        custom("minion_gold", "Gold Minion I", RecipeCategory.MINING);
        custom("minion_diamond", "Diamond Minion I", RecipeCategory.MINING);
        custom("minion_oak", "Oak Minion I", RecipeCategory.FORAGING);
        custom("minion_wheat", "Wheat Minion I", RecipeCategory.FARMING);
        custom("magical_water_bucket", "Magical Water Bucket", RecipeCategory.MINING);
        custom("compactor", "Compactor", RecipeCategory.MINING);
        custom("super_compactor_3000", "Super Compactor 3000", RecipeCategory.MINING);
        custom("budget_hopper", "Budget Hopper", RecipeCategory.MINING);
        custom("enchanted_lava_bucket", "Enchanted Lava Bucket", RecipeCategory.MINING);
        custom("grappling_hook", "Grappling Hook", RecipeCategory.COMBAT);
        custom("jungle_axe", "Jungle Axe", RecipeCategory.FORAGING);
        custom("aote", "Aspect of the End", RecipeCategory.COMBAT);
        custom("asotj", "Aspect of the Jerry", RecipeCategory.COMBAT);

        // Vanilla crafting recipes tracked in the recipe book
        vanilla("workbench", "Crafting Table", RecipeCategory.FORAGING);
        vanilla("wood_pickaxe", "Wooden Pickaxe", RecipeCategory.MINING);
        vanilla("wood_axe", "Wooden Axe", RecipeCategory.FORAGING);
        vanilla("wood_shovel", "Wooden Shovel", RecipeCategory.MINING);
        vanilla("wood_hoe", "Wooden Hoe", RecipeCategory.FARMING);
        vanilla("wood_sword", "Wooden Sword", RecipeCategory.COMBAT);
        vanilla("torch", "Torch", RecipeCategory.MINING);
        vanilla("chest", "Chest", RecipeCategory.FORAGING);
        vanilla("furnace", "Furnace", RecipeCategory.MINING);
    }

    private RecipeCatalog() {
    }

    private static void custom(String key, String name, RecipeCategory category) {
        BY_KEY.put(key, new RecipeDef(key, name, category, true));
    }

    private static void vanilla(String key, String name, RecipeCategory category) {
        BY_KEY.put(key, new RecipeDef(key, name, category, false));
    }

    public static List<RecipeDef> getAll() {
        return Collections.unmodifiableList(new ArrayList<RecipeDef>(BY_KEY.values()));
    }

    public static RecipeDef getByKey(String key) {
        return key == null ? null : BY_KEY.get(key.toLowerCase());
    }

    public static List<RecipeDef> getByCategory(RecipeCategory category) {
        List<RecipeDef> list = new ArrayList<RecipeDef>();
        for (RecipeDef def : BY_KEY.values()) {
            if (def.getCategory() == category) {
                list.add(def);
            }
        }
        return list;
    }

    /** Real number of recipes that the Recipe Book can track for a category. */
    public static int getProjectCount(RecipeCategory category) {
        return getByCategory(category).size();
    }

    public static int getProjectTotal() {
        return BY_KEY.size();
    }

    public static boolean isTracked(String key) {
        return key != null && BY_KEY.containsKey(key.toLowerCase());
    }
}
