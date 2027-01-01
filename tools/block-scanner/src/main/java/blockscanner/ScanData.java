package blockscanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A four-corner area, stored sparsely: empty air uses no memory. Pure Java. */
public final class ScanData {
    public final int minX, minY, minZ, width, height, length;
    private final double[][] corners;

    /** Chunks that touch the area, in scan order. Value = already scanned. */
    public final Map<Long, Boolean> chunks = new LinkedHashMap<Long, Boolean>();
    private final Map<Long, char[]> sections = new HashMap<Long, char[]>();
    public final Map<Integer, Long> counts = new HashMap<Integer, Long>();
    public int doneChunks;
    public int version;

    /** cornerXZ: four {x, z} pairs in any order. */
    public ScanData(int[][] cornerXZ, int minY, int maxY) {
        corners = new double[4][];
        double cx = 0, cz = 0;
        int x1 = Integer.MAX_VALUE, z1 = Integer.MAX_VALUE;
        int x2 = Integer.MIN_VALUE, z2 = Integer.MIN_VALUE;
        for (int i = 0; i < 4; i++) {
            int x = cornerXZ[i][0], z = cornerXZ[i][1];
            corners[i] = new double[] {x + 0.5, z + 0.5};
            cx += (x + 0.5) / 4;
            cz += (z + 0.5) / 4;
            x1 = Math.min(x1, x);
            z1 = Math.min(z1, z);
            x2 = Math.max(x2, x);
            z2 = Math.max(z2, z);
        }
        final double mx = cx, mz = cz;
        Arrays.sort(corners, new Comparator<double[]>() {
            @Override
            public int compare(double[] a, double[] b) {
                return Double.compare(Math.atan2(a[1] - mz, a[0] - mx),
                        Math.atan2(b[1] - mz, b[0] - mx));
            }
        });
        minX = x1;
        minZ = z1;
        this.minY = minY;
        width = x2 - x1 + 1;
        length = z2 - z1 + 1;
        height = maxY - minY + 1;
        for (int chunkZ = z1 >> 4; chunkZ <= z2 >> 4; chunkZ++) {
            for (int chunkX = x1 >> 4; chunkX <= x2 >> 4; chunkX++) {
                if (touches(chunkX, chunkZ)) chunks.put(chunkKey(chunkX, chunkZ), false);
            }
        }
    }

    private boolean touches(int chunkX, int chunkZ) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                if (inside((chunkX << 4) + x, (chunkZ << 4) + z)) return true;
            }
        }
        return false;
    }

    /** Is this block column inside the four corners (edges included)? */
    public boolean inside(int x, int z) {
        double px = x + 0.5, pz = z + 0.5;
        boolean in = false;
        for (int i = 0, j = 3; i < 4; j = i++) {
            double ax = corners[i][0], az = corners[i][1];
            double bx = corners[j][0], bz = corners[j][1];
            double dx = bx - ax, dz = bz - az;
            double len = dx * dx + dz * dz;
            double t = len == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * dx + (pz - az) * dz) / len));
            double ex = px - ax - t * dx, ez = pz - az - t * dz;
            if (ex * ex + ez * ez <= 0.25) return true;
            if ((az > pz) != (bz > pz) && px < dx * (pz - az) / dz + ax) in = !in;
        }
        return in;
    }

    public static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL);
    }

    private static long sectionKey(int x, int y, int z) {
        return (((long) (x >> 4) & 0xFFFFFFL) << 32) | (((long) (z >> 4) & 0xFFFFFFL) << 8) | (y >> 4);
    }

    private static int cell(int x, int y, int z) {
        return ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
    }

    /** World coordinates. value = (block id << 4) | data, never 0. */
    public void set(int x, int y, int z, int value) {
        long key = sectionKey(x, y, z);
        char[] section = sections.get(key);
        if (section == null) {
            section = new char[4096];
            sections.put(key, section);
        }
        section[cell(x, y, z)] = (char) value;
        Long old = counts.get(value);
        counts.put(value, old == null ? 1L : old + 1L);
    }

    public int get(int x, int y, int z) {
        char[] section = sections.get(sectionKey(x, y, z));
        return section == null ? 0 : section[cell(x, y, z)];
    }

    public int highest(int x, int z) {
        for (int s = (minY + height - 1) >> 4; s >= minY >> 4; s--) {
            if (!sections.containsKey(sectionKey(x, s << 4, z))) continue;
            for (int y = (s << 4) + 15; y >= s << 4; y--) {
                if (get(x, y, z) != 0) return y;
            }
        }
        return -1;
    }

    public long memoryBytes() {
        return sections.size() * 8300L;
    }

    public boolean isDone(int x, int z) {
        Boolean done = chunks.get(chunkKey(x >> 4, z >> 4));
        return done != null && done;
    }

    public void markDone(long key) {
        Boolean old = chunks.put(key, true);
        if (old == null || !old) doneChunks++;
        version++;
    }

    public List<Long> missing() {
        List<Long> list = new ArrayList<Long>();
        for (Map.Entry<Long, Boolean> e : chunks.entrySet()) {
            if (!e.getValue()) list.add(e.getKey());
        }
        return list;
    }

    /** Centre {x, z} of the closest unscanned chunk, or null. */
    public int[] nearestMissing(int px, int pz) {
        int[] best = null;
        long bestDistance = Long.MAX_VALUE;
        for (long key : missing()) {
            int x = ((int) (key >> 32) << 4) + 8;
            int z = ((int) key << 4) + 8;
            long d = (long) (x - px) * (x - px) + (long) (z - pz) * (z - pz);
            if (d < bestDistance) {
                bestDistance = d;
                best = new int[] {x, z};
            }
        }
        return best;
    }
}