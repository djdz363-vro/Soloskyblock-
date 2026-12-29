package com.soloskyblock.island;

/**
 * Deterministic spiral grid coordinate allocator for player Private Islands.
 * Pure Java so it can be thoroughly unit tested without a running server.
 */
public final class IslandGrid {

    private IslandGrid() {
    }

    /**
     * Maps a non-negative island index (0, 1, 2, ...) to grid coordinates (gx, gz)
     * expanding outward in a square spiral so islands never overlap.
     */
    public static int[] indexToGrid(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Island index must be non-negative: " + index);
        }
        if (index == 0) {
            return new int[]{0, 0};
        }
        int k = (int) Math.ceil((Math.sqrt(index + 1.0) - 1.0) / 2.0);
        int t = 2 * k + 1;
        int m = t * t;
        int step = t - 1;

        if (index >= m - step) {
            return new int[]{k - (m - index), -k};
        }
        m -= step;
        if (index >= m - step) {
            return new int[]{-k, -k + (m - index)};
        }
        m -= step;
        if (index >= m - step) {
            return new int[]{-k + (m - index), k};
        }
        return new int[]{k, k - (m - index - step)};
    }

    public static int gridToWorldCoord(int gridCoord, int spacing) {
        return gridCoord * spacing;
    }

    public static int[] indexToCenter(int index, int spacing) {
        int[] grid = indexToGrid(index);
        return new int[]{gridToWorldCoord(grid[0], spacing), gridToWorldCoord(grid[1], spacing)};
    }

    public static boolean isWithinBounds(int blockX, int blockZ, int centerX, int centerZ, int radius) {
        return Math.abs(blockX - centerX) <= radius && Math.abs(blockZ - centerZ) <= radius;
    }
}
