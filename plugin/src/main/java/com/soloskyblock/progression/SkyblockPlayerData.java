package com.soloskyblock.progression;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Pure (Bukkit-free) persistent progression data for one player.
 * Loaded and saved by ProgressionManager in data/progression.yml.
 */
public class SkyblockPlayerData {

    private final Map<SkillType, Long> skillXp = new EnumMap<SkillType, Long>(SkillType.class);
    private final Map<String, Long> collections = new HashMap<String, Long>();
    private final Set<String> unlockedRecipes = new HashSet<String>();
    private final Map<String, Map<String, Integer>> questProgress = new HashMap<String, Map<String, Integer>>();
    private final Set<String> completedQuests = new HashSet<String>();

    private long skyblockXp = 0L;
    private long createdAtMillis = 0L;

    // Personal settings
    private boolean scoreboardEnabled = true;
    private boolean actionBarEnabled = true;
    private boolean hidePets = false;
    private boolean convertPetToItem = false;
    private boolean paperIcons = false;

    public SkyblockPlayerData(long createdAtMillis) {
        this.createdAtMillis = createdAtMillis;
    }

    // ---- Skills ----

    public long getSkillXp(SkillType skill) {
        Long xp = skillXp.get(skill);
        return xp == null ? 0L : xp;
    }

    public void setSkillXp(SkillType skill, long xp) {
        skillXp.put(skill, Math.max(0L, xp));
    }

    public int getSkillLevel(SkillType skill, long baseXp, int maxLevel) {
        return SkillMath.levelFromXp(getSkillXp(skill), baseXp, maxLevel);
    }

    // ---- Collections ----

    public long getCollectionCount(String key) {
        Long value = collections.get(key);
        return value == null ? 0L : value;
    }

    public void setCollectionCount(String key, long count) {
        collections.put(key, Math.max(0L, count));
    }

    public Map<String, Long> getCollections() {
        return collections;
    }

    public int getCollectionTier(String key) {
        return CollectionMath.tierForCount(getCollectionCount(key));
    }

    // ---- Recipe unlocks ----

    public boolean hasUnlockedRecipe(String key) {
        return key != null && unlockedRecipes.contains(key.toLowerCase());
    }

    /** Returns true if this call unlocked a new recipe. */
    public boolean unlockRecipe(String key) {
        if (key == null) {
            return false;
        }
        return unlockedRecipes.add(key.toLowerCase());
    }

    public Set<String> getUnlockedRecipes() {
        return unlockedRecipes;
    }

    public int getUnlockedRecipeCount() {
        int count = 0;
        for (String key : unlockedRecipes) {
            if (RecipeCatalog.isTracked(key)) {
                count++;
            }
        }
        return count;
    }

    // ---- SkyBlock Leveling ----

    public long getSkyblockXp() {
        return skyblockXp;
    }

    public void setSkyblockXp(long xp) {
        this.skyblockXp = Math.max(0L, xp);
    }

    public int getSkyblockLevel() {
        return LevelingMath.levelForXp(skyblockXp);
    }

    // ---- Quests ----

    public int getQuestProgress(String questId, String objectiveId) {
        Map<String, Integer> quest = questProgress.get(questId);
        if (quest == null) {
            return 0;
        }
        Integer value = quest.get(objectiveId);
        return value == null ? 0 : value;
    }

    public void setQuestProgress(String questId, String objectiveId, int value) {
        Map<String, Integer> quest = questProgress.get(questId);
        if (quest == null) {
            quest = new HashMap<String, Integer>();
            questProgress.put(questId, quest);
        }
        quest.put(objectiveId, Math.max(0, value));
    }

    public boolean isQuestComplete(String questId) {
        QuestCatalog.Quest quest = QuestCatalog.getById(questId);
        if (quest == null) {
            return false;
        }
        for (QuestCatalog.Objective objective : quest.getObjectives()) {
            if (getQuestProgress(questId, objective.getId()) < objective.getTarget()) {
                return false;
            }
        }
        return true;
    }

    public boolean hasQuestRewardClaimed(String questId) {
        return completedQuests.contains(questId);
    }

    public void markQuestRewardClaimed(String questId) {
        completedQuests.add(questId);
    }

    public Set<String> getCompletedQuests() {
        return completedQuests;
    }

    public Map<String, Map<String, Integer>> getQuestProgressMap() {
        return questProgress;
    }

    // ---- Profile / settings ----

    public long getCreatedAtMillis() {
        return createdAtMillis;
    }

    public void setCreatedAtMillis(long millis) {
        this.createdAtMillis = millis;
    }

    public boolean isScoreboardEnabled() {
        return scoreboardEnabled;
    }

    public void setScoreboardEnabled(boolean value) {
        this.scoreboardEnabled = value;
    }

    public boolean isActionBarEnabled() {
        return actionBarEnabled;
    }

    public void setActionBarEnabled(boolean value) {
        this.actionBarEnabled = value;
    }

    public boolean isHidePets() {
        return hidePets;
    }

    public void setHidePets(boolean value) {
        this.hidePets = value;
    }

    public boolean isConvertPetToItem() {
        return convertPetToItem;
    }

    public void setConvertPetToItem(boolean value) {
        this.convertPetToItem = value;
    }

    public boolean isPaperIcons() {
        return paperIcons;
    }

    public void setPaperIcons(boolean value) {
        this.paperIcons = value;
    }
}
