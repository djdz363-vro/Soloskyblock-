package com.soloskyblock.island;

import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.zip.GZIPInputStream;

/**
 * Imports the legacy Alpha NBT schematic exported by the Block Scanner mod.
 *
 * The captured island is anchored on the main spawn island's bedrock block at
 * source (14, 98, 14), with its grass surface at source Y=100. The source
 * coordinate (14, 100, 14) is mapped to (centerX, surfaceY, centerZ).
 */
public final class IslandSchematicLoader {

    private static final int SOURCE_ANCHOR_X = 14;
    private static final int SOURCE_ANCHOR_Z = 14;
    private static final int SOURCE_SURFACE_Y = 100;
    private static final int MAX_NBT_ARRAY_LENGTH = 50_000_000;

    private IslandSchematicLoader() {
    }

    /**
     * Pastes the bundled island schematic at the supplied surface anchor.
     *
     * @return number of non-air blocks placed
     */
    public static int paste(InputStream schematicInput, World world,
                            int centerX, int surfaceY, int centerZ,
                            Logger logger) throws IOException {
        if (schematicInput == null) {
            throw new IOException("starter-island.schematic resource is missing");
        }
        if (world == null) {
            throw new IOException("Cannot paste island schematic into a null world");
        }

        Schematic schematic = read(schematicInput);
        int placed = 0;

        for (int y = 0; y < schematic.height; y++) {
            int worldY = surfaceY + y - SOURCE_SURFACE_Y;
            for (int z = 0; z < schematic.length; z++) {
                int worldZ = centerZ + z - SOURCE_ANCHOR_Z;
                int rowOffset = (y * schematic.length + z) * schematic.width;
                for (int x = 0; x < schematic.width; x++) {
                    int index = rowOffset + x;
                    int blockId = schematic.blocks[index] & 0xFF;
                    if (blockId == 0) {
                        continue;
                    }
                    // The scanned source contains one torch on the grassy spawn island
                    // at (15, 101, 17). The intended layout keeps this island torch-free;
                    // retain the three torches that belong to the portal island.
                    if (blockId == 50 && x == 15 && y == 101 && z == 17) {
                        continue;
                    }
                    if (Material.getMaterial(blockId) == null) {
                        throw new IOException("Unknown 1.8.x block ID " + blockId
                                + " at schematic (" + x + "," + y + "," + z + ")");
                    }

                    int worldX = centerX + x - SOURCE_ANCHOR_X;
                    Block block = world.getBlockAt(worldX, worldY, worldZ);
                    block.setTypeIdAndData(blockId, schematic.data[index], false);
                    placed++;
                }
            }
        }

        restoreTileEntities(schematic.tileEntities, world, centerX, surfaceY, centerZ, logger);
        return placed;
    }

