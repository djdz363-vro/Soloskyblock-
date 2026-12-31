package com.soloskyblock;

import com.soloskyblock.progression.QuestCatalog;
import com.soloskyblock.progression.SkyblockPlayerData;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class QuestProgressTest {

    @Test
    public void testSkyblockBasicsQuestMatchesScan() {
        QuestCatalog.Quest quest = QuestCatalog.getById("skyblock_basics");
        assertNotNull(quest);
        assertEquals("Skyblock Basics", quest.getTitle());
        assertEquals(4, quest.getObjectives().size());
        assertNotNull(quest.getObjective("break_log"));
        assertNotNull(quest.getObjective("craft_workbench"));
        assertNotNull(quest.getObjective("craft_wood_pickaxe"));
        assertNotNull(quest.getObjective("talk_jerry"));
        assertEquals(25, quest.getRewardSkyblockXp());
        assertEquals(100.0, quest.getRewardCoins(), 0.0001);
        assertEquals(4, QuestCatalog.getAll().size());
    }

    @Test
    public void testQuestProgressionAndCompletion() {
        SkyblockPlayerData data = new SkyblockPlayerData(1L);
        String questId = "skyblock_basics";
        assertFalse(data.isQuestComplete(questId));
        data.setQuestProgress(questId, "break_log", 1);
        data.setQuestProgress(questId, "craft_workbench", 1);
        data.setQuestProgress(questId, "craft_wood_pickaxe", 1);
        assertFalse(data.isQuestComplete(questId));
        data.setQuestProgress(questId, "talk_jerry", 1);
        assertTrue(data.isQuestComplete(questId));
        assertFalse(data.hasQuestRewardClaimed(questId));
        data.markQuestRewardClaimed(questId);
        assertTrue(data.hasQuestRewardClaimed(questId));
    }

    @Test
    public void testMultiTargetQuestObjective() {
        SkyblockPlayerData data = new SkyblockPlayerData(1L);
        QuestCatalog.Quest harvest = QuestCatalog.getById("first_harvest");
        assertEquals(10, harvest.getObjective("break_crops").getTarget());
        data.setQuestProgress("first_harvest", "break_crops", 9);
        assertFalse(data.isQuestComplete("first_harvest"));
        data.setQuestProgress("first_harvest", "break_crops", 10);
        assertTrue(data.isQuestComplete("first_harvest"));
        assertEquals(0, data.getQuestProgress("unknown_quest", "unknown_objective"));
    }
}
