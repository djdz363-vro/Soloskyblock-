package com.soloskyblock.island;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.generator.ChunkGenerator;

import java.util.Random;

/**
 * Empty void chunk generator compatible with Spigot / PaperSpigot 1.8.8 / 1.8.9.
 */
public class VoidChunkGenerator extends ChunkGenerator {

    @Override
    @SuppressWarnings("deprecation")
    public byte[] generate(World world, Random random, int x, int z) {
        return new byte[32768];
    }

    @Override
    public ChunkData generateChunkData(World world, Random random, int x, int z, BiomeGrid biome) {
        return createChunkData(world);
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        return new Location(world, 0.5, 101.0, 0.5);
    }
}
