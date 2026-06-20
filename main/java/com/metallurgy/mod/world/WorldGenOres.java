package com.metallurgy.mod.world;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.block.ModBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockMatcher;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

/**
 * Generates metal ore veins in the world.
 * Distribution mimics real-world ore occurrence:
 * - Aluminum: very common, surface to mid-depth (bauxite-like)
 * - Copper: common, surface to mid-depth
 * - Zinc/Lead: less common, mid-depth
 * - Tin: rare, mid-depth
 * - Nickel: rare, deep
 * - Silver: very rare, deep
 * - Chromium: rare, deep
 * - Manganese: uncommon, mid-depth
 * - Titanium/Tungsten/Platinum: very rare, very deep
 */
public class WorldGenOres implements IWorldGenerator {

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() == 0) {
            generateOverworld(random, chunkX, chunkZ, world);
        }
    }

    private void generateOverworld(Random random, int chunkX, int chunkZ, World world) {
        // Aluminum - like bauxite, surface to shallow
        addOreSpawn(ModBlocks.oreAluminum.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            14, 40, 72, ModConfig.oreVeinSizeAluminum, ModConfig.oreCountAluminum);

        // Copper - common, surface to mid
        addOreSpawn(ModBlocks.oreCopper.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            14, 20, 68, ModConfig.oreVeinSizeCopper, ModConfig.oreCountCopper);

        // Zinc - mid depth
        addOreSpawn(ModBlocks.oreZinc.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            12, 10, 45, ModConfig.oreVeinSizeZinc, ModConfig.oreCountZinc);

        // Lead - mid to deep
        addOreSpawn(ModBlocks.oreLead.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            10, 5, 35, ModConfig.oreVeinSizeLead, ModConfig.oreCountLead);

        // Tin - rare, mid depth
        addOreSpawn(ModBlocks.oreTin.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            8, 15, 40, ModConfig.oreVeinSizeTin, ModConfig.oreCountTin);

        // Manganese - uncommon, mid depth
        addOreSpawn(ModBlocks.oreManganese.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            8, 10, 40, ModConfig.oreVeinSizeCopper, ModConfig.oreCountCopper / 2);

        // Nickel - rare, deep
        addOreSpawn(ModBlocks.oreNickel.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            6, 5, 25, ModConfig.oreVeinSizeNickel, ModConfig.oreCountNickel);

        // Silver - very rare, deep
        addOreSpawn(ModBlocks.oreSilver.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            4, 5, 20, ModConfig.oreVeinSizeSilver, ModConfig.oreCountSilver);

        // Chromium - rare, deep
        addOreSpawn(ModBlocks.oreChromium.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            4, 5, 25, ModConfig.oreVeinSizeNickel, ModConfig.oreCountNickel);

        // Titanium - very rare, deep
        addOreSpawn(ModBlocks.oreTitanium.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            4, 5, 20, 3, 3);

        // Tungsten - very rare, deepest
        addOreSpawn(ModBlocks.oreTungsten.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            3, 5, 16, 2, 2);

        // Platinum - extremely rare, deepest
        addOreSpawn(ModBlocks.orePlatinum.getDefaultState(),
            Blocks.STONE.getDefaultState(), world, random, chunkX, chunkZ,
            3, 2, 12, 2, 1);
    }

    private void addOreSpawn(IBlockState oreState, IBlockState targetState,
                              World world, Random random, int chunkX, int chunkZ,
                              int maxY, int minY, int veinSize, int chance) {
        addOreSpawn(oreState, targetState, world, random, chunkX, chunkZ,
            chance, minY, maxY, veinSize, chance);
    }

    private void addOreSpawn(IBlockState oreState, IBlockState targetState,
                              World world, Random random, int chunkX, int chunkZ,
                              int spawnCount, int minY, int maxY, int veinSize, int chancesToSpawn) {
        int heightRange = maxY - minY;
        WorldGenMinable gen = new WorldGenMinable(oreState, veinSize, BlockMatcher.forBlock(targetState.getBlock()));

        for (int i = 0; i < chancesToSpawn; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = minY + random.nextInt(heightRange);
            int z = chunkZ * 16 + random.nextInt(16);
            gen.generate(world, random, new BlockPos(x, y, z));
        }
    }
}
