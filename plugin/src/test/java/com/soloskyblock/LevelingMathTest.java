package com.soloskyblock;

import com.soloskyblock.progression.LevelingMath;
import com.soloskyblock.progression.PetsMath;
import com.soloskyblock.progression.SkyblockPlayerData;
import com.soloskyblock.player.PlayerStats;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class LevelingMathTest {

    @Test
    public void testLevelThresholds() {
        assertEquals(0L, LevelingMath.totalXpForLevel(0));
        assertEquals(100L, LevelingMath.totalXpForLevel(1));
        assertEquals(400L, LevelingMath.totalXpForLevel(2));
        assertEquals(900L, LevelingMath.totalXpForLevel(3));
    }

    @Test
    public void testLevelForXp() {
        assertEquals(0, LevelingMath.levelForXp(0));
        assertEquals(0, LevelingMath.levelForXp(99));
        assertEquals(1, LevelingMath.levelForXp(100));
        assertEquals(1, LevelingMath.levelForXp(399));
        assertEquals(2, LevelingMath.levelForXp(400));
        assertEquals(3, LevelingMath.levelForXp(900));
    }

    @Test
    public void testProgressHelpers() {
        assertEquals(50L, LevelingMath.xpIntoLevel(450));
        assertEquals(500L, LevelingMath.xpForCurrentLevel(450));
        assertEquals(10, LevelingMath.progressPercent(450));
    }

    @Test
    public void testPlayerDataSkyblockLevel() {
        SkyblockPlayerData data = new SkyblockPlayerData(1L);
        assertEquals(0, data.getSkyblockLevel());
        data.setSkyblockXp(400);
        assertEquals(2, data.getSkyblockLevel());
    }

    @Test
    public void testPetScoreMagicFind() {
        assertEquals(0, PetsMath.magicFindForScore(0));
        assertEquals(0, PetsMath.magicFindForScore(9));
        assertEquals(1, PetsMath.magicFindForScore(10));
        assertEquals(1, PetsMath.magicFindForScore(24));
        assertEquals(2, PetsMath.magicFindForScore(25));
        assertEquals(13, PetsMath.magicFindForScore(500));
        assertEquals(13, PetsMath.magicFindForScore(9999));
        assertEquals(10, PetsMath.getThresholdForMagicFind(1));
        assertEquals(500, PetsMath.getThresholdForMagicFind(13));
    }

    @Test
    public void testDefaultProfileStatsMatchScan() {
        PlayerStats stats = new PlayerStats();
        assertEquals(100, stats.health);
        assertEquals(0, stats.defense);
        assertEquals(0, stats.strength);
        assertEquals(100, stats.speed);
        assertEquals(40, stats.critChance);
        assertEquals(0, stats.critDamage);
        assertEquals(0, stats.intelligence);
        assertEquals(0, stats.bonusAttackSpeed);
        assertEquals(0, stats.miningSpeed);
        assertEquals(20, stats.seaCreatureChance);
        assertEquals(8, stats.magicFind);
        assertEquals(0, stats.petLuck);
        assertEquals(0, stats.trueDefense);
        assertEquals(0, stats.ferocity);
        assertEquals(100, stats.vitality);
        assertEquals(100, stats.mending);
        assertEquals(0, stats.abilityDamage);
        assertEquals(0, stats.miningFortune);
        assertEquals(0, stats.oreFortune);
        assertEquals(0, stats.farmingFortune);
        assertEquals(0, stats.foragingFortune);
        assertEquals(0, stats.fishingSpeed);
        assertEquals(100, stats.getMaxMana());
    }
}
