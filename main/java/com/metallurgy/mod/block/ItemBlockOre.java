package com.metallurgy.mod.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

/**
 * Custom ItemBlock for ore blocks, hardcodes Chinese display names.
 */
public class ItemBlockOre extends ItemBlock {

    private final String chineseName;

    public ItemBlockOre(Block block, String chineseName) {
        super(block);
        this.chineseName = chineseName;
        setRegistryName(block.getRegistryName());
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        return chineseName;
    }
}
