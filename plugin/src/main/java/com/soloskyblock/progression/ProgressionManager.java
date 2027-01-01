package com.soloskyblock.progression;

import com.soloskyblock.util.SafeYaml;
import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.island.IslandData;
import com.soloskyblock.util.ColorUtil;
import com.soloskyblock.util.ItemTagUtil;
import com.soloskyblock.util.NmsUtil;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Loads, saves and updates all per-player progression: skills, collections, recipe unlocks,
 * SkyBlock leveling, quests and personal settings (data/progression.yml).
 */
public class ProgressionManager {

    private static final Map<Material, String> VANILLA_RECIPE_KEYS = new HashMap<Material, String>();
    private static final Map<String, String> CUSTOM_ITEM_COLLECTIONS = new HashMap<String, String>();
    private static final Map<String, String> CUSTOM_RECIPE_TO_COLLECTION = new HashMap<String, String>();

    static {
        VANILLA_RECIPE_KEYS.put(Material.WORKBENCH, "workbench");
        VANILLA_RECIPE_KEYS.put(Material.WOOD_PICKAXE, "wood_pickaxe");
        VANILLA_RECIPE_KEYS.put(Material.WOOD_AXE, "wood_axe");
        VANILLA_RECIPE_KEYS.put(Material.WOOD_SPADE, "wood_shovel");
        VANILLA_RECIPE_KEYS.put(Material.WOOD_HOE, "wood_hoe");
        VANILLA_RECIPE_KEYS.put(Material.WOOD_SWORD, "wood_sword");
        VANILLA_RECIPE_KEYS.put(Material.TORCH, "torch");
        VANILLA_RECIPE_KEYS.put(Material.CHEST, "chest");
        VANILLA_RECIPE_KEYS.put(Material.FURNACE, "furnace");

        CUSTOM_ITEM_COLLECTIONS.put("enchanted_cobblestone", "cobblestone");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_coal", "coal");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_iron", "iron");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_gold", "gold");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_diamond", "diamond");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_oak_wood", "oak_wood");
        CUSTOM_ITEM_COLLECTIONS.put("enchanted_hay_bale", "wheat");

        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_cobblestone", "cobblestone");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_coal", "coal");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_iron", "iron");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_gold", "gold");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_diamond", "diamond");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_oak_wood", "oak_wood");
        CUSTOM_RECIPE_TO_COLLECTION.put("enchanted_hay_bale", "wheat");
    }

    private final SoloSkyblockPlugin plugin;
    private final File dataFile;
    private final Map<UUID, SkyblockPlayerData> dataMap = new HashMap<UUID, SkyblockPlayerData>();

    public ProgressionManager(SoloSkyblockPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data/progression.yml");
        load();
    }

    // ---- Data access ----

    public SkyblockPlayerData getData(UUID uuid) {
        SkyblockPlayerData data = dataMap.get(uuid);
        if (data == null) {
            data = new SkyblockPlayerData(System.currentTimeMillis());
            dataMap.put(uuid, data);
        }
        return data;
    }

    public SkyblockPlayerData getData(Player player) {
        return getData(player.getUniqueId());
    }

    public boolean hasData(UUID uuid) {
        return dataMap.containsKey(uuid);
    }

    private long skillBaseXp() {
        return Math.max(1L, plugin.getConfig().getLong("progression.skill-xp-base", SkillMath.DEFAULT_BASE_XP));
    }

    private int skillMaxLevel() {
        return Math.max(1, plugin.getConfig().getInt("progression.skill-max-level", SkillMath.DEFAULT_MAX_LEVEL));
    }

    public int getSkillLevel(SkyblockPlayerData data, SkillType skill) {
        return SkillMath.levelFromXp(data.getSkillXp(skill), skillBaseXp(), skillMaxLevel());
    }

    public long getSkillBaseXp() {
        return skillBaseXp();
    }

    public int getSkillMaxLevel() {
        return skillMaxLevel();
    }

    // ---- Skills ----

    public void addSkillXp(Player player, SkillType skill, long amount) {
        if (player == null || skill == null || amount <= 0L) {
            return;
        }
        SkyblockPlayerData data = getData(player);
        long base = skillBaseXp();
        int max = skillMaxLevel();
        long oldXp = data.getSkillXp(skill);
        int oldLevel = SkillMath.levelFromXp(oldXp, base, max);
        long newXp = oldXp + amount;
        int newLevel = SkillMath.levelFromXp(newXp, base, max);
        data.setSkillXp(skill, newXp);
        plugin.getPlayerManager().showXpGain(player, skill.getDisplayName(), amount);
        if (newLevel > oldLevel) {
            for (int level = oldLevel + 1; level <= newLevel; level++) {
                grantSkillLevelReward(player, data, skill, level);
            }
        }
    }

    private void grantSkillLevelReward(Player player, SkyblockPlayerData data, SkillType skill, int level) {
        int skillLevelXp = plugin.getConfig().getInt("progression.skyblock-xp-per-skill-level", 5);
        double skillLevelCoins = plugin.getConfig().getDouble("progression.coins-per-skill-level", 25.0);
        player.sendMessage(ColorUtil.color("&a&lSKILL LEVEL UP! &e" + skill.getDisplayName() + " &7is now &6Level " + level
                + " &7(&b+" + skillLevelXp + " Skyblock XP&7, &6+" + ColorUtil.formatCoins(skillLevelCoins) + " Coins&7)"));
        NmsUtil.playSoundSafe(player, "LEVEL_UP", 0.8f, 1.4f);
        addSkyblockXp(player, data, skillLevelXp, "Skill Level Up");
        grantCoins(player, skillLevelCoins);
    }

    // ---- Collections ----

    public void addCollection(Player player, String collectionKey, long amount) {
        if (player == null || collectionKey == null || amount <= 0L) {
            return;
        }
        CollectionItem item = CollectionCatalog.getByKey(collectionKey);
        if (item == null || !item.isTrackable()) {
            return;
        }
        SkyblockPlayerData data = getData(player);
        long oldCount = data.getCollectionCount(collectionKey);
        long newCount = oldCount + amount;
        int oldTier = CollectionMath.tierForCount(oldCount);
        int newTier = CollectionMath.tierForCount(newCount);
        data.setCollectionCount(collectionKey, newCount);
        if (newTier > oldTier) {
            int xpPerTier = plugin.getConfig().getInt("progression.skyblock-xp-per-collection-tier", 4);
            for (int tier = oldTier + 1; tier <= newTier; tier++) {
                player.sendMessage(ColorUtil.color("&a&lCOLLECTION UNLOCKED! &e" + item.getDisplayName()
                        + " " + CollectionMath.tierName(tier) + " &7(&b+" + xpPerTier + " Skyblock XP&7)"));
                NmsUtil.playSoundSafe(player, "ORB_PICKUP", 0.8f, 1.3f);
                addSkyblockXp(player, data, xpPerTier, "Collection Tier Up");
            }
        }
    }

    /** Records an obtained ItemStack (pickup, craft result, minion collect) into collections. */
    public void recordCollectedItem(Player player, ItemStack stack, long amount) {
        if (player == null || stack == null || stack.getType() == Material.AIR || amount <= 0L) {
            return;
        }
        String key = resolveCollectionKey(stack);
        if (key != null) {
            addCollection(player, key, amount);
        }
    }

    public String resolveCollectionKey(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        String sbId = ItemTagUtil.getSkyblockId(stack);
        if (sbId != null) {
            return CUSTOM_ITEM_COLLECTIONS.get(sbId.toLowerCase());
        }
        CollectionItem item = CollectionCatalog.getByItem(stack.getType(), stack.getDurability());
        return item == null ? null : item.getKey();
    }

    // ---- Recipe unlocks ----

    public boolean unlockRecipe(Player player, String key) {
        if (player == null || key == null || !RecipeCatalog.isTracked(key)) {
            return false;
        }
        SkyblockPlayerData data = getData(player);
        if (data.unlockRecipe(key)) {
            RecipeCatalog.RecipeDef def = RecipeCatalog.getByKey(key);
            if (def != null) {
                player.sendMessage(ColorUtil.color("&eRecipe unlocked: &f" + def.getDisplayName()
                        + " &7(" + def.getCategory().getDisplayName() + ")"));
            }
            return true;
        }
        return false;
    }

    public boolean isRecipeUnlocked(Player player, String key) {
        return getData(player).hasUnlockedRecipe(key);
    }

    // ---- SkyBlock Leveling ----

    public void addSkyblockXp(Player player, long amount, String reason) {
        if (player == null || amount <= 0L) {
            return;
        }
        addSkyblockXp(player, getData(player), amount, reason);
    }

    private void addSkyblockXp(Player player, SkyblockPlayerData data, long amount, String reason) {
        if (amount <= 0L) {
            return;
        }
        long oldXp = data.getSkyblockXp();
        int oldLevel = LevelingMath.levelForXp(oldXp);
        long newXp = oldXp + amount;
        int newLevel = LevelingMath.levelForXp(newXp);
        data.setSkyblockXp(newXp);
        plugin.getPlayerManager().showXpGain(player, "SkyBlock", amount);
        if (newLevel > oldLevel) {
            player.sendMessage(ColorUtil.color("&b&lSKYBLOCK LEVEL UP! &7You are now SkyBlock Level &6" + newLevel + "&7!"));
            NmsUtil.playSoundSafe(player, "LEVEL_UP", 1.0f, 1.0f);
        }
    }

    // ---- Quests ----

    /**
     * Advances one quest objective. Returns true when the quest becomes complete on this call.
     */
    public boolean advanceQuest(Player player, String questId, String objectiveId, int amount) {
        if (player == null || amount <= 0) {
            return false;
        }
        QuestCatalog.Quest quest = QuestCatalog.getById(questId);
        if (quest == null) {
            return false;
        }
        QuestCatalog.Objective objective = quest.getObjective(objectiveId);
        if (objective == null) {
            return false;
        }
        SkyblockPlayerData data = getData(player);
        if (data.hasQuestRewardClaimed(questId)) {
            return false;
        }
        int current = data.getQuestProgress(questId, objectiveId);
        int next = Math.min(objective.getTarget(), current + amount);
        if (next == current) {
            return false;
        }
        data.setQuestProgress(questId, objectiveId, next);
        if (data.isQuestComplete(questId)) {
            data.markQuestRewardClaimed(questId);
            completeQuest(player, data, quest);
            return true;
        }
        return false;
    }

    private void completeQuest(Player player, SkyblockPlayerData data, QuestCatalog.Quest quest) {
        player.sendMessage(ColorUtil.color("&a&lQUEST COMPLETE! &e" + quest.getTitle()
                + " &7(&b+" + quest.getRewardSkyblockXp() + " Skyblock XP&7, &6+"
                + ColorUtil.formatCoins(quest.getRewardCoins()) + " Coins&7)"));
        NmsUtil.playSoundSafe(player, "LEVEL_UP", 1.0f, 1.2f);
        addSkyblockXp(player, data, quest.getRewardSkyblockXp(), "Quest Complete");
        grantCoins(player, quest.getRewardCoins());
    }

    private void grantCoins(Player player, double amount) {
        if (amount <= 0.0) {
            return;
        }
        IslandData island = plugin.getIslandManager().getIsland(player.getUniqueId());
        if (island != null) {
            island.addCoins(amount);
        }
    }

    /** First incomplete quest objective, used for the scoreboard "Objective" section. */
    public String getCurrentObjectiveText(SkyblockPlayerData data) {
        for (QuestCatalog.Quest quest : QuestCatalog.getAll()) {
            if (data.hasQuestRewardClaimed(quest.getId())) {
                continue;
            }
            for (QuestCatalog.Objective objective : quest.getObjectives()) {
                if (data.getQuestProgress(quest.getId(), objective.getId()) < objective.getTarget()) {
                    return objective.getText();
                }
            }
        }
        return "Explore your Private Island!";
    }

    // ---- Gameplay hooks ----

    public void recordBlockBreak(Player player, Block block) {
        if (player == null || block == null) {
            return;
        }
        Material type = block.getType();
        if (isCrop(type) && isMatureCrop(block)) {
            addSkillXp(player, SkillType.FARMING, plugin.getConfig().getLong("progression.farming-xp-per-crop", 1L));
            advanceQuest(player, "first_harvest", "break_crops", 1);
        } else if (type == Material.LOG || type == Material.LOG_2) {
            addSkillXp(player, SkillType.FORAGING, plugin.getConfig().getLong("progression.foraging-xp-per-log", 2L));
            advanceQuest(player, "skyblock_basics", "break_log", 1);
        } else if (isMiningBlock(type)) {
            addSkillXp(player, SkillType.MINING, plugin.getConfig().getLong("progression.mining-xp-per-block", 1L));
            advanceQuest(player, "mining_starter", "mine_blocks", 1);
        }
    }

    private static boolean isMatureCrop(Block block) {
        Material type = block.getType();
        byte data = block.getData();
        if (type == Material.CROPS || type == Material.CARROT || type == Material.POTATO) {
            return data >= 7;
        }
        if (type == Material.NETHER_WARTS) {
            return data >= 3;
        }
        if (type == Material.COCOA) {
            return (data & 0xC) == 0x8;
        }
        // Whole-block harvests have no separate age value in this hook.
        return true;
    }

    public static boolean isCrop(Material type) {
        return type == Material.CROPS || type == Material.CARROT || type == Material.POTATO
                || type == Material.PUMPKIN || type == Material.MELON_BLOCK || type == Material.SUGAR_CANE_BLOCK
                || type == Material.CACTUS || type == Material.NETHER_WARTS || type == Material.COCOA
                || type == Material.BROWN_MUSHROOM || type == Material.RED_MUSHROOM;
    }

    public static boolean isMiningBlock(Material type) {
        return type == Material.STONE || type == Material.COBBLESTONE
                || type == Material.COAL_ORE || type == Material.IRON_ORE || type == Material.GOLD_ORE
                || type == Material.DIAMOND_ORE || type == Material.EMERALD_ORE || type == Material.LAPIS_ORE
                || type == Material.REDSTONE_ORE || type == Material.GLOWING_REDSTONE_ORE
                || type == Material.QUARTZ_ORE || type == Material.OBSIDIAN || type == Material.GLOWSTONE;
    }

    public void recordMobKill(Player player, org.bukkit.entity.LivingEntity entity) {
        if (player == null || entity == null) {
            return;
        }
        if (entity instanceof org.bukkit.entity.Monster) {
            addSkillXp(player, SkillType.COMBAT, plugin.getConfig().getLong("progression.combat-xp-per-kill", 4L));
        }
    }

    public void recordFish(Player player) {
        if (player == null) {
            return;
        }
        addSkillXp(player, SkillType.FISHING, plugin.getConfig().getLong("progression.fishing-xp-per-catch", 5L));
    }

    /** Called when a vanilla or custom recipe is crafted. */
    public void recordCraft(Player player, ItemStack result, String customRecipeKey) {
        if (player == null || result == null || result.getType() == Material.AIR) {
            return;
        }
        addSkillXp(player, SkillType.CARPENTRY, plugin.getConfig().getLong("progression.carpentry-xp-per-craft", 5L));

        String key = customRecipeKey;
        if (key == null) {
            key = VANILLA_RECIPE_KEYS.get(result.getType());
        }
        if (key != null && RecipeCatalog.isTracked(key)) {
            unlockRecipe(player, key);
            if (key.equals("workbench")) {
                advanceQuest(player, "skyblock_basics", "craft_workbench", 1);
            } else if (key.equals("wood_pickaxe")) {
                advanceQuest(player, "skyblock_basics", "craft_wood_pickaxe", 1);
            }
        }

        String collectionKey = customRecipeKey != null ? CUSTOM_RECIPE_TO_COLLECTION.get(customRecipeKey) : null;
        if (collectionKey != null) {
            addCollection(player, collectionKey, result.getAmount());
        } else {
            recordCollectedItem(player, result, result.getAmount());
        }
    }

    /** Called when a player collects items from a minion. */
    public void recordMinionCollect(Player player, ItemStack stack, int amount) {
        if (player == null || amount <= 0) {
            return;
        }
        recordCollectedItem(player, stack, amount);
        advanceQuest(player, "minion_helper", "collect_from_minion", amount);
    }

    public void recordPickup(Player player, ItemStack stack) {
        recordPickup(player, stack, stack == null ? 0L : stack.getAmount());
    }

    /** Records only the quantity actually picked up when an item stack splits. */
    public void recordPickup(Player player, ItemStack stack, long amount) {
        if (player == null || stack == null || amount <= 0L) {
            return;
        }
        recordCollectedItem(player, stack, amount);
    }

    // ---- Load / Save ----

    public void load() {
        dataMap.clear();
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration cfg = SafeYaml.load(dataFile);
        ConfigurationSection players = cfg.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String key : players.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection sec = players.getConfigurationSection(key);
                if (sec == null) {
                    continue;
                }
                SkyblockPlayerData data = new SkyblockPlayerData(sec.getLong("created-at", System.currentTimeMillis()));
                data.setSkyblockXp(sec.getLong("skyblock-xp", 0L));
                ConfigurationSection skills = sec.getConfigurationSection("skills");
                if (skills != null) {
                    for (String skillName : skills.getKeys(false)) {
                        SkillType skill = SkillType.fromString(skillName);
                        if (skill != null) {
                            data.setSkillXp(skill, skills.getLong(skillName, 0L));
                        }
                    }
                }
                ConfigurationSection collections = sec.getConfigurationSection("collections");
                if (collections != null) {
                    for (String itemKey : collections.getKeys(false)) {
                        data.setCollectionCount(itemKey, collections.getLong(itemKey, 0L));
                    }
                }
                for (String recipe : sec.getStringList("unlocked-recipes")) {
                    data.unlockRecipe(recipe);
                }
                ConfigurationSection quests = sec.getConfigurationSection("quests-progress");
                if (quests != null) {
                    for (String questId : quests.getKeys(false)) {
                        ConfigurationSection questSec = quests.getConfigurationSection(questId);
                        if (questSec == null) {
                            continue;
                        }
                        for (String objectiveId : questSec.getKeys(false)) {
                            data.setQuestProgress(questId, objectiveId, questSec.getInt(objectiveId, 0));
                        }
                    }
                }
                for (String questId : sec.getStringList("completed-quests")) {
                    data.markQuestRewardClaimed(questId);
                }
                ConfigurationSection settings = sec.getConfigurationSection("settings");
                if (settings != null) {
                    data.setScoreboardEnabled(settings.getBoolean("scoreboard", true));
                    data.setActionBarEnabled(settings.getBoolean("action-bar", true));
                    data.setHidePets(settings.getBoolean("hide-pets", false));
                    data.setConvertPetToItem(settings.getBoolean("convert-pet", false));
                    data.setPaperIcons(settings.getBoolean("paper-icons", false));
                }
                dataMap.put(uuid, data);
            } catch (Exception ex) {
                plugin.getLogger().warning("Failed to load progression for " + key + ": " + ex.getMessage());
            }
        }
    }

    public void save() {
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, SkyblockPlayerData> entry : dataMap.entrySet()) {
            String path = "players." + entry.getKey().toString();
            SkyblockPlayerData data = entry.getValue();
            cfg.set(path + ".created-at", data.getCreatedAtMillis());
            cfg.set(path + ".skyblock-xp", data.getSkyblockXp());
            for (SkillType skill : SkillType.values()) {
                cfg.set(path + ".skills." + skill.name(), data.getSkillXp(skill));
            }
            for (Map.Entry<String, Long> col : data.getCollections().entrySet()) {
                cfg.set(path + ".collections." + col.getKey(), col.getValue());
            }
            cfg.set(path + ".unlocked-recipes", new java.util.ArrayList<String>(data.getUnlockedRecipes()));
            for (Map.Entry<String, Map<String, Integer>> quest : data.getQuestProgressMap().entrySet()) {
                for (Map.Entry<String, Integer> obj : quest.getValue().entrySet()) {
                    cfg.set(path + ".quests-progress." + quest.getKey() + "." + obj.getKey(), obj.getValue());
                }
            }
            cfg.set(path + ".completed-quests", new java.util.ArrayList<String>(data.getCompletedQuests()));
            cfg.set(path + ".settings.scoreboard", data.isScoreboardEnabled());
            cfg.set(path + ".settings.action-bar", data.isActionBarEnabled());
            cfg.set(path + ".settings.hide-pets", data.isHidePets());
            cfg.set(path + ".settings.convert-pet", data.isConvertPetToItem());
            cfg.set(path + ".settings.paper-icons", data.isPaperIcons());
        }
        try {
            File parent = dataFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            SafeYaml.save(cfg, dataFile);
        } catch (IOException ex) {
            plugin.getLogger().severe("Failed to save progression.yml: " + ex.getMessage());
        }
    }
}
