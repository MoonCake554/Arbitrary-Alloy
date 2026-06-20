package com.metallurgy.mod.event;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.composition.CompositionHelper;
import com.metallurgy.mod.composition.MetalComposition;
import com.metallurgy.mod.item.ItemAlloyTool;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Random;

/**
 * Handles the corrosion/rusting mechanism for alloy tools.
 * Tools slowly lose durability based on:
 * - Environment (water, rain, humid biomes)
 * - Metal composition (some metals rust faster)
 * - Random factor
 * 
 * Triggered on player tick to check held items and inventory.
 */
public class CorrosionHandler {

    private static final Random RAND = new Random();
    private static int tickCounter = 0;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (event.player.world.isRemote) return;

        EntityPlayer player = event.player;
        tickCounter++;

        // Only check every 100 ticks (5 seconds) to reduce overhead
        if (tickCounter % 100 != 0) return;

        World world = player.world;
        BlockPos pos = player.getPosition();
        Biome biome = world.getBiome(pos);

        // Calculate environment multiplier
        double envMultiplier = 1.0;

        // Check if player is in water
        if (player.isInWater()) {
            envMultiplier = ModConfig.corrosionWaterMultiplier;
        }
        // Check if it's raining at player's position (and player can see sky)
        else if (world.isRaining() && world.canSeeSky(pos)) {
            envMultiplier = ModConfig.corrosionRainMultiplier;
        }
        // Check if the biome is humid (rainfall >= 0.8)
        else if (biome != null && biome.getRainfall() >= 0.8f) {
            envMultiplier = ModConfig.corrosionHumidBiomeMultiplier;
        }

        // Check main hand item
        ItemStack heldItem = player.getHeldItemMainhand();
        applyCorrosion(heldItem, envMultiplier);

        // Also check off-hand
        ItemStack offhandItem = player.getHeldItemOffhand();
        applyCorrosion(offhandItem, envMultiplier);

        // Check inventory armor slots (tools might be there)
        for (ItemStack stack : player.inventory.armorInventory) {
            applyCorrosion(stack, envMultiplier * 0.5); // Lower rate in armor slots
        }
        // Check full inventory
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack == heldItem || stack == offhandItem) continue; // Already checked
            applyCorrosion(stack, envMultiplier * 0.3); // Much lower rate in inventory
        }
    }

    /**
     * Apply corrosion to a single ItemStack if it's an alloy tool.
     */
    private void applyCorrosion(ItemStack stack, double envMultiplier) {
        if (stack.isEmpty()) return;
        if (!(stack.getItem() instanceof ItemAlloyTool)) return;
        if (!CompositionHelper.hasComposition(stack.getTagCompound())) return;

        // Get composition and calculate corrosion rate
        MetalComposition comp = CompositionHelper.getComposition(stack.getTagCompound());
        double compositionRate = comp.calculateCorrosionRate();

        // Calculate final corrosion chance (per check cycle)
        // Base formula: corrosionBaseRate * compositionRate * envMultiplier * randomVariance
        double variance = 1.0 + (RAND.nextDouble() * 2 - 1) * ModConfig.corrosionRandomVariance;
        double corrosionChance = ModConfig.corrosionBaseRate * compositionRate * envMultiplier * variance;

        // Convert to per-check probability (checks happen every 100 ticks = 5s)
        // Base rate is probability per 1000 ticks, we check every 100 ticks
        double probability = corrosionChance / 10.0;

        if (RAND.nextDouble() < probability) {
            // Apply 1 point of durability damage
            stack.damageItem(1, null);
        }
    }
}
