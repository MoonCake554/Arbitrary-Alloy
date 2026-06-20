package com.metallurgy.mod;

import com.metallurgy.mod.block.ItemBlockOre;
import com.metallurgy.mod.block.ModBlocks;
import com.metallurgy.mod.event.CorrosionHandler;
import com.metallurgy.mod.event.CraftingHandler;
import com.metallurgy.mod.event.SmeltingHandler;
import com.metallurgy.mod.event.TooltipHandler;
import com.metallurgy.mod.event.VanillaRemovalHandler;
import com.metallurgy.mod.item.ModItems;
import com.metallurgy.mod.world.WorldGenOres;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = ArbitraryAlloyMod.MODID, name = ArbitraryAlloyMod.NAME, version = ArbitraryAlloyMod.VERSION)
public class ArbitraryAlloyMod {

    public static final String MODID = "arbitraryalloy";
    public static final String NAME = "Arbitrary Alloy";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static ArbitraryAlloyMod instance;

    @SidedProxy(clientSide = "com.metallurgy.mod.ClientProxy", serverSide = "com.metallurgy.mod.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
        ModConfig.loadConfig(event);
        MinecraftForge.EVENT_BUS.register(new VanillaRemovalHandler());
        MinecraftForge.EVENT_BUS.register(new SmeltingHandler());
        MinecraftForge.EVENT_BUS.register(new CraftingHandler());
        MinecraftForge.EVENT_BUS.register(new CorrosionHandler());
        MinecraftForge.EVENT_BUS.register(new TooltipHandler());
        GameRegistry.registerWorldGenerator(new WorldGenOres(), 10);
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        // Register furnace smelting recipes and crafting recipes (after items & blocks are registered)
        SmeltingHandler.registerSmeltingRecipes();
        CraftingHandler.registerCraftingRecipes();
    }

    @EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
        VanillaRemovalHandler.removeVanillaRecipes();
    }

    @Mod.EventBusSubscriber(modid = MODID)
    public static class RegistryEvents {

        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            ModItems.registerAll(event.getRegistry());
            // Register ItemBlockOre for ore blocks (hardcoded Chinese names, registryName is set by constructor)
            for (Block block : ModBlocks.getAllBlocks()) {
                event.getRegistry().register(new ItemBlockOre(block, ModBlocks.getChineseName(block)));
            }
        }

        @SubscribeEvent
        public static void registerBlocks(RegistryEvent.Register<Block> event) {
            ModBlocks.registerAll(event.getRegistry());
        }
    }
}
