package blockscanner;

/** The scanned area. Pure Java, so it costs little and can be tested alone. */
public final class ScanData {
    public final int minX, minY, minZ, width, height, length;
    private final char[] blocks;   // (block id << 4) | data
    private final boolean[] done;  // one flag per vertical column
    public int doneColumns;
    public int version;            // changes whenever something was scanned

    public ScanData(int minX, int minY, int minZ, int width, int height, int length) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.width = width;
        this.height = height;
        this.length = length;
        blocks = new char[width * height * length];
        done = new boolean[width * length];
    }

    public int columns() {
        return width * length;
    }

    public int index(int x, int y, int z) {
        return (y * length + z) * width + x;
    }

    public int get(int x, int y, int z) {
        return blocks[index(x, y, z)];
    }

    public void set(int x, int y, int z, int value) {
        blocks[index(x, y, z)] = (char) value;
    }

    public boolean isDone(int x, int z) {
        return done[z * width + x];
    }

    public void markDone(int x, int z) {
        if (!done[z * width + x]) {
            done[z * width + x] = true;
            doneColumns++;
        }
        version++;
    }

    /** Closest unscanned column to (px, pz) in world coordinates, or null. */
    public int[] nearestMissing(int px, int pz) {
        int[] best = null;
        long bestDistance = Long.MAX_VALUE;
        for (int z = 0; z < length; z++) {
            for (int x = 0; x < width; x++) {
                if (done[z * width + x]) continue;
                long dx = minX + x - px;
                long dz = minZ + z - pz;
                long d = dx * dx + dz * dz;
                if (d < bestDistance) {
                    bestDistance = d;
                    best = new int[] {minX + x, minZ + z};
                }
            }
        }
        return best;
    }
}
