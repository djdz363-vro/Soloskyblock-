package com.soloskyblock.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Starter onboarding quests from the Fakepixel scan. Each objective maps to a real
 * gameplay hook in SoloSkyblock.
 */
public final class QuestCatalog {

    public static final class Objective {
        private final String id;
        private final String text;
        private final int target;
        private final String hook;

        Objective(String id, String text, int target, String hook) {
            this.id = id;
            this.text = text;
            this.target = target;
            this.hook = hook;
        }

        public String getId() {
            return id;
        }

        public String getText() {
            return text;
        }

        public int getTarget() {
            return target;
        }

        public String getHook() {
            return hook;
        }
    }

    public static final class Quest {
        private final String id;
        private final String title;
        private final List<Objective> objectives;
        private final int rewardSkyblockXp;
        private final double rewardCoins;

        Quest(String id, String title, List<Objective> objectives, int rewardSkyblockXp, double rewardCoins) {
            this.id = id;
            this.title = title;
            this.objectives = Collections.unmodifiableList(objectives);
            this.rewardSkyblockXp = rewardSkyblockXp;
            this.rewardCoins = rewardCoins;
        }

        public String getId() {
            return id;
        }

        public String getTitle() {
            return title;
        }

        public List<Objective> getObjectives() {
            return objectives;
        }

        public int getRewardSkyblockXp() {
            return rewardSkyblockXp;
        }

        public double getRewardCoins() {
            return rewardCoins;
        }

        public Objective getObjective(String objectiveId) {
            for (Objective objective : objectives) {
                if (objective.getId().equals(objectiveId)) {
                    return objective;
                }
            }
            return null;
        }
    }

    private static final List<Quest> QUESTS = new ArrayList<Quest>();
    private static final Map<String, Quest> BY_ID = new LinkedHashMap<String, Quest>();

    static {
        register(new Quest("skyblock_basics", "Skyblock Basics", objectives(
                obj("break_log", "Break a log.", 1, "Break any log block"),
                obj("craft_workbench", "Craft a workbench.", 1, "Craft a Crafting Table"),
                obj("craft_wood_pickaxe", "Craft a wood pickaxe.", 1, "Craft a Wooden Pickaxe"),
                obj("talk_jerry", "Talk to Jerry.", 1, "Right-click Jerry on your island")
        ), 25, 100.0));

        register(new Quest("first_harvest", "First Harvest", objectives(
                obj("break_crops", "Harvest 10 crops.", 10, "Break mature crops")
        ), 10, 50.0));

        register(new Quest("mining_starter", "Mining Starter", objectives(
                obj("mine_blocks", "Mine 10 stone or ore blocks.", 10, "Break stone/ores")
        ), 10, 50.0));

        register(new Quest("minion_helper", "Minion Helper", objectives(
                obj("collect_from_minion", "Collect 10 items from a minion.", 10, "Collect from a Minion")
        ), 15, 75.0));
    }

    private QuestCatalog() {
    }

    private static Objective obj(String id, String text, int target, String hook) {
        return new Objective(id, text, target, hook);
    }

    private static List<Objective> objectives(Objective... objectives) {
        List<Objective> list = new ArrayList<Objective>();
        Collections.addAll(list, objectives);
        return list;
    }

    private static void register(Quest quest) {
        QUESTS.add(quest);
        BY_ID.put(quest.getId(), quest);
    }

    public static List<Quest> getAll() {
        return Collections.unmodifiableList(QUESTS);
    }

    public static Quest getById(String id) {
        return BY_ID.get(id);
    }
}
