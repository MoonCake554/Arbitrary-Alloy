package com.metallurgy.mod.item;

import com.metallurgy.mod.composition.CompositionHelper;
import com.metallurgy.mod.composition.EnumMetal;
import com.metallurgy.mod.composition.MetalComposition;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemMetalIngot extends Item {

    public ItemMetalIngot() {
        setRegistryName("arbitraryalloy", "metal_ingot");
        setTranslationKey("metallurgy.metal_ingot");
        setCreativeTab(CreativeTabs.MATERIALS);
        setMaxStackSize(64);
    }

    public static ItemStack createStack(MetalComposition comp) {
        ItemStack stack = new ItemStack(ModItems.metalIngot);
        NBTTagCompound tag = new NBTTagCompound();
        comp.writeToNBT(tag);
        stack.setTagCompound(tag);
        return stack;
    }

    public static MetalComposition getComposition(ItemStack stack) {
        if (stack.isEmpty() || stack.getTagCompound() == null) return new MetalComposition();
        return MetalComposition.readFromNBT(stack.getTagCompound());
    }

    public static boolean hasComposition(ItemStack stack) {
        return !stack.isEmpty() && stack.getTagCompound() != null
            && CompositionHelper.hasComposition(stack.getTagCompound());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(@Nonnull ItemStack stack, @Nullable World world, List<String> tooltip, @Nonnull ITooltipFlag flag) {
        if (hasComposition(stack)) {
            MetalComposition comp = getComposition(stack);
            tooltip.add("\u6210\u5206:"); // 成分:
            comp.getComposition().entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    tooltip.add(String.format("  %s: %.1f%%", e.getKey().chineseName, e.getValue() * 100));
                });
            if (comp.hasCarbon()) {
                tooltip.add("  \u3010\u78B3\u94A2\u3011");
            } else if (comp.isPureMetal()) {
                tooltip.add("  \u3010\u7EAF\u91D1\u5C5E\u3011");
            } else {
                tooltip.add("  \u3010\u5408\u91D1\u3011");
            }
        }
    }

    @Override
    @Nonnull
    public String getItemStackDisplayName(@Nonnull ItemStack stack) {
        if (hasComposition(stack)) {
            return getComposition(stack).toShortString() + " \u91D1\u5C5E\u952D"; // "金属锭"
        }
        return "\u672A\u77E5\u5408\u91D1\u952D"; // "未知合金锭"
    }
}
