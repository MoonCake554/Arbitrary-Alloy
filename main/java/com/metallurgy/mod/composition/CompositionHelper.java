package com.metallurgy.mod.composition;

import net.minecraft.nbt.NBTTagCompound;

/**
 * Helper methods for composition operations exposed to other modules.
 */
public class CompositionHelper {

    /**
     * Get composition from an ItemStack's NBT, or empty if none.
     */
    public static MetalComposition getComposition(NBTTagCompound tag) {
        if (tag == null) return new MetalComposition();
        return MetalComposition.readFromNBT(tag);
    }

    /**
     * Set composition on an ItemStack's NBT.
     */
    public static void setComposition(NBTTagCompound tag, MetalComposition comp) {
        if (tag == null || comp == null) return;
        comp.writeToNBT(tag);
    }

    /**
     * Check if a tag has valid composition data.
     */
    public static boolean hasComposition(NBTTagCompound tag) {
        if (tag == null) return false;
        return tag.hasKey("alloy_composition");
    }

    /**
     * Average two compositions from NBT tags, returning a new composition.
     */
    public static MetalComposition averageCompositions(NBTTagCompound tagA, NBTTagCompound tagB) {
        MetalComposition compA = getComposition(tagA);
        MetalComposition compB = getComposition(tagB);
        return MetalComposition.average(compA, compB);
    }
}
