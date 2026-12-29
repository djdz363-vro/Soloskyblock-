package com.soloskyblock;

import com.soloskyblock.island.IslandGrid;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class IslandGridTest {

    @Test
    public void testUniqueSpiralCoords() {
        Set<String> seen = new HashSet<String>();
        for (int i = 0; i < 100; i++) {
            int[] g = IslandGrid.indexToGrid(i);
            String key = g[0] + "," + g[1];
            assertTrue("Duplicate grid coordinate at index " + i + ": " + key, seen.add(key));
        }
        int[] origin = IslandGrid.indexToCenter(0, 1024);
        assertEquals(0, origin[0]);
        assertEquals(0, origin[1]);
    }

    @Test
    public void testBoundsCheck() {
        assertTrue(IslandGrid.isWithinBounds(0, 0, 0, 0, 80));
        assertTrue(IslandGrid.isWithinBounds(80, -80, 0, 0, 80));
        assertFalse(IslandGrid.isWithinBounds(81, 0, 0, 0, 80));
        assertFalse(IslandGrid.isWithinBounds(0, -81, 0, 0, 80));
    }
}
