package com.metallurgy.mod.block;

import com.metallurgy.mod.composition.EnumMetal;
import net.minecraft.block.Block;
import net.minecraftforge.registries.IForgeRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central registry for all mod blocks.
 */
public class ModBlocks {

    private static final List<Block> blocks = new ArrayList<>();
    private static final Map<Block, String> chineseNames = new HashMap<>();

    // Ore blocks - one per metal (excluding CARBON, which isn't mined)
    public static BlockOreMetal oreCopper;
    public static BlockOreMetal oreTin;
    public static BlockOreMetal oreZinc;
    public static BlockOreMetal oreLead;
    public static BlockOreMetal oreNickel;
    public static BlockOreMetal oreSilver;
    public static BlockOreMetal oreAluminum;
    public static BlockOreMetal oreManganese;
    public static BlockOreMetal oreChromium;
    public static BlockOreMetal oreTitanium;
    public static BlockOreMetal oreTungsten;
    public static BlockOreMetal orePlatinum;

    static {
        // Common metals
        oreCopper    = register("copper",    1, 3.0F, 5.0F, "\u94DC\u77FF\u77F3");
        oreTin       = register("tin",       1, 3.0F, 5.0F, "\u9521\u77FF\u77F3");
        oreZinc      = register("zinc",      1, 3.0F, 5.0F, "\u950C\u77FF\u77F3");
        oreLead      = register("lead",      1, 3.0F, 5.0F, "\u94C5\u77FF\u77F3");
        oreAluminum  = register("aluminum",  1, 3.0F, 5.0F, "\u94DD\u77FF\u77F3");
        oreManganese = register("manganese", 1, 3.0F, 5.0F, "\u9530\u77FF\u77F3");

        // Semi-rare metals
        oreNickel    = register("nickel",    2, 4.0F, 6.0F, "\u954D\u77FF\u77F3");
        oreSilver    = register("silver",    2, 4.0F, 6.0F, "\u94F6\u77FF\u77F3");
        oreChromium  = register("chromium",  2, 4.0F, 6.0F, "\u94EC\u77FF\u77F3");

        // Rare metals
        oreTitanium  = register("titanium",  3, 6.0F, 10.0F, "\u949B\u77FF\u77F3");
        oreTungsten  = register("tungsten",  3, 6.0F, 10.0F, "\u94A8\u77FF\u77F3");
        orePlatinum  = register("platinum",  3, 6.0F, 10.0F, "\u94C2\u77FF\u77F3");
    }

    private static BlockOreMetal register(String name, int harvestLevel, float hardness, float resistance) {
        return register(name, harvestLevel, hardness, resistance, name + " Ore");
    }

    private static BlockOreMetal register(String name, int harvestLevel, float hardness, float resistance, String chineseName) {
        BlockOreMetal block = new BlockOreMetal(name, harvestLevel, hardness, resistance);
        blocks.add(block);
        chineseNames.put(block, chineseName);
        return block;
    }

    public static String getChineseName(Block block) {
        return chineseNames.get(block);
    }

    public static void registerAll(IForgeRegistry<Block> registry) {
        for (Block block : blocks) {
            registry.register(block);
        }
    }

    public static Block[] getAllBlocks() {
        return blocks.toArray(new Block[0]);
    }
}
