package com.metallurgy.mod;

import com.metallurgy.mod.block.ModBlocks;
import com.metallurgy.mod.composition.MetalComposition;
import com.metallurgy.mod.item.IAlloyTool;
import com.metallurgy.mod.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.color.IItemColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        registerItemColors();
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        for (Item item : ModItems.getAllItems()) {
            registerItemModel(item);
        }
        for (Block block : ModBlocks.getAllBlocks()) {
            Item item = Item.getItemFromBlock(block);
            if (item != null) {
                registerItemModel(item);
            }
        }
    }

    private static void registerItemModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(
            item, 0,
            new ModelResourceLocation(item.getRegistryName(), "inventory")
        );
    }

    /**
     * Register item color handlers for alloy tools.
     * Tools are tinted based on their composition's dominant metal color.
     */
    private static void registerItemColors() {
        IItemColor alloyColor = new IItemColor() {
            @Override
            public int colorMultiplier(ItemStack stack, int tintIndex) {
                if (tintIndex != 0) return 0xFFFFFF;
                if (stack.getItem() instanceof IAlloyTool && stack.getTagCompound() != null
                    && stack.getTagCompound().hasKey("alloy_composition")) {
                    MetalComposition comp = MetalComposition.readFromNBT(stack.getTagCompound());
                    return comp.getDominantColor();
                }
                return 0xFFFFFF;
            }
        };

        // Register color handler for all alloy tools
        Minecraft.getMinecraft().getItemColors().registerItemColorHandler(
            alloyColor,
            ModItems.alloySword,
            ModItems.alloyPickaxe,
            ModItems.alloyAxe,
            ModItems.alloyShovel,
            ModItems.alloyHoe
        );
    }
}
