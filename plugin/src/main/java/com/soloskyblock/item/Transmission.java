package com.soloskyblock.item;

/** Pure teleport geometry shared by AOTE, AOTV and Hyperion. */
public final class Transmission {
    public interface Grid {
        boolean passable(int x, int y, int z);
    }

    public static final class Spot {
        public final double x;
        public final double y;
        public final double z;
        /** True when a collision stopped the ray before the requested range. */
        public final boolean blocked;

        Spot(double x, double y, double z, boolean blocked) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.blocked = blocked;
        }
    }

    private static final double PLAYER_HEIGHT = 1.8;
    private static final double EPSILON = 1.0E-6;
    private static final double MIN_DIRECTION_LENGTH_SQUARED = 1.0E-12;

    private Transmission() {
    }

    private static final class Ray {
        final double originX;
        final double originY;
        final double originZ;
        final double directionX;
        final double directionY;
        final double directionZ;
        int x;
        int y;
        int z;
        private double nextX;
        private double nextY;
        private double nextZ;

        Ray(double ox, double oy, double oz, double dx, double dy, double dz) {
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            originX = ox;
            originY = oy;
            originZ = oz;
            directionX = dx / length;
            directionY = dy / length;
            directionZ = dz / length;
            x = floor(ox);
            y = floor(oy);
            z = floor(oz);
            nextX = firstBoundary(ox, directionX, x);
            nextY = firstBoundary(oy, directionY, y);
            nextZ = firstBoundary(oz, directionZ, z);
        }

        private static double firstBoundary(double origin, double direction, int cell) {
            if (Math.abs(direction) < 1.0E-12) {
                return Double.POSITIVE_INFINITY;
            }
            return direction > 0.0
                    ? (cell + 1.0 - origin) / direction
                    : (origin - cell) / -direction;
        }

        double exitDistance() {
            return Math.min(nextX, Math.min(nextY, nextZ));
        }

        void advance() {
            // At exact edges/corners, check each adjacent voxel touched by the ray.
            if (nextX <= nextY && nextX <= nextZ) {
                x += directionX > 0.0 ? 1 : -1;
                nextX += 1.0 / Math.abs(directionX);
            } else if (nextY <= nextZ) {
                y += directionY > 0.0 ? 1 : -1;
                nextY += 1.0 / Math.abs(directionY);
            } else {
                z += directionZ > 0.0 ? 1 : -1;
                nextZ += 1.0 / Math.abs(directionZ);
            }
        }
    }

    /**
     * Follow the crosshair and select the furthest player-sized clear position.
     * A supporting floor is not required, so this works while airborne.
     */
    public static Spot instant(Grid grid, double feetX, double feetY, double feetZ,
                               double eyeHeight, double directionX, double directionY,
                               double directionZ, double range) {
        if (!valid(grid, feetX, feetY, feetZ, eyeHeight,
                directionX, directionY, directionZ, range) || eyeHeight <= 0.0) {
            return null;
        }

        Ray ray = new Ray(feetX, feetY + eyeHeight,
                feetZ, directionX, directionY, directionZ);
        double bestY = 0.0;
        double bestDistance = 0.0;
        int bestX = 0;
        int bestZ = 0;
        boolean found = false;

        while (grid.passable(ray.x, ray.y, ray.z)) {
            double exit = ray.exitDistance();
            double distance = Math.min(exit, range);
            double eyeY = ray.originY + ray.directionY * Math.max(0.0, distance - EPSILON);
            Double feetLevel = standingY(grid, ray.x, ray.z, eyeY, eyeHeight);
            if (feetLevel != null) {
                found = true;
                bestX = ray.x;
                bestY = feetLevel.doubleValue();
                bestZ = ray.z;
                bestDistance = distance;
            }
            if (exit >= range) {
                break;
            }
            ray.advance();
        }

        if (!found) {
            return null;
        }
        double targetX = bestX + 0.5;
        double targetZ = bestZ + 0.5;
        double dx = targetX - feetX;
        double dy = bestY - feetY;
        double dz = targetZ - feetZ;
        if (dx * dx + dy * dy + dz * dz < 0.09) {
            return null;
        }
        return new Spot(targetX, bestY, targetZ, bestDistance < range - 1.0);
    }

    /** Target the first solid block hit by the crosshair, if it is in range. */
    public static Spot etherwarp(Grid grid, double eyeX, double eyeY, double eyeZ,
                                 double directionX, double directionY, double directionZ,
                                 double range) {
        if (grid == null || !finite(eyeX) || !finite(eyeY) || !finite(eyeZ)
                || !finite(directionX) || !finite(directionY) || !finite(directionZ)
                || !finite(range) || range <= 0.0
                || directionX * directionX + directionY * directionY
                + directionZ * directionZ < MIN_DIRECTION_LENGTH_SQUARED) {
            return null;
        }

        Ray ray = new Ray(eyeX, eyeY, eyeZ, directionX, directionY, directionZ);
        while (grid.passable(ray.x, ray.y, ray.z)) {
            if (ray.exitDistance() > range) {
                return null;
            }
            ray.advance();
        }
        if (!grid.passable(ray.x, ray.y + 1, ray.z)
                || !grid.passable(ray.x, ray.y + 2, ray.z)) {
            return null;
        }
        return new Spot(ray.x + 0.5, ray.y + 1.05, ray.z + 0.5, false);
    }

    private static Double standingY(Grid grid, int x, int z, double eyeY, double eyeHeight) {
        double feetY = eyeY - eyeHeight;
        if (fits(grid, x, feetY, z)) {
            return Double.valueOf(feetY);
        }
        for (int y = floor(feetY) + 1; y <= floor(eyeY); y++) {
            if (fits(grid, x, y, z)) {
                return Double.valueOf(y);
            }
        }
        double underCeiling = floor(feetY + PLAYER_HEIGHT) - PLAYER_HEIGHT;
        if (underCeiling < feetY && fits(grid, x, underCeiling, z)) {
            return Double.valueOf(underCeiling);
        }
        return null;
    }

    private static boolean fits(Grid grid, int x, double feetY, int z) {
        int firstY = floor(feetY + EPSILON);
        int lastY = floor(feetY + PLAYER_HEIGHT - EPSILON);
        for (int y = firstY; y <= lastY; y++) {
            if (!grid.passable(x, y, z)) {
                return false;
            }
        }
        return true;
    }

    private static boolean valid(Grid grid, double feetX, double feetY, double feetZ,
                                 double eyeHeight, double directionX, double directionY,
                                 double directionZ, double range) {
        return grid != null && finite(feetX) && finite(feetY) && finite(feetZ)
                && finite(eyeHeight) && finite(directionX) && finite(directionY)
                && finite(directionZ) && finite(range) && range > 0.0
                && directionX * directionX + directionY * directionY
                + directionZ * directionZ >= MIN_DIRECTION_LENGTH_SQUARED;
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }
}
