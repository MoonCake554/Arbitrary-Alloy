package com.metallurgy.mod.event;

import com.metallurgy.mod.composition.CompositionHelper;
import com.metallurgy.mod.composition.MetalComposition;
import com.metallurgy.mod.item.ItemAlloyTool;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Map;

/**
 * Adds detailed tooltips to alloy items showing composition and derived stats.
 */
@SideOnly(Side.CLIENT)
public class TooltipHandler {

    @SubscribeEvent
    public void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        // Add tool-specific stats for alloy tools
        if (stack.getItem() instanceof ItemAlloyTool) {
            if (CompositionHelper.hasComposition(stack.getTagCompound())) {
                MetalComposition comp = CompositionHelper.getComposition(stack.getTagCompound());
                List<String> tooltip = event.getToolTip();

                // Add composition info
                tooltip.add("");
                tooltip.add("\u00a77Composition:");
                comp.getComposition().entrySet().stream()
                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                    .forEach(e -> {
                        tooltip.add(String.format("  \u00a77%s: \u00a7f%.1f%%",
                            capitalize(e.getKey().name()), e.getValue() * 100));
                    });

                // Add derived stats
                tooltip.add("");
                tooltip.add("\u00a77Derived Stats:");
                int durability = comp.calculateDurability(
                    com.metallurgy.mod.ModConfig.baseDurabilityIron,
                    com.metallurgy.mod.ModConfig.minimumDurability);
                float speed = comp.calculateSpeed(com.metallurgy.mod.ModConfig.baseSpeedIron);
                float damage = comp.calculateDamage(com.metallurgy.mod.ModConfig.baseDamageIron);
                int enchant = comp.calculateEnchantability(com.metallurgy.mod.ModConfig.baseEnchantabilityIron);
                double corr = comp.calculateCorrosionRate();

                tooltip.add(String.format("  \u00a77Durability: \u00a7a%d", durability));
                tooltip.add(String.format("  \u00a77Speed: \u00a7a%.1f", speed));
                tooltip.add(String.format("  \u00a77Damage: \u00a7a%.1f", damage));
                tooltip.add(String.format("  \u00a77Enchantability: \u00a7a%d", enchant));
                tooltip.add(String.format("  \u00a77Corrosion: \u00a7c%.1f%%/day",
                    corr * com.metallurgy.mod.ModConfig.corrosionBaseRate * 240));

                // Add corrosion warning based on environment
                int currentDamage = stack.getItemDamage();
                int maxDamage = stack.getMaxDamage();
                tooltip.add(String.format("  \u00a77Durability: \u00a7e%d/%d", maxDamage - currentDamage, maxDamage));
            }
        }
    }

    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return s.charAt(0) + s.substring(1).toLowerCase();
    }
}
