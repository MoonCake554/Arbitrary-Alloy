package com.metallurgy.mod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import java.util.Random;

/**
 * Metal ore block. Each instance is associated with a specific EnumMetal.
 */
public class BlockOreMetal extends Block {

    private final String metalName;
    private final int harvestLevel;
    private final float hardness;
    private final float resistance;

    /**
     * @param metalName name of the metal (e.g., "copper")
     * @param harvestLevel harvest level (0=wood, 1=stone, 2=iron, 3=diamond)
     * @param hardness block hardness
     */
    public BlockOreMetal(String metalName, int harvestLevel, float hardness, float resistance) {
        super(Material.ROCK);
        this.metalName = metalName;
        this.harvestLevel = harvestLevel;
        this.hardness = hardness;
        this.resistance = resistance;
        setRegistryName("arbitraryalloy", "ore_" + metalName);
        setTranslationKey("metallurgy.ore_" + metalName);
        setHardness(hardness);
        setResistance(resistance);
        setHarvestLevel("pickaxe", harvestLevel);
        setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
    }

    public String getMetalName() {
        return metalName;
    }

    @Override
    @Nonnull
    public Item getItemDropped(@Nonnull IBlockState state, @Nonnull Random rand, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public int getExpDrop(IBlockState state, net.minecraft.world.IBlockAccess world, BlockPos pos, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();
        return MathHelper.getInt(rand, 1, 5);
    }
}
