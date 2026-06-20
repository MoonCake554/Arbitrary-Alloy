package com.metallurgy.mod.item;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.composition.MetalComposition;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nonnull;

/**
 * Alloy Hoe - tilling efficiency depends on composition.
 */
public class ItemAlloyHoe extends ItemHoe implements IAlloyTool {

    public ItemAlloyHoe() {
        super(ToolMaterial.IRON);
        setRegistryName("arbitraryalloy", "alloy_hoe");
        setTranslationKey("metallurgy.alloy_hoe");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.TOOLS);
        setMaxStackSize(1);
    }

    public static MetalComposition getComposition(ItemStack stack) {
        if (stack.isEmpty() || stack.getTagCompound() == null) return new MetalComposition();
        return MetalComposition.readFromNBT(stack.getTagCompound());
    }

    private static boolean hasComp(ItemStack stack) {
        return stack.getTagCompound() != null && stack.getTagCompound().hasKey("alloy_composition");
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (hasComp(stack)) {
            return getComposition(stack).calculateDurability(ModConfig.baseDurabilityIron, ModConfig.minimumDurability);
        }
        return ModConfig.minimumDurability;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        if (hasComp(stack)) {
            return getComposition(stack).calculateEnchantability(ModConfig.baseEnchantabilityIron);
        }
        return 1;
    }

    @Override
    @Nonnull
    public Multimap<String, AttributeModifier> getAttributeModifiers(@Nonnull EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> map = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND) {
            float damage = 0.0F;
            float speed = -3.0F;
            if (hasComp(stack)) {
                MetalComposition comp = getComposition(stack);
                damage += comp.calculateDamage(ModConfig.baseDamageIron) * 0.3F;
                speed *= comp.calculateSpeed(1.0F);
            }
            map.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Tool modifier", damage, 0));
            map.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                new AttributeModifier(ATTACK_SPEED_MODIFIER, "Tool modifier", speed, 0));
        }
        return map;
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, @Nonnull ItemStack repair) {
        if (repair.getItem() == ModItems.metalIngot && ItemMetalIngot.hasComposition(repair) && hasComp(toRepair)) {
            return getComposition(toRepair).equalsComposition(ItemMetalIngot.getComposition(repair));
        }
        return false;
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        if (hasComp(stack)) {
            return getComposition(stack).toShortString() + " \u5408\u91D1\u9504";
        }
        return "\u672A\u77E5\u5408\u91D1\u9504";
    }
}
