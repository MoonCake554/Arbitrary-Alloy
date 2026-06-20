package com.metallurgy.mod.event;

import com.metallurgy.mod.ModConfig;
import com.metallurgy.mod.block.ModBlocks;
import com.metallurgy.mod.composition.EnumMetal;
import com.metallurgy.mod.composition.MetalComposition;
import com.metallurgy.mod.item.ItemMetalIngot;
import com.metallurgy.mod.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles:
 * 1. Ore → Metal Ingot (random carbon, via "ore_metal" marker)
 * 2. Metal Ingot → Metal Ingot (decarburizing, hack: read furnace input slot via ContainerFurnace)
 */
public class SmeltingHandler {

    private static final Map<Block, EnumMetal> ORE_TO_METAL = new HashMap<>();

    static {
        ORE_TO_METAL.put(ModBlocks.oreCopper, EnumMetal.COPPER);
        ORE_TO_METAL.put(ModBlocks.oreTin, EnumMetal.TIN);
        ORE_TO_METAL.put(ModBlocks.oreZinc, EnumMetal.ZINC);
        ORE_TO_METAL.put(ModBlocks.oreLead, EnumMetal.LEAD);
        ORE_TO_METAL.put(ModBlocks.oreNickel, EnumMetal.NICKEL);
        ORE_TO_METAL.put(ModBlocks.oreSilver, EnumMetal.SILVER);
        ORE_TO_METAL.put(ModBlocks.oreAluminum, EnumMetal.ALUMINUM);
        ORE_TO_METAL.put(ModBlocks.oreManganese, EnumMetal.MANGANESE);
        ORE_TO_METAL.put(ModBlocks.oreChromium, EnumMetal.CHROMIUM);
        ORE_TO_METAL.put(ModBlocks.oreTitanium, EnumMetal.TITANIUM);
        ORE_TO_METAL.put(ModBlocks.oreTungsten, EnumMetal.TUNGSTEN);
        ORE_TO_METAL.put(ModBlocks.orePlatinum, EnumMetal.PLATINUM);
    }

    @SubscribeEvent
    public void onItemSmelted(PlayerEvent.ItemSmeltedEvent event) {
        ItemStack output = event.smelting;
        if (output.getItem() != ModItems.metalIngot) return;

        NBTTagCompound tag = output.getTagCompound();
        if (tag == null) return;

        // Case 1: ore → ingot (has "ore_metal" marker)
        if (tag.hasKey("ore_metal")) {
            try {
                EnumMetal metal = EnumMetal.valueOf(tag.getString("ore_metal"));
                MetalComposition comp = MetalComposition.fromOre(metal,
                    ModConfig.carbonInitialMin, ModConfig.carbonInitialMax);
                tag.removeTag("ore_metal");
                tag.removeTag("alloy_composition");
                comp.writeToNBT(tag);
            } catch (IllegalArgumentException ignored) {}
            return;
        }

        // Case 2: ingot → ingot (has "decarb" marker, hack: read input from furnace)
        if (tag.hasKey("decarb")) {
            tag.removeTag("decarb");
            tag.removeTag("alloy_composition");

            // Hack: read the furnace's input slot to get the original composition
            MetalComposition inputComp = readFurnaceInputComposition(event.player.openContainer);
            if (inputComp != null && inputComp.hasCarbon()) {
                MetalComposition reduced = MetalComposition.reduceCarbon(inputComp,
                    ModConfig.carbonReductionMin, ModConfig.carbonReductionMax);
                reduced.writeToNBT(tag);
            }
            // If inputComp is null or has no carbon, output has no composition (edge case)
        }
    }

    /**
     * Hack: access the furnace's input slot via the player's open ContainerFurnace.
     * Only works when the player has the furnace GUI open.
     * @return composition from the input slot, or null if unavailable
     */
    private MetalComposition readFurnaceInputComposition(Container container) {
        if (!(container instanceof ContainerFurnace)) return null;

        // Slot 0 = furnace input (SlotFurnaceFuel in vanilla)
        ItemStack inputStack = container.getSlot(0).getStack();
        if (!inputStack.isEmpty() && inputStack.getItem() == ModItems.metalIngot
            && ItemMetalIngot.hasComposition(inputStack)) {
            return ItemMetalIngot.getComposition(inputStack);
        }

        // Input slot may be empty if this was the last item in the stack.
        // Fallback: try reading the furnace TE's input slot directly via reflection.
        ContainerFurnace furnaceContainer = (ContainerFurnace) container;
        try {
            java.lang.reflect.Field teField = ContainerFurnace.class.getDeclaredField("field_75157_f");
            teField.setAccessible(true);
            TileEntityFurnace furnace = (TileEntityFurnace) teField.get(furnaceContainer);
            ItemStack teInput = furnace.getStackInSlot(0);
            if (!teInput.isEmpty() && teInput.getItem() == ModItems.metalIngot
                && ItemMetalIngot.hasComposition(teInput)) {
                return ItemMetalIngot.getComposition(teInput);
            }
        } catch (Exception ignored) {
            // Try alternate field name
            try {
                for (java.lang.reflect.Field f : ContainerFurnace.class.getDeclaredFields()) {
                    if (f.getType() == TileEntityFurnace.class) {
                        f.setAccessible(true);
                        TileEntityFurnace furnace = (TileEntityFurnace) f.get(furnaceContainer);
                        ItemStack teInput = furnace.getStackInSlot(0);
                        if (!teInput.isEmpty() && teInput.getItem() == ModItems.metalIngot
                            && ItemMetalIngot.hasComposition(teInput)) {
                            return ItemMetalIngot.getComposition(teInput);
                        }
                    }
                }
            } catch (Exception ignored2) {}
        }

        return null;
    }

    public static void registerSmeltingRecipes() {
        // Helper: register an ore (Block) → metal ingot recipe
        java.util.function.BiConsumer<Block, EnumMetal> registerOreSmelting = (ore, metal) -> {
            ItemStack output = makeOutputStack(metal);
            GameRegistry.addSmelting(ore, output, 1.0f + metal.ordinal() * 0.2f);
        };
        // Mod ores (Block-based: GameRegistry works since these are new blocks)
        for (Map.Entry<Block, EnumMetal> entry : ORE_TO_METAL.entrySet()) {
            registerOreSmelting.accept(entry.getKey(), entry.getValue());
        }

        // Vanilla iron/gold ore → metal ingot handled in VanillaRemovalHandler.postInit
        // (remove + re-register to guarantee override)

        // Metal Ingot → Metal Ingot (decarburizing, with "decarb" marker)
        ItemStack decarbOutput = new ItemStack(ModItems.metalIngot);
        NBTTagCompound decarbTag = new NBTTagCompound();
        decarbTag.setBoolean("decarb", true);
        decarbOutput.setTagCompound(decarbTag);
        GameRegistry.addSmelting(ModItems.metalIngot, decarbOutput, 0.3f);
    }

    private static ItemStack makeOutputStack(EnumMetal metal) {
        ItemStack output = new ItemStack(ModItems.metalIngot);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("ore_metal", metal.name());
        MetalComposition placeholder = MetalComposition.fromOre(metal,
            ModConfig.carbonInitialMin, ModConfig.carbonInitialMax);
        placeholder.writeToNBT(tag);
        tag.setString("ore_metal", metal.name());
        output.setTagCompound(tag);
        return output;
    }
}
