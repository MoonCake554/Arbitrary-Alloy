package com.metallurgy.mod.item;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.composition.MetalComposition;
import com.google.common.collect.Multimap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import javax.annotation.Nonnull;

/**
 * Base class for all alloy tools.
 * Dynamically computes stats (durability, speed, damage, enchantability)
 * from the NBT-stored MetalComposition.
 */
public class ItemAlloyTool extends Item {

    protected final float baseAttackDamage;

    public ItemAlloyTool(String name, float baseAttackDamage) {
        this.baseAttackDamage = baseAttackDamage;
        setRegistryName("arbitraryalloy", name);
        setTranslationKey("metallurgy." + name);
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    /**
     * Get composition from tool's ItemStack.
     */
    public static MetalComposition getComposition(ItemStack stack) {
        if (stack.isEmpty() || stack.getTagCompound() == null) return new MetalComposition();
        return MetalComposition.readFromNBT(stack.getTagCompound());
    }

    /**
     * Check if tool has valid composition data.
     */
    public static boolean hasComposition(ItemStack stack) {
        return !stack.isEmpty() && stack.getTagCompound() != null
            && stack.getTagCompound().hasKey("alloy_composition");
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (hasComposition(stack)) {
            MetalComposition comp = getComposition(stack);
            return comp.calculateDurability(ModConfig.baseDurabilityIron, ModConfig.minimumDurability);
        }
        return ModConfig.minimumDurability;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        if (hasComposition(stack)) {
            MetalComposition comp = getComposition(stack);
            return comp.calculateEnchantability(ModConfig.baseEnchantabilityIron);
        }
        return 1;
    }

    @Override
    public boolean isDamageable() {
        return true;
    }

    @Override
    public boolean isEnchantable(@Nonnull ItemStack stack) {
        return true;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, @Nonnull ItemStack repair) {
        // Can repair with metal ingots of same composition
        if (repair.getItem() == ModItems.metalIngot
            && ItemMetalIngot.hasComposition(repair)
            && hasComposition(toRepair)) {
            MetalComposition toolComp = getComposition(toRepair);
            MetalComposition repairComp = ItemMetalIngot.getComposition(repair);
            return toolComp.equalsComposition(repairComp);
        }
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, @Nonnull ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return true;
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        if (hasComposition(stack)) {
            MetalComposition comp = getComposition(stack);
            String prefix = comp.toShortString();
            return prefix + " " + super.getItemStackDisplayName(stack);
        }
        return super.getItemStackDisplayName(stack);
    }
}
