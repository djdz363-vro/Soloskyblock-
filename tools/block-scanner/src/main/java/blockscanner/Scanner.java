package blockscanner;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/** Reads only what the game has already loaded. Sends nothing to the server. */
public final class Scanner {
    private static final long BUDGET_NANOS = 2000000L; // at most 2 ms per tick
    private static final int TILE = 128; // blocks per saved file, each way

    public final List<BlockPos> corners = new ArrayList<BlockPos>();
    public boolean fullHeight;
    public boolean running;
    public ScanData data;
    public String status = "Add four corners, then press Start";

    private World world;
    private Iterator<Long> queue;
    private int wait;
    private final Map<BlockPos, NBTTagCompound> tileEntities = new HashMap<BlockPos, NBTTagCompound>();

    public void start() {
        Minecraft mc = Minecraft.getMinecraft();
        if (data != null) {
            if (world != mc.theWorld) {
                status = "World changed: Save or Clear first";
                return;
            }
            running = true;
            status = "Scanning...";
            return;
        }
        if (corners.size() < 4) {
            status = "Add four corners first";
            return;
        }
        int[][] xz = new int[4][];
        int minY = 255, maxY = 0;
        for (int i = 0; i < 4; i++) {
            BlockPos c = corners.get(i);
            xz[i] = new int[] {c.getX(), c.getZ()};
            minY = Math.min(minY, c.getY());
            maxY = Math.max(maxY, c.getY());
        }
        minY = fullHeight ? 0 : Math.max(0, minY);
        maxY = fullHeight ? 255 : Math.min(255, maxY);
        data = new ScanData(xz, minY, maxY);
        world = mc.theWorld;
        queue = null;
        wait = 0;
        running = true;
        status = "Scanning...";
    }

    public void pause() {
        running = false;
        status = "Paused";
    }

    public void clear() {
        running = false;
        data = null;
        world = null;
        tileEntities.clear();
        status = "Cleared";
    }

