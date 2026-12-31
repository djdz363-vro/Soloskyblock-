package com.soloskyblock;

import com.soloskyblock.progression.SkillMath;
import com.soloskyblock.progression.SkillType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SkillMathTest {

    @Test
    public void testLevelOneThresholdIs50Xp() {
        assertEquals(50L, SkillMath.xpForNextLevel(0));
        assertEquals(200L, SkillMath.xpForNextLevel(1));
        assertEquals(450L, SkillMath.xpForNextLevel(2));
    }

    @Test
    public void testScalableFormulaUsesConfigurableBase() {
        assertEquals(100L, SkillMath.xpForNextLevel(0, 100L));
        assertEquals(400L, SkillMath.xpForNextLevel(1, 100L));
        assertEquals(250L, SkillMath.totalXpForLevel(2, 50L));
        assertEquals(250L, SkillMath.totalXpForLevel(2));
        assertEquals(500L, SkillMath.totalXpForLevel(2, 100L));
    }

    @Test
    public void testLevelFromXp() {
        assertEquals(0, SkillMath.levelFromXp(0));
        assertEquals(0, SkillMath.levelFromXp(49));
        assertEquals(1, SkillMath.levelFromXp(50));
        assertEquals(1, SkillMath.levelFromXp(249));
        assertEquals(2, SkillMath.levelFromXp(250));
        assertEquals(3, SkillMath.levelFromXp(SkillMath.totalXpForLevel(3)));
        assertEquals(3, SkillMath.levelFromXp(999999999L, 50L, 3));
    }

    @Test
    public void testProgressHelpers() {
        assertEquals(0L, SkillMath.xpIntoLevel(0));
        assertEquals(10L, SkillMath.xpIntoLevel(60));
        assertEquals(200L, SkillMath.xpForCurrentLevel(60));
        assertEquals(5, SkillMath.progressPercent(60));
        assertEquals(0, SkillMath.progressPercent(0));
        assertEquals(100, SkillMath.progressPercent(50L, 50L, 1));
    }

    @Test
    public void testTwelveSkillsExist() {
        assertEquals(12, SkillType.values().length);
        assertEquals(SkillType.FARMING, SkillType.fromString("farming"));
        assertEquals(SkillType.TAMING, SkillType.fromString("Taming"));
    }
}
