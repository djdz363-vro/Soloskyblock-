package com.soloskyblock;

import com.soloskyblock.progression.CollectionCatalog;
import com.soloskyblock.progression.CollectionCategory;
import com.soloskyblock.progression.CollectionItem;
import com.soloskyblock.progression.CollectionMath;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CollectionMathTest {

    @Test
    public void testTierThresholds() {
        assertEquals(10L, CollectionMath.thresholdForTier(1));
        assertEquals(25L, CollectionMath.thresholdForTier(2));
        assertEquals(50L, CollectionMath.thresholdForTier(3));
        assertEquals(100L, CollectionMath.thresholdForTier(4));
        assertEquals(5000L, CollectionMath.thresholdForTier(9));
        assertEquals(9, CollectionMath.maxTier());
    }

    @Test
    public void testTierForCount() {
        assertEquals(0, CollectionMath.tierForCount(0));
        assertEquals(0, CollectionMath.tierForCount(9));
        assertEquals(1, CollectionMath.tierForCount(10));
        assertEquals(1, CollectionMath.tierForCount(24));
        assertEquals(2, CollectionMath.tierForCount(25));
        assertEquals(3, CollectionMath.tierForCount(50));
        assertEquals(4, CollectionMath.tierForCount(100));
        assertEquals(9, CollectionMath.tierForCount(5000));
        assertEquals(9, CollectionMath.tierForCount(123456));
    }

    @Test
    public void testAmountToNextTier() {
        assertEquals(10L, CollectionMath.amountToNextTier(0));
        assertEquals(15L, CollectionMath.amountToNextTier(10));
        assertEquals(0L, CollectionMath.amountToNextTier(5000));
        assertEquals(4, CollectionMath.tierForCount(CollectionMath.thresholdForTier(4)));
    }

    @Test
    public void testCategoryCountsMatchScan() {
        assertEquals(20, CollectionCatalog.countItemsInCategory(CollectionCategory.FARMING));
        assertEquals(22, CollectionCatalog.countItemsInCategory(CollectionCategory.MINING));
        assertEquals(11, CollectionCatalog.countItemsInCategory(CollectionCategory.COMBAT));
        assertEquals(6, CollectionCatalog.countItemsInCategory(CollectionCategory.FORAGING));
        assertEquals(11, CollectionCatalog.countItemsInCategory(CollectionCategory.FISHING));
        assertEquals(7, CollectionCatalog.countItemsInCategory(CollectionCategory.BOSS));
        assertEquals(77, CollectionCatalog.getTotalItems());
    }

    @Test
    public void testCatalogKeysAndTrackingFlags() {
        Set<String> keys = new HashSet<String>();
        int untracked = 0;
        for (CollectionItem item : CollectionCatalog.getAll()) {
            assertTrue("Duplicate collection key: " + item.getKey(), keys.add(item.getKey()));
            if (!item.isTrackable()) {
                untracked++;
            }
            assertNotNull(item.getMaterial());
        }
        assertEquals(7, untracked);
        assertNotNull(CollectionCatalog.getByKey("wheat"));
        assertEquals("clownfish", CollectionCatalog.getByKey("clownfish").getKey());
        assertEquals("string", CollectionCatalog.getByKey("string").getKey());
        assertEquals("redstone", CollectionCatalog.getByKey("redstone").getKey());
        assertEquals("nether_wart", CollectionCatalog.getByKey("nether_wart").getKey());
        assertEquals("raw_fish", CollectionCatalog.getByKey("raw_fish").getKey());
        assertTrue(CollectionCatalog.getByKey("wheat").isTrackable());
        assertFalse(CollectionCatalog.getByKey("boss_bonzo").isTrackable());
    }
}
