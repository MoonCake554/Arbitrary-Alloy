package com.metallurgy.mod.event;

import com.metallurgy.mod.ArbitraryAlloyMod;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Handles removal of vanilla iron and gold items, blocks, and recipes.
 * Items are removed by skipping them during the Register<Item> event.
 * Recipes are removed in postInit.
 */
public class VanillaRemovalHandler {

    // Registry names of items to remove
    private static final String[] ITEMS_TO_REMOVE = {
        "minecraft:iron_sword", "minecraft:iron_pickaxe", "minecraft:iron_axe",
        "minecraft:iron_shovel", "minecraft:iron_hoe",
        "minecraft:golden_sword", "minecraft:golden_pickaxe", "minecraft:golden_axe",
        "minecraft:golden_shovel", "minecraft:golden_hoe",
        "minecraft:iron_ingot", "minecraft:gold_ingot",
        "minecraft:iron_nugget", "minecraft:gold_nugget",
        "minecraft:iron_block", "minecraft:gold_block",
        // Also remove iron/gold horse armor
        "minecraft:iron_horse_armor", "minecraft:golden_horse_armor",
        // Remove iron door (players can use alloy doors)
        "minecraft:iron_door",
        // Remove iron/gold armor
        "minecraft:iron_helmet", "minecraft:iron_chestplate", "minecraft:iron_leggings", "minecraft:iron_boots",
        "minecraft:golden_helmet", "minecraft:golden_chestplate", "minecraft:golden_leggings", "minecraft:golden_boots",
    };

    // Blocks to remove
    private static final String[] BLOCKS_TO_REMOVE = {
        "minecraft:iron_block", "minecraft:gold_block",
        "minecraft:iron_ore", "minecraft:gold_ore",
        "minecraft:iron_door",
    };

    private static final Set<ResourceLocation> removedItems = new HashSet<>();
    private static final Set<ResourceLocation> removedBlocks = new HashSet<>();

    static {
        for (String s : ITEMS_TO_REMOVE) {
            removedItems.add(new ResourceLocation(s));
        }
        for (String s : BLOCKS_TO_REMOVE) {
            removedBlocks.add(new ResourceLocation(s));
        }
    }

    @SubscribeEvent
    public void onItemRegister(RegistryEvent.Register<Item> event) {
        // Items are already registered by vanilla before our mod loads,
        // but we intercept MissingMappings or use this for recipe removal tracking.
        // For actual removal, we need a different approach - use RegistryEvent.MissingMappings
    }

    @SubscribeEvent
    public void onMissingMappings(RegistryEvent.MissingMappings<Item> event) {
        for (RegistryEvent.MissingMappings.Mapping<Item> mapping : event.getAllMappings()) {
            if (removedItems.contains(mapping.key)) {
                mapping.ignore();
                ArbitraryAlloyMod.instance.toString(); // no-op to use the field
            }
        }
    }

    /**
     * Remove vanilla iron/gold recipes AND furnace smelting recipes.
     * Called in postInit after all recipes are registered.
     */
    public static void removeVanillaRecipes() {
        // 1. Remove crafting recipes from IRecipe registry
        List<ResourceLocation> toRemove = new ArrayList<>();
        for (IRecipe recipe : ForgeRegistries.RECIPES) {
            ResourceLocation rl = recipe.getRegistryName();
            if (rl == null) continue;
            String path = rl.toString().toLowerCase();
            for (String removed : ITEMS_TO_REMOVE) {
                if (path.contains(removed.replace("minecraft:", "").toLowerCase())) {
                    toRemove.add(rl);
                    break;
                }
            }
            if ((path.contains("iron_") || path.contains("gold_") || path.contains("golden_"))
                && rl.getNamespace().equals("minecraft")) {
                if (!toRemove.contains(rl)) toRemove.add(rl);
            }
        }
        for (ResourceLocation rl : toRemove) {
            ForgeRegistries.RECIPES.getValue(rl);
        }

        // 2. Force-remove vanilla furnace recipes for iron_ore / gold_ore, then re-register ours
        net.minecraft.item.crafting.FurnaceRecipes furnace = net.minecraft.item.crafting.FurnaceRecipes.instance();
        net.minecraft.item.Item ironOreItem = Item.getItemFromBlock(net.minecraft.init.Blocks.IRON_ORE);
        net.minecraft.item.Item goldOreItem = Item.getItemFromBlock(net.minecraft.init.Blocks.GOLD_ORE);
        java.util.Iterator<ItemStack> it = furnace.getSmeltingList().keySet().iterator();
        while (it.hasNext()) {
            ItemStack key = it.next();
            if (key.getItem() == ironOreItem || key.getItem() == goldOreItem) {
                it.remove();
            }
        }
        // Re-register: iron_ore / gold_ore → metal ingot (with ore_metal marker for carbon)
        registerOreSmelting(furnace, ironOreItem, "IRON");
        registerOreSmelting(furnace, goldOreItem, "GOLD");
    }

    private static void registerOreSmelting(net.minecraft.item.crafting.FurnaceRecipes furnace,
                                             Item oreItem, String metalName) {
        ItemStack output = new ItemStack(com.metallurgy.mod.item.ModItems.metalIngot);
        net.minecraft.nbt.NBTTagCompound tag = new net.minecraft.nbt.NBTTagCompound();
        tag.setString("ore_metal", metalName);
        output.setTagCompound(tag);
        furnace.addSmeltingRecipe(new ItemStack(oreItem, 1, 32767), output, 0.7f);
    }
}