    private static Schematic read(InputStream input) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new GZIPInputStream(input)))) {
            int rootType = in.readUnsignedByte();
            if (rootType != 10) {
                throw new IOException("Schematic root is not an NBT compound");
            }
            String rootName = readString(in);
            if (!"Schematic".equals(rootName)) {
                throw new IOException("Unexpected schematic root name: " + rootName);
            }

            Object value = readPayload(in, rootType);
            if (!(value instanceof Map)) {
                throw new IOException("Schematic root compound is invalid");
            }

            Map<?, ?> root = (Map<?, ?>) value;
            int width = getNumber(root, "Width");
            int height = getNumber(root, "Height");
            int length = getNumber(root, "Length");
            long volume = (long) width * height * length;

            if (width <= 0 || height <= 0 || length <= 0
                    || volume <= 0 || volume > MAX_NBT_ARRAY_LENGTH) {
                throw new IOException("Invalid schematic dimensions: "
                        + width + "x" + height + "x" + length);
            }

            Object blocksValue = root.get("Blocks");
            Object dataValue = root.get("Data");
            if (!(blocksValue instanceof byte[]) || !(dataValue instanceof byte[])) {
                throw new IOException("Schematic is missing Blocks or Data byte arrays");
            }

            byte[] blocks = (byte[]) blocksValue;
            byte[] data = (byte[]) dataValue;
            if (blocks.length != (int) volume || data.length != (int) volume) {
                throw new IOException("Schematic block arrays do not match dimensions");
            }

            List<?> tileEntities = root.get("TileEntities") instanceof List
                    ? (List<?>) root.get("TileEntities") : new ArrayList<Object>();
            validateTileEntities(tileEntities, width, height, length);

            return new Schematic(width, height, length, blocks, data, tileEntities);
        }
    }

    private static void validateTileEntities(List<?> tileEntities,
                                             int width, int height, int length) throws IOException {
        for (int i = 0; i < tileEntities.size(); i++) {
            Object value = tileEntities.get(i);
            if (!(value instanceof Map)) {
                throw new IOException("Tile entity " + i + " is not an NBT compound");
            }
            Map<?, ?> tag = (Map<?, ?>) value;
            int x = getNumber(tag, "x");
            int y = getNumber(tag, "y");
            int z = getNumber(tag, "z");
            if (x < 0 || x >= width || y < 0 || y >= height || z < 0 || z >= length) {
                throw new IOException("Tile entity " + i + " is outside schematic bounds");
            }
        }
    }

    private static void restoreTileEntities(List<?> tileEntities, World world,
                                             int centerX, int surfaceY, int centerZ,
                                             Logger logger) throws IOException {
        for (Object value : tileEntities) {
            Map<?, ?> tag = (Map<?, ?>) value;
            Object idValue = tag.get("id");
            String id = idValue == null ? "" : String.valueOf(idValue);
            int x = getNumber(tag, "x");
            int y = getNumber(tag, "y");
            int z = getNumber(tag, "z");
            int worldX = centerX + x - SOURCE_ANCHOR_X;
            int worldY = surfaceY + y - SOURCE_SURFACE_Y;
            int worldZ = centerZ + z - SOURCE_ANCHOR_Z;
            Block block = world.getBlockAt(worldX, worldY, worldZ);
            BlockState state = block.getState();

            if ("Chest".equals(id) && state instanceof Chest) {
                Chest chest = (Chest) state;
                restoreChestItems(tag, chest.getBlockInventory(), logger);
                chest.update(true, false);
            } else if (logger != null) {
                logger.warning("Island schematic tile entity '" + id
                        + "' was not specially restored at "
                        + worldX + "," + worldY + "," + worldZ);
            }
        }
    }

    private static void restoreChestItems(Map<?, ?> chestTag, Inventory inventory,
                                          Logger logger) {
        Object value = chestTag.get("Items");
        if (!(value instanceof List)) {
            return;
        }

        inventory.clear();
        for (Object itemValue : (List<?>) value) {
            if (!(itemValue instanceof Map)) {
                continue;
            }
            Map<?, ?> item = (Map<?, ?>) itemValue;
            int slot = getOptionalNumber(item, "Slot", -1);
            int itemId = getOptionalNumber(item, "id", -1);
            int amount = getOptionalNumber(item, "Count", 0);
            int damage = getOptionalNumber(item, "Damage", 0);
            Material material = Material.getMaterial(itemId);

            if (slot < 0 || slot >= inventory.getSize() || amount <= 0 || material == null) {
                if (logger != null) {
                    logger.warning("Skipped an unsupported item in the scanned island chest");
                }
                continue;
            }
            inventory.setItem(slot, new ItemStack(material, amount, (short) damage));
        }
    }

    private static int getNumber(Map<?, ?> tag, String key) throws IOException {
        Object value = tag.get(key);
        if (!(value instanceof Number)) {
            throw new IOException("Missing or invalid numeric NBT tag: " + key);
        }
        return ((Number) value).intValue();
    }

    private static int getOptionalNumber(Map<?, ?> tag, String key, int defaultValue) {
        Object value = tag.get(key);
        return value instanceof Number ? ((Number) value).intValue() : defaultValue;
    }

    private static String readString(DataInputStream in) throws IOException {
        int length = in.readUnsignedShort();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static Object readPayload(DataInputStream in, int type) throws IOException {
        switch (type) {
            case 1:
                return Byte.valueOf(in.readByte());
            case 2:
                return Short.valueOf(in.readShort());
            case 3:
                return Integer.valueOf(in.readInt());
            case 4:
                return Long.valueOf(in.readLong());
            case 5:
                return Float.valueOf(in.readFloat());
            case 6:
                return Double.valueOf(in.readDouble());
            case 7: {
                int length = checkedLength(in.readInt());
                byte[] bytes = new byte[length];
                in.readFully(bytes);
                return bytes;
            }
            case 8:
                return readString(in);
            case 9: {
                int elementType = in.readUnsignedByte();
                int length = checkedLength(in.readInt());
                List<Object> list = new ArrayList<Object>(length);
                for (int i = 0; i < length; i++) {
                    list.add(readPayload(in, elementType));
                }
                return list;
            }
            case 10: {
                Map<String, Object> compound = new LinkedHashMap<String, Object>();
                while (true) {
                    int childType = in.readUnsignedByte();
                    if (childType == 0) {
                        break;
                    }
                    String name = readString(in);
                    compound.put(name, readPayload(in, childType));
                }
                return compound;
            }
            case 11: {
                int length = checkedLength(in.readInt());
                int[] values = new int[length];
                for (int i = 0; i < length; i++) {
                    values[i] = in.readInt();
                }
                return values;
            }
            case 12: {
                int length = checkedLength(in.readInt());
                long[] values = new long[length];
                for (int i = 0; i < length; i++) {
                    values[i] = in.readLong();
                }
                return values;
            }
            default:
                throw new IOException("Unsupported NBT tag type: " + type);
        }
    }

    private static int checkedLength(int length) throws IOException {
        if (length < 0 || length > MAX_NBT_ARRAY_LENGTH) {
            throw new IOException("Invalid NBT collection length: " + length);
        }
        return length;
    }

    private static final class Schematic {
        private final int width;
        private final int height;
        private final int length;
        private final byte[] blocks;
        private final byte[] data;
        private final List<?> tileEntities;

        private Schematic(int width, int height, int length,
                          byte[] blocks, byte[] data, List<?> tileEntities) {
            this.width = width;
            this.height = height;
            this.length = length;
            this.blocks = blocks;
            this.data = data;
            this.tileEntities = tileEntities;
        }
    }
}
