package com.metallurgy.mod.item;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.composition.MetalComposition;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import javax.annotation.Nonnull;

/**
 * Alloy Shovel - mining speed depends on composition.
 */
public class ItemAlloyShovel extends ItemSpade implements IAlloyTool {

    public ItemAlloyShovel() {
        super(ToolMaterial.IRON);
        setRegistryName("arbitraryalloy", "alloy_shovel");
        setTranslationKey("metallurgy.alloy_shovel");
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
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull IBlockState state) {
        float base = ModConfig.baseSpeedIron;
        if (hasComp(stack)) {
            base = getComposition(stack).calculateSpeed(ModConfig.baseSpeedIron);
        }
        Material mat = state.getMaterial();
        if (mat == Material.GROUND || mat == Material.GRASS || mat == Material.SAND
            || mat == Material.SNOW || mat == Material.CRAFTED_SNOW || mat == Material.CLAY) {
            return base;
        }
        return 1.0F;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, @Nonnull EntityLivingBase attacker) {
        stack.damageItem(2, attacker);
        return true;
    }

    @Override
    public boolean onBlockDestroyed(@Nonnull ItemStack stack, @Nonnull World world, @Nonnull IBlockState state,
                                    @Nonnull BlockPos pos, @Nonnull EntityLivingBase entityLiving) {
        if (state.getBlockHardness(world, pos) != 0.0D) {
            stack.damageItem(1, entityLiving);
        }
        return true;
    }

    @Override
    @Nonnull
    public Multimap<String, AttributeModifier> getAttributeModifiers(@Nonnull EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> map = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND) {
            float damage = 0.5F;
            float speed = -3.0F;
            if (hasComp(stack)) {
                MetalComposition comp = getComposition(stack);
                damage += comp.calculateDamage(ModConfig.baseDamageIron) * 0.5F;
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
            return getComposition(stack).toShortString() + " \u5408\u91D1\u9539";
        }
        return "\u672A\u77E5\u5408\u91D1\u9539";
    }
}
