package com.soloskyblock.island;

import com.soloskyblock.SoloSkyblockPlugin;
import com.soloskyblock.util.ColorUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.util.Arrays;
import java.util.ArrayList;

/**
 * Generates the iconic Hypixel Skyblock Private Island layout:
 * - Main Starter Island (bedrock spawn, exact oak tree, starter chest with Lava + Ice, Jerry, grass/dirt/stone underside)
 * - Side Cobblestone Minion Platform (5x5 cobblestone pad with working Cobblestone Minion I)
 * - Portal Island across a void gap (Hub Portal frame with glowing portal, pond, sugar cane, wheat patch, ore pocket)
 */
public final class IslandBuilder {

    private IslandBuilder() {
    }

    public static void clearArea(World world, IslandData data, int radius, int minY, int maxY) {
        // A reset is a destructive rebuild. Remove loose drops left in the build
        // area so previous block/container contents cannot spill into the new island.
        for (Entity entity : new ArrayList<Entity>(world.getEntities())) {
            if (entity instanceof Item) {
                Location dropLocation = entity.getLocation();
                if (data.isWithinBounds(dropLocation, radius)
                        && dropLocation.getY() >= minY && dropLocation.getY() <= maxY) {
                    entity.remove();
                }
            }
        }

        int cx = data.getCenterX();
        int cz = data.getCenterZ();
        for (int x = cx - radius; x <= cx + radius; x++) {
            for (int z = cz - radius; z <= cz + radius; z++) {
                for (int y = minY; y <= maxY; y++) {
                    Block block = world.getBlockAt(x, y, z);
                    if (block.getType() == Material.AIR) {
                        continue;
                    }

                    // Empty inventories before removing container blocks. This
                    // prevents chest/dropper/furnace contents becoming loose item
                    // entities when the reset deletes their tile entities.
                    BlockState state = block.getState();
                    if (state instanceof InventoryHolder) {
                        ((InventoryHolder) state).getInventory().clear();
                        // BlockState is a snapshot; commit the empty inventory
                        // before the underlying container/tile entity is removed.
                        state.update(true, false);
                    }
                    block.setType(Material.AIR, false);
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    public static void buildStarterIsland(SoloSkyblockPlugin plugin, World world, IslandData data) {
        int cx = data.getCenterX();
        int cy = data.getBaseY();
        int cz = data.getCenterZ();

        // Set biome across the island footprint
        Biome biome = data.getBiome();
        for (int x = cx - 24; x <= cx + 24; x++) {
            for (int z = cz - 24; z <= cz + 36; z++) {
                world.setBiome(x, z, biome);
            }
        }

        // 1. Main Starter Floating Island (around spawn 0, cy, 0)
        buildMainIslandTerrain(world, cx, cy, cz);

        // 2. Classic Bedrock Spawn Block directly beneath spawn feet
        setBlock(world, cx, cy, cz, Material.BEDROCK, 0);

        // 3. Classic Starter Oak Tree (front-left/right corner)
        buildStarterOakTree(world, cx + 3, cy + 1, cz - 2);

        // 4. Classic Starter Chest with Lava Bucket, 2x Ice, Rookie Pickaxe, Guide Book
        buildStarterChest(plugin, world, cx - 2, cy + 1, cz - 2);

        // 5. Cobblestone Minion 5x5 Platform (attached right beside starter island so minion works immediately!)
        buildMinionPlatform(world, cx + 8, cy, cz + 2);

        // 6. Small scenic foliage on starter island
        setBlock(world, cx - 3, cy + 1, cz, Material.LONG_GRASS, 1);
        setBlock(world, cx - 1, cy + 1, cz + 3, Material.YELLOW_FLOWER, 0);
        setBlock(world, cx + 2, cy + 1, cz + 3, Material.RED_ROSE, 0);
        setBlock(world, cx + 1, cy + 1, cz - 3, Material.LONG_GRASS, 1);
        setBlock(world, cx - 3, cy + 1, cz - 1, Material.LONG_GRASS, 1);

        // 7. Second Island: The Portal Island (across the classic void gap at z = +14..+26)
        buildPortalIsland(world, cx, cy, cz + 20);

        // Update default spawn and Jerry coordinates cleanly
        data.setSpawnOffsetX(0.5);
        data.setSpawnOffsetY(1.0);
        data.setSpawnOffsetZ(0.5);
        data.setSpawnYaw(0.0f); // Look straight toward the Portal Island
        data.setSpawnPitch(5.0f);
        data.setJerryOffsetX(-2.5);
        data.setJerryOffsetY(1.0);
        data.setJerryOffsetZ(2.5);
    }

    private static void buildMainIslandTerrain(World world, int cx, int cy, int cz) {
        // Depth map for a natural rounded Hypixel Skyblock starter island underside
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > 4.65) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;

                // Top grass layer
                setBlock(world, x, cy, z, Material.GRASS, 0);

                // Dirt layers tapering inward
                int depth;
                if (dist <= 1.5) {
                    depth = 6;
                } else if (dist <= 2.6) {
                    depth = 4;
                } else if (dist <= 3.6) {
                    depth = 3;
                } else {
                    depth = 2;
                }

                for (int dy = 1; dy <= depth; dy++) {
                    Material mat;
                    if (dy <= 2) {
                        mat = Material.DIRT;
                    } else if (dy == depth && dist <= 1.5) {
                        mat = Material.COBBLESTONE;
                    } else {
                        // Sprinkle subtle coal/iron ore in the underside just like Skyblock
                        int hash = Math.abs((dx * 31 + dz * 17 + dy * 13) % 19);
                        if (hash == 0) {
                            mat = Material.COAL_ORE;
                        } else if (hash == 5 && dy >= 4) {
                            mat = Material.IRON_ORE;
                        } else if (dy == 3) {
                            mat = (hash % 3 == 0) ? Material.STONE : Material.DIRT;
                        } else {
                            mat = Material.STONE;
                        }
                    }
                    setBlock(world, x, cy - dy, z, mat, 0);
                }
            }
        }

        // Slight edge irregularity for natural floating island silhouette
        setBlock(world, cx + 4, cy, cz - 2, Material.GRASS, 0);
        setBlock(world, cx + 4, cy - 1, cz - 2, Material.DIRT, 0);
        setBlock(world, cx - 2, cy - 4, cz + 1, Material.STONE, 0);
        setBlock(world, cx + 1, cy - 5, cz - 1, Material.STONE, 0);
    }

    private static void buildStarterOakTree(World world, int baseX, int baseY, int baseZ) {
        // Classic 5-tall oak trunk
        for (int y = 0; y < 5; y++) {
            setBlock(world, baseX, baseY + y, baseZ, Material.LOG, 0);
        }

        // Classic oak canopy layers (y+3 and y+4 are 5x5 trimmed corners)
        for (int dy = 2; dy <= 3; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    if (Math.abs(dx) == 2 && Math.abs(dz) == 2) {
                        // Trim most outer corners naturally
                        if (!((dy == 2) && (dx == -2 && dz == 2))) {
                            continue;
                        }
                    }
                    setBlockIfAir(world, baseX + dx, baseY + dy, baseZ + dz, Material.LEAVES, 0);
                }
            }
        }

