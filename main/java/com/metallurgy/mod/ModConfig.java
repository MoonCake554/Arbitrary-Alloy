package com.metallurgy.mod;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

import java.io.File;

public class ModConfig {

    // Carbon settings
    public static double carbonInitialMin = 0.03;
    public static double carbonInitialMax = 0.07;
    public static double carbonReductionMin = 0.20;
    public static double carbonReductionMax = 0.50;

    // Corrosion base rate (chance per 1000 ticks)
    public static double corrosionBaseRate = 1.0;
    public static double corrosionWaterMultiplier = 3.0;
    public static double corrosionRainMultiplier = 2.0;
    public static double corrosionHumidBiomeMultiplier = 1.5;
    public static double corrosionRandomVariance = 0.15;

    // World generation
    public static int oreVeinSizeCopper = 8;
    public static int oreVeinSizeTin = 6;
    public static int oreVeinSizeZinc = 6;
    public static int oreVeinSizeLead = 5;
    public static int oreVeinSizeNickel = 4;
    public static int oreVeinSizeSilver = 3;
    public static int oreVeinSizeAluminum = 7;

    public static int oreCountCopper = 20;
    public static int oreCountTin = 12;
    public static int oreCountZinc = 14;
    public static int oreCountLead = 10;
    public static int oreCountNickel = 6;
    public static int oreCountSilver = 4;
    public static int oreCountAluminum = 18;

    // Tool base stats (multiplied by composition-weighted factors)
    public static int baseDurabilityIron = 250;
    public static int baseDurabilityGold = 32;
    public static float baseSpeedIron = 6.0F;
    public static float baseSpeedGold = 12.0F;
    public static float baseDamageIron = 2.0F;
    public static int baseEnchantabilityIron = 14;
    public static int minimumDurability = 50;

    private static Configuration config;

    public static void loadConfig(FMLPreInitializationEvent event) {
        File configFile = new File(event.getModConfigurationDirectory(), "metallurgy.cfg");
        config = new Configuration(configFile);
        config.load();

        carbonInitialMin = config.get("Carbon", "initialMin", 0.03,
            "Minimum initial carbon fraction when smelting ore", 0.0, 0.2).getDouble();
        carbonInitialMax = config.get("Carbon", "initialMax", 0.07,
            "Maximum initial carbon fraction when smelting ore", 0.0, 0.2).getDouble();
        carbonReductionMin = config.get("Carbon", "reductionMin", 0.20,
            "Minimum carbon reduction fraction on re-smelting", 0.0, 1.0).getDouble();
        carbonReductionMax = config.get("Carbon", "reductionMax", 0.50,
            "Maximum carbon reduction fraction on re-smelting", 0.0, 1.0).getDouble();

        corrosionBaseRate = config.get("Corrosion", "baseRate", 1.0,
            "Base corrosion rate (chance per 1000 ticks)", 0.0, 100.0).getDouble();
        corrosionWaterMultiplier = config.get("Corrosion", "waterMultiplier", 3.0,
            "Corrosion multiplier when in water", 1.0, 20.0).getDouble();
        corrosionRainMultiplier = config.get("Corrosion", "rainMultiplier", 2.0,
            "Corrosion multiplier when in rain", 1.0, 20.0).getDouble();
        corrosionHumidBiomeMultiplier = config.get("Corrosion", "humidBiomeMultiplier", 1.5,
            "Corrosion multiplier in humid biomes (rainfall >= 0.8)", 1.0, 10.0).getDouble();
        corrosionRandomVariance = config.get("Corrosion", "randomVariance", 0.15,
            "Random variance in corrosion rate", 0.0, 0.5).getDouble();

        oreVeinSizeCopper = config.get("OreGen", "copperVeinSize", 8, "Copper ore vein size", 1, 64).getInt();
        oreVeinSizeTin = config.get("OreGen", "tinVeinSize", 6, "Tin ore vein size", 1, 64).getInt();
        oreVeinSizeZinc = config.get("OreGen", "zincVeinSize", 6, "Zinc ore vein size", 1, 64).getInt();
        oreVeinSizeLead = config.get("OreGen", "leadVeinSize", 5, "Lead ore vein size", 1, 64).getInt();
        oreVeinSizeNickel = config.get("OreGen", "nickelVeinSize", 4, "Nickel ore vein size", 1, 64).getInt();
        oreVeinSizeSilver = config.get("OreGen", "silverVeinSize", 3, "Silver ore vein size", 1, 64).getInt();
        oreVeinSizeAluminum = config.get("OreGen", "aluminumVeinSize", 7, "Aluminum ore vein size", 1, 64).getInt();

        oreCountCopper = config.get("OreGen", "copperCount", 20, "Copper ore veins per chunk", 0, 100).getInt();
        oreCountTin = config.get("OreGen", "tinCount", 12, "Tin ore veins per chunk", 0, 100).getInt();
        oreCountZinc = config.get("OreGen", "zincCount", 14, "Zinc ore veins per chunk", 0, 100).getInt();
        oreCountLead = config.get("OreGen", "leadCount", 10, "Lead ore veins per chunk", 0, 100).getInt();
        oreCountNickel = config.get("OreGen", "nickelCount", 6, "Nickel ore veins per chunk", 0, 100).getInt();
        oreCountSilver = config.get("OreGen", "silverCount", 4, "Silver ore veins per chunk", 0, 100).getInt();
        oreCountAluminum = config.get("OreGen", "aluminumCount", 18, "Aluminum ore veins per chunk", 0, 100).getInt();

        baseDurabilityIron = config.get("Tools", "baseDurability", 250, "Base durability (like iron)").getInt();
        baseSpeedIron = (float) config.get("Tools", "baseSpeed", 6.0D, "Base mining speed (like iron)").getDouble();
        baseDamageIron = (float) config.get("Tools", "baseDamage", 2.0D, "Base attack damage (like iron)").getDouble();
        baseEnchantabilityIron = config.get("Tools", "baseEnchantability", 14, "Base enchantability (like iron)").getInt();
        minimumDurability = config.get("Tools", "minimumDurability", 50, "Minimum tool durability").getInt();

        if (config.hasChanged()) {
            config.save();
        }
    }
}
