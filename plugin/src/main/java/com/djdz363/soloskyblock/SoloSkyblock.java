package com.djdz363.soloskyblock;

import java.util.Random;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.ChunkGenerator.BiomeGrid;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class SoloSkyblock extends JavaPlugin {

    private static final String WORLD_NAME = "skyblock";
    private static final int ISLAND_Y = 100;

    @Override
    public void onEnable() {
        getLogger().info("SoloSkyblock has been enabled!");
        getLogger().info("Use /island to create your island.");
    }

    @Override
    public void onDisable() {
        saveConfig();
        getLogger().info("SoloSkyblock has been disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {

        if (!command.getName().equalsIgnoreCase("island")) {
            return false;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }

        Player player = (Player) sender;
        World world = getSkyblockWorld();

        if (world == null) {
            player.sendMessage(ChatColor.RED + "Could not load the SkyBlock world.");
            return true;
        }

        String path = "islands." + player.getUniqueId().toString();

        if (!getConfig().contains(path + ".x")) {
            int islandNumber = getConfig().getInt("islands.next-id", 0);
            int x = islandNumber * 256;
            int z = 0;

            createIsland(world, x, z);

            getConfig().set("islands.next-id", islandNumber + 1);
            getConfig().set(path + ".x", x);
            getConfig().set(path + ".z", z);
            saveConfig();

            player.sendMessage(ChatColor.GREEN + "Your SkyBlock island has been created!");
            player.sendMessage(ChatColor.YELLOW + "Welcome to SoloSkyblock!");
            player.teleport(new Location(world, x + 0.5, ISLAND_Y + 1, z + 0.5));
        } else {
            int x = getConfig().getInt(path + ".x");
            int z = getConfig().getInt(path + ".z");

            player.teleport(new Location(world, x + 0.5, ISLAND_Y + 1, z + 0.5));
            player.sendMessage(ChatColor.GREEN + "Welcome back to your island!");
        }

        return true;
    }

    private World getSkyblockWorld() {
        World world = Bukkit.getWorld(WORLD_NAME);

        if (world == null) {
            WorldCreator creator = new WorldCreator(WORLD_NAME);
            creator.environment(World.Environment.NORMAL);
            creator.generator(new ChunkGenerator() {
                @Override
                public byte[][] generateBlockSections(World world, Random random,
                                                       int x, int z, BiomeGrid biomes) {
                    return new byte[world.getMaxHeight() / 16][];
                }
            });

            world = creator.createWorld();

            if (world != null) {
                world.setSpawnLocation(0, ISLAND_Y + 1, 0);
            }
        }

        return world;
    }

    private void createIsland(World world, int x, int z) {

        // Main floating island platform.
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                world.getBlockAt(x + dx, ISLAND_Y - 1, z + dz)
                     .setType(Material.DIRT);
                world.getBlockAt(x + dx, ISLAND_Y, z + dz)
                     .setType(Material.GRASS);
            }
        }

        // Oak tree.
        for (int y = 1; y <= 4; y++) {
            world.getBlockAt(x - 2, ISLAND_Y + y, z - 2)
                 .setType(Material.LOG);
        }

        for (int y = 3; y <= 4; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if ((dx != 0 || dz != 0) &&
                        Math.abs(dx) + Math.abs(dz) <= 3) {
                        world.getBlockAt(x - 2 + dx, ISLAND_Y + y,
                                         z - 2 + dz).setType(Material.LEAVES);
                    }
                }
            }
        }

        // Starter chest.
        world.getBlockAt(x + 2, ISLAND_Y + 1, z - 2)
             .setType(Material.CHEST);

        Chest chest = (Chest) world.getBlockAt(
            x + 2, ISLAND_Y + 1, z - 2
        ).getState();

        chest.getBlockInventory().addItem(
            new ItemStack(Material.SAPLING, 1),
            new ItemStack(Material.MELON_SEEDS, 1),
            new ItemStack(Material.PUMPKIN_SEEDS, 1),
            new ItemStack(Material.SUGAR_CANE, 1),
            new ItemStack(Material.CACTUS, 1),
            new ItemStack(Material.RED_MUSHROOM, 1),
            new ItemStack(Material.BROWN_MUSHROOM, 1),
            new ItemStack(Material.ICE, 2)
        );

        // Enclosed cobblestone generator.
        for (int dx = -2; dx <= 2; dx++) {
            world.getBlockAt(x + dx, ISLAND_Y + 1, z + 2)
                 .setType(Material.STONE);
            world.getBlockAt(x + dx, ISLAND_Y + 1, z + 4)
                 .setType(Material.STONE);
        }

        world.getBlockAt(x - 3, ISLAND_Y + 1, z + 3)
             .setType(Material.STONE);
        world.getBlockAt(x + 3, ISLAND_Y + 1, z + 3)
             .setType(Material.STONE);

        world.getBlockAt(x - 2, ISLAND_Y + 1, z + 3)
             .setType(Material.LAVA);
        world.getBlockAt(x + 2, ISLAND_Y + 1, z + 3)
             .setType(Material.WATER);
    }
}
