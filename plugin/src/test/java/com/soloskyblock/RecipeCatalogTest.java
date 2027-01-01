package com.soloskyblock;

import com.soloskyblock.progression.RecipeCatalog;
import com.soloskyblock.progression.RecipeCategory;
import com.soloskyblock.progression.SkyblockPlayerData;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RecipeCatalogTest {

    @Test
    public void testReferenceCategoriesMatchScan() {
        assertEquals(162, RecipeCategory.FARMING.getReferenceTargetCount());
        assertEquals(234, RecipeCategory.MINING.getReferenceTargetCount());
        assertEquals(87, RecipeCategory.COMBAT.getReferenceTargetCount());
        assertEquals(81, RecipeCategory.FISHING.getReferenceTargetCount());
        assertEquals(40, RecipeCategory.FORAGING.getReferenceTargetCount());
        assertEquals(21, RecipeCategory.ALCHEMY.getReferenceTargetCount());
        assertEquals(136, RecipeCategory.SLAYER.getReferenceTargetCount());
        assertEquals(39, RecipeCategory.ENCHANTING.getReferenceTargetCount());
        assertEquals(24, RecipeCategory.TRADES.getReferenceTargetCount());
    }

    @Test
    public void testProjectRecipeCatalogIsRealAndUnique() {
        Set<String> keys = new HashSet<String>();
        int custom = 0;
        int vanilla = 0;
        for (RecipeCatalog.RecipeDef def : RecipeCatalog.getAll()) {
            assertTrue("Duplicate recipe key: " + def.getKey(), keys.add(def.getKey()));
            if (def.isCustom()) {
                custom++;
            } else {
                vanilla++;
            }
        }
        assertEquals(23, custom);
        assertEquals(9, vanilla);
        assertEquals(32, RecipeCatalog.getProjectTotal());
        assertEquals(RecipeCatalog.getProjectTotal(), RecipeCatalog.getByCategory(RecipeCategory.FARMING).size()
                + RecipeCatalog.getByCategory(RecipeCategory.MINING).size()
                + RecipeCatalog.getByCategory(RecipeCategory.COMBAT).size()
                + RecipeCatalog.getByCategory(RecipeCategory.FORAGING).size()
                + RecipeCatalog.getByCategory(RecipeCategory.FISHING).size()
                + RecipeCatalog.getByCategory(RecipeCategory.ALCHEMY).size()
                + RecipeCatalog.getByCategory(RecipeCategory.SLAYER).size()
                + RecipeCatalog.getByCategory(RecipeCategory.ENCHANTING).size()
                + RecipeCatalog.getByCategory(RecipeCategory.TRADES).size());
        assertEquals(0, RecipeCatalog.getByCategory(RecipeCategory.TRADES).size());
        assertTrue(RecipeCatalog.isTracked("enchanted_cobblestone"));
        assertTrue(RecipeCatalog.isTracked("workbench"));
        assertFalse(RecipeCatalog.isTracked("not_a_recipe"));
    }

    @Test
    public void testUnlockedCountOnlyCountsTrackedRecipes() {
        SkyblockPlayerData data = new SkyblockPlayerData(1L);
        assertEquals(0, data.getUnlockedRecipeCount());
        assertTrue(data.unlockRecipe("enchanted_cobblestone"));
        assertFalse(data.unlockRecipe("enchanted_cobblestone"));
        data.unlockRecipe("workbench");
        data.unlockRecipe("unknown_recipe_key");
        assertEquals(2, data.getUnlockedRecipeCount());
        assertTrue(data.hasUnlockedRecipe("ENCHANTED_COBBLESTONE"));
        assertFalse(data.hasUnlockedRecipe("aote"));
    }
}
