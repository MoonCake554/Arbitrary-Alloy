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
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nonnull;

/**
 * Alloy Pickaxe - mining speed depends on composition.
 */
public class ItemAlloyPickaxe extends ItemPickaxe implements IAlloyTool {

    public ItemAlloyPickaxe() {
        super(ToolMaterial.IRON);
        setRegistryName("arbitraryalloy", "alloy_pickaxe");
        setTranslationKey("metallurgy.alloy_pickaxe");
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
            MetalComposition comp = getComposition(stack);
            return comp.calculateDurability(ModConfig.baseDurabilityIron, ModConfig.minimumDurability);
        }
        return ModConfig.minimumDurability;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        if (hasComp(stack)) {
            MetalComposition comp = getComposition(stack);
            return comp.calculateEnchantability(ModConfig.baseEnchantabilityIron);
        }
        return 1;
    }

    @Override
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull IBlockState state) {
        float baseSpeed = ModConfig.baseSpeedIron;
        if (hasComp(stack)) {
            MetalComposition comp = getComposition(stack);
            baseSpeed = comp.calculateSpeed(ModConfig.baseSpeedIron);
        }
        // Only effective on pickaxe-appropriate materials
        Material material = state.getMaterial();
        if (material == Material.IRON || material == Material.ANVIL || material == Material.ROCK) {
            return baseSpeed;
        }
        return super.getDestroySpeed(stack, state);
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
            float damage = 1.0F;
            float speed = -2.8F;
            if (hasComp(stack)) {
                MetalComposition comp = getComposition(stack);
                damage += comp.calculateDamage(ModConfig.baseDamageIron);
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
            return getComposition(stack).toShortString() + " \u5408\u91D1\u9550";
        }
        return "\u672A\u77E5\u5408\u91D1\u9550";
    }
}
