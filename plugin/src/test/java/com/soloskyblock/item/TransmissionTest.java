package com.soloskyblock.item;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class TransmissionTest {
    private static final class TestGrid implements Transmission.Grid {
        private final Set<String> blocked = new HashSet<String>();
        private boolean blockColumnFour;

        @Override
        public boolean passable(int x, int y, int z) {
            return !blocked.contains(key(x, y, z))
                    && !(blockColumnFour && x == 4);
        }

        void block(int x, int y, int z) {
            blocked.add(key(x, y, z));
        }

        private static String key(int x, int y, int z) {
            return x + ":" + y + ":" + z;
        }
    }

    @Test
    public void instantTransmissionWorksInAirWithoutFloorSupport() {
        Transmission.Spot spot = Transmission.instant(new TestGrid(),
                0.5, 64.0, 0.5, 1.62, 1.0, 0.0, 0.0, 8.0);

        assertNotNull(spot);
        assertEquals(8.5, spot.x, 1.0E-6);
        assertEquals(64.0, spot.y, 1.0E-6);
        assertEquals(0.5, spot.z, 1.0E-6);
        assertFalse(spot.blocked);
    }

    @Test
    public void instantTransmissionStopsAtLastClearColumnBeforeWall() {
        TestGrid grid = new TestGrid();
        grid.blockColumnFour = true;

        Transmission.Spot spot = Transmission.instant(grid,
                0.5, 64.0, 0.5, 1.62, 1.0, 0.0, 0.0, 8.0);

        assertNotNull(spot);
        assertEquals(3.5, spot.x, 1.0E-6);
        assertTrue(spot.blocked);
    }

    @Test
    public void instantTransmissionRejectsNoOpDestination() {
        Transmission.Spot spot = Transmission.instant(new TestGrid(),
                0.5, 64.0, 0.5, 1.62, 1.0, 0.0, 0.0, 0.2);

        assertNull(spot);
    }

    @Test
    public void instantTransmissionRejectsBodyCollision() {
        TestGrid grid = new TestGrid();
        // A solid block intersects the player's body in the ray's current column.
        grid.block(1, 65, 0);

        Transmission.Spot spot = Transmission.instant(grid,
                0.5, 64.0, 0.5, 1.62, 1.0, 0.0, 0.0, 4.0);

        assertNull(spot);
    }

    @Test
    public void etherwarpTargetsFirstBlockWithTwoClearBodyBlocks() {
        TestGrid grid = new TestGrid();
        grid.block(5, 65, 0);

        Transmission.Spot spot = Transmission.etherwarp(grid,
                0.5, 65.62, 0.5, 1.0, 0.0, 0.0, 57.0);

        assertNotNull(spot);
        assertEquals(5.5, spot.x, 1.0E-6);
        assertEquals(66.05, spot.y, 1.0E-6);
    }

    @Test
    public void etherwarpRejectsBlockedHeadroom() {
        TestGrid grid = new TestGrid();
        grid.block(5, 65, 0);
        grid.block(5, 66, 0);

        assertNull(Transmission.etherwarp(grid,
                0.5, 65.62, 0.5, 1.0, 0.0, 0.0, 57.0));
    }

    @Test
    public void etherwarpRejectsTargetBeyondRange() {
        TestGrid grid = new TestGrid();
        grid.block(10, 65, 0);

        assertNull(Transmission.etherwarp(grid,
                0.5, 65.62, 0.5, 1.0, 0.0, 0.0, 5.0));
    }
}