        // Layer y+4: 3x3
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1 && dx == dz) {
                    continue;
                }
                setBlockIfAir(world, baseX + dx, baseY + 4, baseZ + dz, Material.LEAVES, 0);
            }
        }

        // Crown y+5: plus shape
        setBlockIfAir(world, baseX, baseY + 5, baseZ, Material.LEAVES, 0);
        setBlockIfAir(world, baseX + 1, baseY + 5, baseZ, Material.LEAVES, 0);
        setBlockIfAir(world, baseX - 1, baseY + 5, baseZ, Material.LEAVES, 0);
        setBlockIfAir(world, baseX, baseY + 5, baseZ + 1, Material.LEAVES, 0);
        setBlockIfAir(world, baseX, baseY + 5, baseZ - 1, Material.LEAVES, 0);
    }

    @SuppressWarnings("deprecation")
    private static void buildStarterChest(SoloSkyblockPlugin plugin, World world, int x, int y, int z) {
        Block block = world.getBlockAt(x, y, z);
        block.setType(Material.CHEST, false);
        block.setData((byte) 3, false); // Facing South (+Z, toward player spawn)

        BlockState state = block.getState();
        if (state instanceof Chest) {
            Chest chest = (Chest) state;
            Inventory inv = chest.getBlockInventory();
            inv.clear();
            // Classic Hypixel Skyblock starter chest contents
            inv.setItem(10, new ItemStack(Material.LAVA_BUCKET, 1));
            inv.setItem(11, new ItemStack(Material.ICE, 2));
            inv.setItem(12, new ItemStack(Material.SAPLING, 1));
            inv.setItem(14, new ItemStack(Material.SEEDS, 4));
            inv.setItem(15, new ItemStack(Material.APPLE, 2));
            if (plugin.getItemRegistry() != null) {
                inv.setItem(16, plugin.getItemRegistry().createItem("rookie_pickaxe", 1));
            } else {
                inv.setItem(16, new ItemStack(Material.WOOD_PICKAXE, 1));
            }
            inv.setItem(22, createWelcomeBook());
            chest.update(true, false);
        }
    }

    private static void buildMinionPlatform(World world, int mcX, int cy, int mcZ) {
        // Cozy connecting step from main island (x=cx+4..cx+5) to the minion pad
        for (int x = mcX - 4; x <= mcX - 3; x++) {
            setBlock(world, x, cy, mcZ - 1, Material.GRASS, 0);
            setBlock(world, x, cy, mcZ, Material.GRASS, 0);
            setBlock(world, x, cy - 1, mcZ - 1, Material.DIRT, 0);
            setBlock(world, x, cy - 1, mcZ, Material.DIRT, 0);
        }

        // 5x5 Cobblestone mining pad centered at (mcX, cy, mcZ)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int x = mcX + dx;
                int z = mcZ + dz;
                // Leave a couple outer spots as AIR so the Cobblestone Minion starts placing immediately!
                if ((dx == -2 && dz == -2) || (dx == 2 && dz == 2) || (dx == 0 && dz == 2)) {
                    setBlock(world, x, cy, z, Material.AIR, 0);
                } else {
                    setBlock(world, x, cy, z, Material.COBBLESTONE, 0);
                }
                // Underside support under center & inner ring
                int dist = Math.abs(dx) + Math.abs(dz);
                if (dist <= 2) {
                    setBlock(world, x, cy - 1, z, Material.DIRT, 0);
                    setBlock(world, x, cy - 2, z, Material.STONE, 0);
                } else if (dist == 3) {
                    setBlock(world, x, cy - 1, z, Material.COBBLESTONE, 0);
                }
            }
        }
        // Center anchor under the minion so it always looks grounded
        setBlock(world, mcX, cy, mcZ, Material.COBBLESTONE, 0);
        setBlock(world, mcX, cy - 1, mcZ, Material.STONE, 0);
        setBlock(world, mcX, cy - 2, mcZ, Material.STONE, 0);
        setBlock(world, mcX, cy - 3, mcZ, Material.COBBLESTONE, 0);
    }

    private static void buildPortalIsland(World world, int cx, int cy, int cz) {
        // Organic floating island centered at (cx, cy, cz)
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double norm = (dx * dx) / 36.0 + (dz * dz) / 36.0;
                if (norm > 1.05) {
                    continue;
                }
                int x = cx + dx;
                int z = cz + dz;

                setBlock(world, x, cy, z, Material.GRASS, 0);

                int depth;
                if (norm < 0.25) {
                    depth = 8;
                } else if (norm < 0.5) {
                    depth = 6;
                } else if (norm < 0.78) {
                    depth = 4;
                } else {
                    depth = 2;
                }

                for (int dy = 1; dy <= depth; dy++) {
                    Material mat;
                    if (dy <= 2) {
                        mat = Material.DIRT;
                    } else {
                        int hash = Math.abs((dx * 23 + dz * 41 + dy * 11) % 17);
                        if (hash == 0) {
                            mat = Material.COAL_ORE;
                        } else if (hash == 4 && dy >= 4) {
                            mat = Material.IRON_ORE;
                        } else if (dy == depth) {
                            mat = Material.COBBLESTONE;
                        } else {
                            mat = Material.STONE;
                        }
                    }
                    setBlock(world, x, cy - dy, z, mat, 0);
                }
            }
        }

        // Cobblestone landing edge facing the starter island (invites bridging!)
        for (int dx = -1; dx <= 1; dx++) {
            setBlock(world, cx + dx, cy, cz - 6, Material.COBBLESTONE, 0);
            setBlock(world, cx + dx, cy - 1, cz - 6, Material.COBBLESTONE, 0);
        }

        // Small Natural Pond (left side) with sugar cane
        setBlock(world, cx - 3, cy, cz - 2, Material.WATER, 0);
        setBlock(world, cx - 3, cy, cz - 1, Material.WATER, 0);
        setBlock(world, cx - 2, cy, cz - 2, Material.WATER, 0);
        setBlock(world, cx - 2, cy, cz - 1, Material.WATER, 0);
        setBlock(world, cx - 3, cy - 1, cz - 2, Material.DIRT, 0);
        setBlock(world, cx - 3, cy - 1, cz - 1, Material.DIRT, 0);
        setBlock(world, cx - 2, cy - 1, cz - 2, Material.DIRT, 0);
        setBlock(world, cx - 2, cy - 1, cz - 1, Material.DIRT, 0);
        setBlock(world, cx - 4, cy, cz - 2, Material.SAND, 0);
        setBlock(world, cx - 4, cy, cz - 1, Material.SAND, 0);
        setBlock(world, cx - 4, cy + 1, cz - 1, Material.SUGAR_CANE_BLOCK, 0);
        setBlock(world, cx - 4, cy + 2, cz - 1, Material.SUGAR_CANE_BLOCK, 0);

        // Starter Wheat Patch (right side)
        setBlock(world, cx + 3, cy, cz - 2, Material.WATER, 0);
        setBlock(world, cx + 3, cy - 1, cz - 2, Material.DIRT, 0);
        int[][] wheatSpots = {{2, -3}, {3, -3}, {4, -3}, {2, -2}, {4, -2}, {2, -1}, {3, -1}, {4, -1}};
        for (int[] spot : wheatSpots) {
            setBlock(world, cx + spot[0], cy, cz + spot[1], Material.SOIL, 7);
            setBlock(world, cx + spot[0], cy + 1, cz + spot[1], Material.CROPS, 5);
        }

        // Hub Portal Frame (back center of Portal Island, facing the starter island)
        buildHubPortalFrame(world, cx, cy + 1, cz + 2);

        // Classic flowers & grass tufts
        setBlock(world, cx - 1, cy + 1, cz - 4, Material.YELLOW_FLOWER, 0);
        setBlock(world, cx + 1, cy + 1, cz - 4, Material.RED_ROSE, 0);
        setBlock(world, cx - 4, cy + 1, cz + 2, Material.LONG_GRASS, 1);
        setBlock(world, cx + 4, cy + 1, cz + 2, Material.LONG_GRASS, 1);
        setBlock(world, cx - 2, cy + 1, cz + 3, Material.YELLOW_FLOWER, 0);
        setBlock(world, cx + 2, cy + 1, cz + 3, Material.RED_ROSE, 0);
    }

    @SuppressWarnings("deprecation")
    private static void buildHubPortalFrame(World world, int cx, int baseY, int pz) {
        // Polished foundation steps in front of the portal
        for (int dx = -2; dx <= 2; dx++) {
            setBlock(world, cx + dx, baseY - 1, pz, Material.SMOOTH_BRICK, 0);
            setBlock(world, cx + dx, baseY - 1, pz - 1, Material.COBBLESTONE, 0);
        }

        // Stone brick + oak log pillars (3 wide interior, 4 tall interior)
        for (int dy = 0; dy <= 4; dy++) {
            Material pillarMat = (dy == 0 || dy == 4) ? Material.SMOOTH_BRICK : Material.LOG;
            setBlock(world, cx - 2, baseY + dy, pz, pillarMat, 0);
            setBlock(world, cx + 2, baseY + dy, pz, pillarMat, 0);
        }
        // Top arch
        for (int dx = -1; dx <= 1; dx++) {
            setBlock(world, cx + dx, baseY + 4, pz, Material.SMOOTH_BRICK, 0);
        }
        // Decorative wooden accent slab on top center
        setBlock(world, cx, baseY + 5, pz, Material.WOOD_STEP, 0);
        setBlock(world, cx - 2, baseY + 5, pz, Material.TORCH, 5);
        setBlock(world, cx + 2, baseY + 5, pz, Material.TORCH, 5);

        // Glowing portal interior blocks (data 1 = facing North/South along X axis, physics disabled)
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = 0; dy <= 3; dy++) {
                Block portal = world.getBlockAt(cx + dx, baseY + dy, pz);
                portal.setTypeIdAndData(Material.PORTAL.getId(), (byte) 1, false);
            }
        }

        // Flanking oak fence posts with torches
        setBlock(world, cx - 3, baseY, pz - 1, Material.FENCE, 0);
        setBlock(world, cx - 3, baseY + 1, pz - 1, Material.TORCH, 5);
        setBlock(world, cx + 3, baseY, pz - 1, Material.FENCE, 0);
        setBlock(world, cx + 3, baseY + 1, pz - 1, Material.TORCH, 5);
    }

    private static ItemStack createWelcomeBook() {
        ItemStack book = new ItemStack(Material.WRITTEN_BOOK, 1);
        BookMeta meta = (BookMeta) book.getItemMeta();
        if (meta != null) {
            meta.setTitle(ColorUtil.color("&aIsland Guide"));
            meta.setAuthor("Jerry");
            meta.setPages(Arrays.asList(
                    ColorUtil.color(
                            "&6&lWELCOME TO\n&e&lSOLO SKYBLOCK!\n\n"
                                    + "&0This is your Private Island.\n\n"
                                    + "&2• &0Use the Lava & Ice in this chest to build a cobblestone generator.\n"
                                    + "&2• &0Check your &1Cobblestone Minion&0—he is already working!"
                    ),
                    ColorUtil.color(
                            "&6&lCOMMANDS\n\n"
                                    + "&9/is &8- &0Island home\n"
                                    + "&9/sb &8- &0Skyblock Menu\n"
                                    + "&9/craft &8- &0Portable workbench\n"
                                    + "&9/shop &8- &0Buy & sell items\n"
                                    + "&9/reforge &8- &0Reforge gear\n\n"
                                    + "&0Right-click &2Jerry &0for island settings & biomes!"
                    ),
                    ColorUtil.color(
                            "&6&lADMIN / TESTING\n\n"
                                    + "&9/sbitem <id>\n"
                                    + "&0Try: &5aote&0, &6hyperion&0, &agrappling_hook&0, &2jungle_axe&0, &easotj&0!\n\n"
                                    + "&9/minion <type> [tier]\n"
                                    + "&0Bridge to the &5Hub Portal &0island!"
                    )
            ));
            book.setItemMeta(meta);
        }
        return book;
    }

    @SuppressWarnings("deprecation")
    private static void setBlock(World world, int x, int y, int z, Material mat, int data) {
        Block block = world.getBlockAt(x, y, z);
        block.setTypeIdAndData(mat.getId(), (byte) data, false);
    }

    @SuppressWarnings("deprecation")
    private static void setBlockIfAir(World world, int x, int y, int z, Material mat, int data) {
        Block block = world.getBlockAt(x, y, z);
        if (block.getType() == Material.AIR) {
            block.setTypeIdAndData(mat.getId(), (byte) data, false);
        }
    }

    public static Location getStarterMinionLocation(IslandData data, World world) {
        return new Location(world, data.getCenterX() + 8.5, data.getBaseY() + 1.0, data.getCenterZ() + 2.5);
    }

    public static BlockFace getFacing(float yaw) {
        float norm = (yaw % 360 + 360) % 360;
        if (norm < 45 || norm >= 315) return BlockFace.SOUTH;
        if (norm < 135) return BlockFace.WEST;
        if (norm < 225) return BlockFace.NORTH;
        return BlockFace.EAST;
    }
}
