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
import net.minecraft.world.chunk.EmptyChunk;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

/** Reads only what the game has already loaded. Sends nothing to the server. */
public final class Scanner {
    private static final long BUDGET_NANOS = 2000000L; // at most 2 ms per tick
    private static final int MAX_BLOCKS = 4000000;

    public BlockPos pos1, pos2;
    public boolean fullHeight;
    public boolean running;
    public ScanData data;
    public String status = "Set two corners, then press Start";

    private World world;
    private int cursor;
    private int wait;
    private final Map<Integer, NBTTagCompound> tileEntities = new HashMap<Integer, NBTTagCompound>();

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
        if (pos1 == null || pos2 == null) {
            status = "Set both corners first";
            return;
        }
        int minX = Math.min(pos1.getX(), pos2.getX());
        int minZ = Math.min(pos1.getZ(), pos2.getZ());
        int minY = fullHeight ? 0 : Math.max(0, Math.min(pos1.getY(), pos2.getY()));
        int maxY = fullHeight ? 255 : Math.min(255, Math.max(pos1.getY(), pos2.getY()));
        int width = Math.abs(pos1.getX() - pos2.getX()) + 1;
        int length = Math.abs(pos1.getZ() - pos2.getZ()) + 1;
        int height = maxY - minY + 1;
        if (width > 1024 || length > 1024 || height < 1
                || (long) width * height * length > MAX_BLOCKS) {
            status = "Area too big: scan it in parts";
            return;
        }
        data = new ScanData(minX, minY, minZ, width, height, length);
        world = mc.theWorld;
        cursor = 0;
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
        while (cursor < data.columns()) {
            int x = cursor % data.width;
            int z = cursor / data.width;
            cursor++;
            if (!data.isDone(x, z)) scanColumn(x, z);
            if (System.nanoTime() - start > BUDGET_NANOS) return;
        }
        cursor = 0;
        if (data.doneColumns == data.columns()) {
            running = false;
            status = "Complete: nothing missing";
        } else {
            wait = 20; // look again in a second, as more chunks load
            status = "Walk toward the red areas";
        }
    }

    private void scanColumn(int x, int z) {
        int worldX = data.minX + x;
        int worldZ = data.minZ + z;
        // Only EmptyChunk is the unloaded placeholder; a loaded all-air chunk is valid.
        if (world.getChunkFromChunkCoords(worldX >> 4, worldZ >> 4) instanceof EmptyChunk) return;
        for (int y = 0; y < data.height; y++) {
            BlockPos pos = new BlockPos(worldX, data.minY + y, worldZ);
            IBlockState state = world.getBlockState(pos);
            Block block = state.getBlock();
            int id = Block.getIdFromBlock(block);
            if (id == 0) continue;
            data.set(x, y, z, (id << 4) | block.getMetaFromState(state));
            if (block.hasTileEntity(state)) {
                TileEntity tile = world.getTileEntity(pos);
                if (tile != null) {
                    NBTTagCompound tag = new NBTTagCompound();
                    tile.writeToNBT(tag);
                    tag.setInteger("x", x);
                    tag.setInteger("y", y);
                    tag.setInteger("z", z);
                    tileEntities.put(data.index(x, y, z), tag);
                }
            }
        }
        data.markDone(x, z);
    }

    /** Writes an MCEdit .schematic, which WorldEdit can paste. */
    public File save(String name) throws IOException {
        String safe = name.replaceAll("[^A-Za-z0-9_-]", "");
        if (safe.length() == 0) safe = "scan";
        File folder = new File(Minecraft.getMinecraft().mcDataDir, "schematics");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Cannot create folder");
        File file = new File(folder, safe + ".schematic");
        for (int n = 2; file.exists(); n++) file = new File(folder, safe + "_" + n + ".schematic");

        int size = data.width * data.height * data.length;
        byte[] ids = new byte[size];
        byte[] metas = new byte[size];
        for (int y = 0; y < data.height; y++) {
            for (int z = 0; z < data.length; z++) {
                for (int x = 0; x < data.width; x++) {
                    int value = data.get(x, y, z);
                    ids[data.index(x, y, z)] = (byte) (value >> 4);
                    metas[data.index(x, y, z)] = (byte) (value & 15);
                }
            }
        }
        NBTTagCompound root = new NBTTagCompound();
        root.setShort("Width", (short) data.width);
        root.setShort("Height", (short) data.height);
        root.setShort("Length", (short) data.length);
        root.setString("Materials", "Alpha");
        root.setByteArray("Blocks", ids);
        root.setByteArray("Data", metas);
        root.setTag("Entities", new NBTTagList());
        NBTTagList tiles = new NBTTagList();
        for (NBTTagCompound tag : tileEntities.values()) tiles.appendTag(tag);
        root.setTag("TileEntities", tiles);

        // CompressedStreamTools is the public 1.8.9 NBT serialization API.
        // It writes an empty root name; MCEdit's legacy schematic format requires
        // the same compound payload under the named root "Schematic".
        ByteArrayOutputStream serialized = new ByteArrayOutputStream();
        DataOutputStream nbtOut = new DataOutputStream(serialized);
        try {
            CompressedStreamTools.write(root, nbtOut);
        } finally {
            nbtOut.close();
        }

        byte[] unnamedRoot = serialized.toByteArray();
        if (unnamedRoot.length < 4 || unnamedRoot[0] != 10
                || unnamedRoot[1] != 0 || unnamedRoot[2] != 0) {
            throw new IOException("Unexpected NBT root encoding from Minecraft");
        }

        DataOutputStream out = new DataOutputStream(
                new GZIPOutputStream(new FileOutputStream(file)));
        try {
            out.writeByte(10); // TAG_Compound
            out.writeUTF("Schematic");
            // Keep the serialized compound payload and its TAG_End terminator.
            out.write(unnamedRoot, 3, unnamedRoot.length - 3);
        } finally {
            out.close();
        }
        return file;
    }
}
