package com.metallurgy.mod.event;

import com.metallurgy.mod.composition.MetalComposition;
import com.metallurgy.mod.item.IAlloyTool;
import com.metallurgy.mod.item.ItemMetalIngot;
import com.metallurgy.mod.item.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.ItemCraftedEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles custom crafting behavior:
 * - Two+ Metal Ingots -> same count Metal Ingots (averaged composition)
 * - Metal Ingots + sticks -> Alloy Tools (writes composition NBT)
 */
public class CraftingHandler {

    @SubscribeEvent
    public void onItemCrafted(ItemCraftedEvent event) {
        InventoryCrafting craftMatrix = (InventoryCrafting) event.craftMatrix;
        ItemStack result = event.crafting;

        // Recipe: 2+ Metal Ingots -> same count Metal Ingots (averaged composition)
        if (result.getItem() == ModItems.metalIngot) {
            handleBlendingCrafting(craftMatrix, result);
            return;
        }

        // Recipe: Metal Ingots + sticks -> Alloy Tool (writes composition)
        if (result.getItem() instanceof IAlloyTool) {
            handleToolCrafting(craftMatrix, result);
            return;
        }
    }

    /**
     * N Metal Ingots -> N Metal Ingots (averaged composition)
     * Supports 2-9 ingots, averages all their compositions.
     */
    private void handleBlendingCrafting(InventoryCrafting craftMatrix, ItemStack result) {
        List<MetalComposition> comps = new ArrayList<>();
        int count = 0;

        for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
            ItemStack stack = craftMatrix.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() == ModItems.metalIngot && ItemMetalIngot.hasComposition(stack)) {
                comps.add(ItemMetalIngot.getComposition(stack));
                count++;
            }
        }

        if (count >= 2) {
            // Average all compositions
            MetalComposition avg = comps.get(0).copy();
            for (int i = 1; i < comps.size(); i++) {
                avg = MetalComposition.average(avg, comps.get(i));
            }
            NBTTagCompound tag = new NBTTagCompound();
            avg.writeToNBT(tag);
            result.setTagCompound(tag);
        }
    }

    /**
     * Ingots + sticks -> Tool
     * Always writes the first ingot's composition to the tool result,
     * even if not all ingots match (uses the first one).
     */
    private void handleToolCrafting(InventoryCrafting craftMatrix, ItemStack result) {
        ItemStack firstIngot = null;
        int ingotCount = 0;

        for (int i = 0; i < craftMatrix.getSizeInventory(); i++) {
            ItemStack stack = craftMatrix.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() == ModItems.metalIngot && ItemMetalIngot.hasComposition(stack)) {
                if (firstIngot == null) firstIngot = stack;
                ingotCount++;
            } else if (stack.getItem() == net.minecraft.init.Items.STICK) {
                // sticks are fine
            } else {
                return; // unknown item, not our recipe
            }
        }

        if (firstIngot != null && ingotCount >= 2) {
            MetalComposition comp = ItemMetalIngot.getComposition(firstIngot);
            NBTTagCompound tag = result.getTagCompound();
            if (tag == null) tag = new NBTTagCompound();
            comp.writeToNBT(tag);
            result.setTagCompound(tag);
        }
    }

    /**
     * Register crafting recipes.
     */
    public static void registerCraftingRecipes() {
        // 2 Metal Ingots -> 2 Metal Ingots (averaged, shapeless)
        GameRegistry.addShapelessRecipe(
            new ResourceLocation("arbitraryalloy", "blend_ingots2"),
            null,
            new ItemStack(ModItems.metalIngot, 2),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot)
        );

        // 3 Metal Ingots -> 3 Metal Ingots (averaged, shapeless)
        GameRegistry.addShapelessRecipe(
            new ResourceLocation("arbitraryalloy", "blend_ingots3"),
            null,
            new ItemStack(ModItems.metalIngot, 3),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot)
        );

        // 4 Metal Ingots -> 4 Metal Ingots (averaged, shapeless)
        GameRegistry.addShapelessRecipe(
            new ResourceLocation("arbitraryalloy", "blend_ingots4"),
            null,
            new ItemStack(ModItems.metalIngot, 4),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot),
            Ingredient.fromItem(ModItems.metalIngot)
        );

        // Register shaped tool recipes
        registerToolRecipe("alloy_sword", ModItems.alloySword,
            " I ", " I ", " S ",
            'I', ModItems.metalIngot, 'S', net.minecraft.init.Items.STICK);
        registerToolRecipe("alloy_pickaxe", ModItems.alloyPickaxe,
            "III", " S ", " S ",
            'I', ModItems.metalIngot, 'S', net.minecraft.init.Items.STICK);
        registerToolRecipe("alloy_axe", ModItems.alloyAxe,
            "II ", "IS ", " S ",
            'I', ModItems.metalIngot, 'S', net.minecraft.init.Items.STICK);
        registerToolRecipe("alloy_shovel", ModItems.alloyShovel,
            " I ", " S ", " S ",
            'I', ModItems.metalIngot, 'S', net.minecraft.init.Items.STICK);
        registerToolRecipe("alloy_hoe", ModItems.alloyHoe,
            "II ", " S ", " S ",
            'I', ModItems.metalIngot, 'S', net.minecraft.init.Items.STICK);
    }

    private static void registerToolRecipe(String name, net.minecraft.item.Item result,
                                            String row1, String row2, String row3,
                                            char ingotKey, Object ingotItem,
                                            char stickKey, Object stickItem) {
        GameRegistry.addShapedRecipe(
            new ResourceLocation("arbitraryalloy", name),
            null,
            new ItemStack(result),
            row1, row2, row3,
            ingotKey, ingotItem,
            stickKey, stickItem
        );
    }
}
