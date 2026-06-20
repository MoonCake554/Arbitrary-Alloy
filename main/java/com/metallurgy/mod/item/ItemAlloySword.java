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
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import java.util.List;

public class ItemAlloySword extends ItemSword implements IAlloyTool {

    public ItemAlloySword() {
        super(ToolMaterial.IRON);
        setRegistryName("arbitraryalloy", "alloy_sword");
        setTranslationKey("metallurgy.alloy_sword");
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.COMBAT);
        setMaxStackSize(1);
    }

    public static MetalComposition getComposition(ItemStack stack) {
        if (stack.isEmpty() || stack.getTagCompound() == null) return new MetalComposition();
        return MetalComposition.readFromNBT(stack.getTagCompound());
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        if (stack.getTagCompound() != null && stack.getTagCompound().hasKey("alloy_composition")) {
            MetalComposition comp = getComposition(stack);
            return comp.calculateDurability(ModConfig.baseDurabilityIron, ModConfig.minimumDurability);
        }
        return ModConfig.minimumDurability;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        if (stack.getTagCompound() != null && stack.getTagCompound().hasKey("alloy_composition")) {
            MetalComposition comp = getComposition(stack);
            return comp.calculateEnchantability(ModConfig.baseEnchantabilityIron);
        }
        return 1;
    }

    @Override
    public float getAttackDamage() {
        return 3.0F;
    }

    @Override
    @Nonnull
    public Multimap<String, AttributeModifier> getAttributeModifiers(@Nonnull EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> map = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND) {
            float damage = 3.0F;
            float speed = -2.4F;
            if (stack.getTagCompound() != null && stack.getTagCompound().hasKey("alloy_composition")) {
                MetalComposition comp = getComposition(stack);
                damage += comp.calculateDamage(ModConfig.baseDamageIron) * 1.5F;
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
    public float getDestroySpeed(@Nonnull ItemStack stack, @Nonnull IBlockState state) {
        if (state.getMaterial() == net.minecraft.block.material.Material.WEB) {
            return 15.0F;
        }
        return 1.0F;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, @Nonnull EntityLivingBase attacker) {
        stack.damageItem(1, attacker);
        return true;
    }

    @Override
    public boolean onBlockDestroyed(@Nonnull ItemStack stack, @Nonnull World world, @Nonnull IBlockState state,
                                    @Nonnull BlockPos pos, @Nonnull EntityLivingBase entityLiving) {
        if (state.getBlockHardness(world, pos) != 0.0D) {
            stack.damageItem(2, entityLiving);
        }
        return true;
    }

    public boolean hasComposition(ItemStack stack) {
        return stackHasComposition(stack);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, @Nonnull ItemStack repair) {
        if (repair.getItem() == ModItems.metalIngot
            && ItemMetalIngot.hasComposition(repair)
            && stackHasComposition(toRepair)) {
            MetalComposition toolComp = getComposition(toRepair);
            MetalComposition repairComp = ItemMetalIngot.getComposition(repair);
            return toolComp.equalsComposition(repairComp);
        }
        return false;
    }

    private static boolean stackHasComposition(ItemStack stack) {
        return stack.getTagCompound() != null && stack.getTagCompound().hasKey("alloy_composition");
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        if (stackHasComposition(stack)) {
            return getComposition(stack).toShortString() + " \u5408\u91D1\u5251"; // "合金剑"
        }
        return "\u672A\u77E5\u5408\u91D1\u5251"; // "未知合金剑"
    }
}