    /** Called once per client tick. */
    public void tick() {
        if (!running) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld != world) {
            running = false;
            status = "World changed: scan paused";
            return;
        }
        if (wait > 0) {
            wait--;
            return;
        }
        long start = System.nanoTime();
        if (queue == null || !queue.hasNext()) queue = data.missing().iterator();
        while (queue.hasNext()) {
            if (data.memoryBytes() > Runtime.getRuntime().maxMemory() / 4) {
                running = false;
                status = "Memory limit: Save, then Clear";
                return;
            }
            scanChunk(queue.next());
            if (System.nanoTime() - start > BUDGET_NANOS) return;
        }
        if (data.doneChunks == data.chunks.size()) {
            running = false;
            status = "Complete: nothing missing";
        } else {
            wait = 20;
            status = "Walk toward the red areas";
        }
    }

    private void scanChunk(long key) {
        int chunkX = (int) (key >> 32);
        int chunkZ = (int) key;
        Chunk chunk = world.getChunkFromChunkCoords(chunkX, chunkZ);
        // EmptyChunk is the unloaded placeholder. A loaded all-air Chunk is valid.
        if (chunk instanceof EmptyChunk) return;

        ExtendedBlockStorage[] storage = chunk.getBlockStorageArray();
        int maxY = data.minY + data.height - 1;
        for (int s = data.minY >> 4; s <= maxY >> 4; s++) {
            if (storage[s] == null) continue;
            for (int i = 0; i < 4096; i++) {
                int lx = i & 15, lz = (i >> 4) & 15, ly = i >> 8;
                int y = (s << 4) + ly;
                int x = (chunkX << 4) + lx;
                int z = (chunkZ << 4) + lz;
                if (y < data.minY || y > maxY || !data.inside(x, z)) continue;
                IBlockState state = storage[s].get(lx, ly, lz);
                Block block = state.getBlock();
                int id = Block.getIdFromBlock(block);
                if (id == 0) continue;
                data.set(x, y, z, (id << 4) | block.getMetaFromState(state));
                if (block.hasTileEntity(state)) {
                    BlockPos pos = new BlockPos(x, y, z);
                    TileEntity tile = world.getTileEntity(pos);
                    if (tile != null) {
                        NBTTagCompound tag = new NBTTagCompound();
                        tile.writeToNBT(tag);
                        tileEntities.put(pos, tag);
                    }
                }
            }
        }
        data.markDone(key);
    }

    /**
     * Writes MCEdit .schematic files for WorldEdit. Big areas are cut into tiles.
     * Each tile remembers its offset, so pasting all of them while standing on
     * one spot puts the whole area together. Returns a short description.
     */
    public String save(String name) throws IOException {
        String safe = name.replaceAll("[^A-Za-z0-9_-]", "");
        if (safe.length() == 0) safe = "scan";
        File schematics = new File(Minecraft.getMinecraft().mcDataDir, "schematics");
        File folder = new File(schematics, safe);
        for (int n = 2; folder.exists(); n++) folder = new File(schematics, safe + "_" + n);
        if (!folder.mkdirs()) throw new IOException("Cannot create folder");

        int files = 0;
        for (int oz = 0; oz < data.length; oz += TILE) {
            for (int ox = 0; ox < data.width; ox += TILE) {
                if (writeTile(folder, ox, oz)) files++;
            }
        }
        return files + " file(s) in schematics/" + folder.getName();
    }

    private boolean writeTile(File folder, int ox, int oz) throws IOException {
        int width = Math.min(TILE, data.width - ox);
        int length = Math.min(TILE, data.length - oz);
        int size = width * data.height * length;
        byte[] ids = new byte[size];
        byte[] metas = new byte[size];
        boolean any = false;
        NBTTagList tiles = new NBTTagList();
        for (int y = 0; y < data.height; y++) {
            for (int z = 0; z < length; z++) {
                for (int x = 0; x < width; x++) {
                    int wx = data.minX + ox + x;
                    int wy = data.minY + y;
                    int wz = data.minZ + oz + z;
                    int value = data.get(wx, wy, wz);
                    if (value == 0) continue;
                    any = true;
                    int index = (y * length + z) * width + x;
                    ids[index] = (byte) (value >> 4);
                    metas[index] = (byte) (value & 15);
                    NBTTagCompound saved = tileEntities.get(new BlockPos(wx, wy, wz));
                    if (saved != null) {
                        NBTTagCompound tag = (NBTTagCompound) saved.copy();
                        tag.setInteger("x", x);
                        tag.setInteger("y", y);
                        tag.setInteger("z", z);
                        tiles.appendTag(tag);
                    }
                }
            }
        }
        if (!any) return false;

        NBTTagCompound root = new NBTTagCompound();
        root.setShort("Width", (short) width);
        root.setShort("Height", (short) data.height);
        root.setShort("Length", (short) length);
        root.setString("Materials", "Alpha");
        root.setByteArray("Blocks", ids);
        root.setByteArray("Data", metas);
        root.setTag("Entities", new NBTTagList());
        root.setTag("TileEntities", tiles);
        root.setInteger("WEOriginX", 0);
        root.setInteger("WEOriginY", 0);
        root.setInteger("WEOriginZ", 0);
        root.setInteger("WEOffsetX", ox);
        root.setInteger("WEOffsetY", 0);
        root.setInteger("WEOffsetZ", oz);

        // WorldEdit needs the top tag to be named "Schematic". Minecraft always
        // writes an unnamed top tag, so wrap it and cut the wrapper off.
        NBTTagCompound wrapper = new NBTTagCompound();
        wrapper.setTag("Schematic", root);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        CompressedStreamTools.write(wrapper, new DataOutputStream(bytes));
        byte[] raw = bytes.toByteArray();
        File file = new File(folder, "x" + ox + "_z" + oz + ".schematic");
        OutputStream out = new GZIPOutputStream(new FileOutputStream(file));
        try {
            out.write(raw, 3, raw.length - 4);
        } finally {
            out.close();
        }
        return true;
    }
}