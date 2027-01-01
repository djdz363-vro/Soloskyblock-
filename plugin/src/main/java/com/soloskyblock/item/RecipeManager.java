package com.soloskyblock.item;

import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.minion.MinionType;
import com.soloskyblock.util.ItemTagUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Custom stacked crafting recipes matching Hypixel Skyblock (160x Enchanted items, Minion I, tools, upgrades).
 * Works reliably on 1.8.8/1.8.9 because Bukkit's ShapedRecipe ignores stack counts > 1.
 */
public class RecipeManager implements Listener {

    private final SoloSkyblockPlugin plugin;
    private final List<CustomRecipe> recipes = new ArrayList<CustomRecipe>();

    public RecipeManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
        registerRecipes();
    }

    private void registerRecipes() {
        // Enchanted materials: exact Hypixel Skyblock 32-per-slot cross (160 total)
        addEnchantedCross("enchanted_cobblestone", Material.COBBLESTONE, 0);
        addEnchantedCross("enchanted_coal", Material.COAL, 0);
        addEnchantedCross("enchanted_iron", Material.IRON_INGOT, 0);
        addEnchantedCross("enchanted_gold", Material.GOLD_INGOT, 0);
        addEnchantedCross("enchanted_diamond", Material.DIAMOND, 0);
        addEnchantedCross("enchanted_oak_wood", Material.LOG, 0);
        addEnchantedCross("enchanted_hay_bale", Material.WHEAT, 0);

        // Starter Minions (80x resource around matching wooden tool = 10 per outer slot)
        addMinionRecipe(MinionType.COBBLESTONE, Material.COBBLESTONE, Material.WOOD_PICKAXE);
        addMinionRecipe(MinionType.COAL, Material.COAL, Material.WOOD_PICKAXE);
        addMinionRecipe(MinionType.IRON, Material.IRON_INGOT, Material.WOOD_PICKAXE);
        addMinionRecipe(MinionType.GOLD, Material.GOLD_INGOT, Material.WOOD_PICKAXE);
        addMinionRecipe(MinionType.DIAMOND, Material.DIAMOND, Material.WOOD_PICKAXE);
        addMinionRecipe(MinionType.OAK, Material.LOG, Material.WOOD_AXE);
        addMinionRecipe(MinionType.WHEAT, Material.WHEAT, Material.WOOD_HOE);

        // Utility & iconic items
        recipes.add(new CustomRecipe(
                "Magical Water Bucket",
                plugin.getItemRegistry().createItem("magical_water_bucket", 1),
                new Ingredient[]{
                        null, ing(Material.IRON_INGOT, 1), null,
                        ing(Material.IRON_INGOT, 1), ing(Material.WATER_BUCKET, 1), ing(Material.IRON_INGOT, 1),
                        null, ingSb("enchanted_iron", 1), null
                }
        ));

        recipes.add(new CustomRecipe(
                "Compactor",
                plugin.getItemRegistry().createItem("compactor", 1),
                new Ingredient[]{
                        ing(Material.COBBLESTONE, 1), ing(Material.COBBLESTONE, 1), ing(Material.COBBLESTONE, 1),
                        ing(Material.COBBLESTONE, 1), ing(Material.REDSTONE, 1), ing(Material.COBBLESTONE, 1),
                        ing(Material.COBBLESTONE, 1), ing(Material.PISTON_BASE, 1), ing(Material.COBBLESTONE, 1)
                }
        ));

        recipes.add(new CustomRecipe(
                "Super Compactor 3000",
                plugin.getItemRegistry().createItem("super_compactor_3000", 1),
                new Ingredient[]{
                        ingSb("enchanted_cobblestone", 1), ingSb("enchanted_cobblestone", 1), ingSb("enchanted_cobblestone", 1),
                        ingSb("enchanted_cobblestone", 1), null, ingSb("enchanted_cobblestone", 1),
                        ingSb("enchanted_cobblestone", 1), ing(Material.REDSTONE_BLOCK, 1), ingSb("enchanted_cobblestone", 1)
                }
        ));

        recipes.add(new CustomRecipe(
                "Budget Hopper",
                plugin.getItemRegistry().createItem("budget_hopper", 1),
                new Ingredient[]{
                        ingSb("enchanted_iron", 1), null, ingSb("enchanted_iron", 1),
                        ingSb("enchanted_iron", 1), ing(Material.CHEST, 1), ingSb("enchanted_iron", 1),
                        null, ingSb("enchanted_iron", 1), null
                }
        ));

        recipes.add(new CustomRecipe(
                "Enchanted Lava Bucket",
                plugin.getItemRegistry().createItem("enchanted_lava_bucket", 1),
                new Ingredient[]{
                        null, null, null,
                        ingSb("enchanted_iron", 1), ingSb("enchanted_coal", 2), ingSb("enchanted_iron", 1),
                        null, ingSb("enchanted_iron", 1), null
                }
        ));

        recipes.add(new CustomRecipe(
                "Grappling Hook",
                plugin.getItemRegistry().createItem("grappling_hook", 1),
                new Ingredient[]{
                        ing(Material.STRING, 1), ing(Material.STRING, 1), null,
                        ing(Material.STRING, 1), ing(Material.STICK, 1), null,
                        null, null, ing(Material.IRON_INGOT, 1)
                }
        ));

        recipes.add(new CustomRecipe(
                "Jungle Axe",
                plugin.getItemRegistry().createItem("jungle_axe", 1),
                new Ingredient[]{
                        ingSb("enchanted_oak_wood", 1), ingSb("enchanted_oak_wood", 1), null,
                        ingSb("enchanted_oak_wood", 1), ing(Material.STICK, 1), null,
                        null, ing(Material.STICK, 1), null
                }
        ));

        recipes.add(new CustomRecipe(
                "Aspect of the End",
                plugin.getItemRegistry().createItem("aote", 1),
                new Ingredient[]{
                        null, ingSb("enchanted_diamond", 1), null,
                        null, ingSb("enchanted_diamond", 1), null,
                        null, ing(Material.ENDER_PEARL, 16), null
                }
        ));

        recipes.add(new CustomRecipe(
                "Aspect of the Jerry",
                plugin.getItemRegistry().createItem("asotj", 1),
                new Ingredient[]{
                        null, ingSb("move_jerry", 1), null,
                        null, ingSb("move_jerry", 1), null,
                        null, ing(Material.STICK, 1), null
                }
        ));
    }

    private void addEnchantedCross(String resultId, Material rawMat, int data) {
        ItemStack result = plugin.getItemRegistry().createItem(resultId, 1);
        if (result == null) return;
        recipes.add(new CustomRecipe(
                result.getItemMeta().getDisplayName(),
                result,
                new Ingredient[]{
                        null, ing(rawMat, data, 32), null,
                        ing(rawMat, data, 32), ing(rawMat, data, 32), ing(rawMat, data, 32),
                        null, ing(rawMat, data, 32), null
                }
        ));
    }

    private void addMinionRecipe(MinionType type, Material mat, Material centerTool) {
        ItemStack result = plugin.getMinionManager().createMinionItem(type, 1);
        recipes.add(new CustomRecipe(
                type.getDisplayName() + " Minion I",
                result,
                new Ingredient[]{
                        ing(mat, 10), ing(mat, 10), ing(mat, 10),
                        ing(mat, 10), ing(centerTool, 1), ing(mat, 10),
                        ing(mat, 10), ing(mat, 10), ing(mat, 10)
                }
        ));
    }

    private static Ingredient ing(Material mat, int amount) {
        return new Ingredient(mat, 0, amount, null);
    }

    private static Ingredient ing(Material mat, int data, int amount) {
        return new Ingredient(mat, data, amount, null);
    }

    private static Ingredient ingSb(String sbId, int amount) {
        return new Ingredient(null, 0, amount, sbId);
    }

    public List<CustomRecipe> getRecipes() {
        return Collections.unmodifiableList(recipes);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        CraftingInventory inv = event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix == null) {
            return;
        }
        CustomRecipe matched = matrix.length == 9 ? findMatching(matrix) : null;
        if (matched != null) {
            inv.setResult(matched.result.clone());
            return;
        }
        // Custom SkyBlock items may only be consumed by registered custom
        // recipes, never by an ordinary 2x2 or 3x3 vanilla recipe.
        if (containsSkyblockItem(matrix)) {
            inv.setResult(null);
        }
    }

    private boolean containsSkyblockItem(ItemStack[] matrix) {
        if (matrix == null) {
            return false;
        }
        for (ItemStack stack : matrix) {
            if (stack != null && stack.getType() != Material.AIR
                    && ItemTagUtil.getSkyblockId(stack) != null) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCustomItemPlace(BlockPlaceEvent event) {
        ItemStack hand = event.getItemInHand();
        if (ItemTagUtil.getSkyblockId(hand) != null
                && ItemTagUtil.getTag(hand, "minion_type") == null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchantedLavaBucketEmpty(PlayerBucketEmptyEvent event) {
        if ("enchanted_lava_bucket".equals(
                ItemTagUtil.getSkyblockId(event.getPlayer().getItemInHand()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCustomItemSmelt(FurnaceSmeltEvent event) {
        if (ItemTagUtil.getSkyblockId(event.getSource()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCustomItemBurn(FurnaceBurnEvent event) {
        if (ItemTagUtil.getSkyblockId(event.getFuel()) != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!(event.getInventory() instanceof CraftingInventory)) {
            return;
        }
        CraftingInventory inv = (CraftingInventory) event.getInventory();
        ItemStack[] matrix = inv.getMatrix();
        if (matrix == null) {
            return;
        }
        CustomRecipe matched = matrix.length == 9 ? findMatching(matrix) : null;
        if (matched == null) {
            if (containsSkyblockItem(matrix)) {
                event.setCancelled(true);
            }
            return;
        }

        // Prevent shift-click duplication on custom stacked recipes
        if (event.isShiftClick()) {
            event.setCancelled(true);
            if (event.getWhoClicked() instanceof Player) {
                ((Player) event.getWhoClicked()).sendMessage("§cClick normally to craft this custom recipe!");
            }
            return;
        }

        // Consume exact required stack sizes
        ItemStack cursor = event.getCursor();
        if (cursor != null && cursor.getType() != Material.AIR) {
            if (!cursor.isSimilar(matched.result) || cursor.getAmount() + matched.result.getAmount() > cursor.getMaxStackSize()) {
                event.setCancelled(true);
                return;
            }
        }
        event.setCancelled(true);
        for (int i = 0; i < 9; i++) {
            Ingredient req = matched.grid[i];
            if (req == null) {
                continue;
            }
            ItemStack slot = matrix[i];
            if (slot.getAmount() <= req.amount) {
                matrix[i] = null;
            } else {
                slot.setAmount(slot.getAmount() - req.amount);
            }
        }
        inv.setMatrix(matrix);
        if (cursor == null || cursor.getType() == Material.AIR) {
            event.setCursor(matched.result.clone());
        } else {
            cursor.setAmount(cursor.getAmount() + matched.result.getAmount());
            event.setCursor(cursor);
        }

        // The custom crafting event is cancelled to consume stacked ingredients safely.
        // Record the completed recipe manually; the monitor listener ignores cancelled events.
        if (event.getWhoClicked() instanceof Player && plugin.getProgressionManager() != null) {
            Player crafter = (Player) event.getWhoClicked();
            String recipeKey = ItemTagUtil.getSkyblockId(matched.result);
            if (recipeKey == null) {
                String minionTypeForRecipe = ItemTagUtil.getTag(matched.result, "minion_type");
                if (minionTypeForRecipe != null) {
                    recipeKey = "minion_" + minionTypeForRecipe.toLowerCase(java.util.Locale.US);
                }
            }
            plugin.getProgressionManager().recordCraft(crafter, matched.result.clone(), recipeKey);
        }

        // Record minion craft bonus slot if applicable
        if (event.getWhoClicked() instanceof Player) {
            String minionType = ItemTagUtil.getTag(matched.result, "minion_type");
            if (minionType != null) {
                Player p = (Player) event.getWhoClicked();
                if (plugin.getIslandManager().getIsland(p.getUniqueId()) != null) {
                    plugin.getIslandManager().getIsland(p.getUniqueId()).recordCraftedMinion(minionType, 1);
                }
            }
            // Refresh preview
            CustomRecipe next = findMatching(matrix);
            inv.setResult(next != null ? next.result.clone() : null);
        }
    }

    private CustomRecipe findMatching(ItemStack[] matrix) {
        for (CustomRecipe recipe : recipes) {
            if (recipe.matches(matrix)) {
                return recipe;
            }
        }
        return null;
    }

    public static class Ingredient {
        public final Material material;
        public final int data;
        public final int amount;
        public final String skyblockId;

        public Ingredient(Material material, int data, int amount, String skyblockId) {
            this.material = material;
            this.data = data;
            this.amount = amount;
            this.skyblockId = skyblockId;
        }

        public boolean matches(ItemStack stack) {
            if (stack == null || stack.getType() == Material.AIR) {
                return false;
            }
            if (stack.getAmount() < amount) {
                return false;
            }
            if (skyblockId != null) {
                return skyblockId.equalsIgnoreCase(ItemTagUtil.getSkyblockId(stack));
            }
            return ItemTagUtil.getSkyblockId(stack) == null
                    && stack.getType() == material
                    && stack.getDurability() == data;
        }
    }

    public static class CustomRecipe {
        public final String name;
        public final ItemStack result;
        public final Ingredient[] grid;

        public CustomRecipe(String name, ItemStack result, Ingredient[] grid) {
            this.name = name;
            this.result = result;
            this.grid = grid;
        }

        public boolean matches(ItemStack[] matrix) {
            for (int i = 0; i < 9; i++) {
                Ingredient req = grid[i];
                ItemStack actual = matrix[i];
                if (req == null) {
                    if (actual != null && actual.getType() != Material.AIR) {
                        return false;
                    }
                } else {
                    if (!req.matches(actual)) {
                        return false;
                    }
                }
            }
            return true;
        }
    }
}
