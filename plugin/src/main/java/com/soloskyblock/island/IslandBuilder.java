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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;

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

    public static void buildStarterIsland(SoloSkyblockPlugin plugin, World world, IslandData data) {
        int cx = data.getCenterX();
        int cy = data.getBaseY();
        int cz = data.getCenterZ();

        // Set the configured biome across the full two-island scan footprint.
        Biome biome = data.getBiome();
        for (int x = cx - 14; x <= cx + 13; x++) {
            for (int z = cz - 14; z <= cz + 45; z++) {
                world.setBiome(x, z, biome);
            }
        }

        try (InputStream schematic = plugin.getResource("starter-island.schematic")) {
            int placed = IslandSchematicLoader.paste(
                    schematic, world, cx, cy, cz, plugin.getLogger());
            plugin.getLogger().info("Pasted scanned private-island layout: "
                    + placed + " non-air blocks.");
        } catch (IOException ex) {
            plugin.getLogger().severe("Could not load starter-island.schematic: " + ex.getMessage());
            throw new IllegalStateException("The scanned private island could not be generated", ex);
        }

        // Preserve the existing functional starter chest and item kit.
        // This plugin-managed chest is beside the spawn on the grassy island.
        buildStarterChest(plugin, world, cx - 2, cy + 1, cz - 2);

        data.setSpawnOffsetX(0.5);
        data.setSpawnOffsetY(1.0);
        data.setSpawnOffsetZ(0.5);
        data.setSpawnYaw(0.0f);
        data.setSpawnPitch(5.0f);
        data.setJerryOffsetX(-2.5);
        data.setJerryOffsetY(1.0);
        data.setJerryOffsetZ(2.5);

        // The captured portal is at source center (13.5, 103, 50.5),
        // relative to the spawn-island surface anchor (14, 100, 14).
        data.setPortalOffsetX(-0.5);
        data.setPortalOffsetY(3.0);
        data.setPortalOffsetZ(36.5);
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
