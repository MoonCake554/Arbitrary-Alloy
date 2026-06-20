package com.metallurgy.mod.composition;

import java.util.Locale;

/**
 * Real-world metals commonly used in alloys.
 * Each metal has physical properties that affect tool performance:
 * - durabilityFactor: affects tool max durability (higher = more durable)
 * - speedFactor: affects mining speed (higher = faster)
 * - enchantabilityFactor: affects enchantability
 * - corrosionFactor: affects rust/corrosion rate (higher = rusts faster)
 * - colorHex: distinctive color for the metal
 */
public enum EnumMetal {
    // Metal       Durability  Speed  Enchant  Corrode  Color    Chinese
    COPPER        (1.0,  0.8,  15,  0.5,  0xE67E22, "铜"),
    TIN           (0.7,  1.0,  18,  0.3,  0xBDC3C7, "锡"),
    ZINC          (0.8,  0.7,  12,  0.6,  0x95A5A6, "锌"),
    LEAD          (0.6,  0.3,  8,   0.8,  0x7F8C8D, "铅"),
    NICKEL        (1.2,  0.9,  14,  0.4,  0xB0BEC5, "镍"),
    SILVER        (0.9,  1.1,  22,  0.2,  0xECF0F1, "银"),
    ALUMINUM      (0.5,  1.3,  10,  0.1,  0xD0D3D4, "铝"),
    MANGANESE     (1.1,  0.9,  12,  0.5,  0x90A4AE, "锰"),
    CHROMIUM      (1.5,  0.8,  8,   0.1,  0x78909C, "铬"),
    TITANIUM      (1.4,  0.7,  6,   0.05, 0xB0BEC5, "钛"),
    TUNGSTEN      (2.0,  0.5,  4,   0.05, 0x546E7A, "钨"),
    PLATINUM      (1.3,  0.9,  16,  0.02, 0xE0E0E0, "铂"),
    // Vanilla metals (ores exist in vanilla, smelt into metal ingots with carbon)
    IRON          (1.0,  1.0,  14,  0.7,  0xD8C8B0, "铁"),
    GOLD          (0.3,  1.5,  22,  0.0,  0xFFE55C, "金"),
    // Carbon is special - it reduces durability and speed, massively increases corrosion
    CARBON        (0.0,  0.0,  0,   0.9,  0x2C3E50, "碳");

    /**
     * Multiplier for tool durability. 1.0 = iron-like.
     */
    public final double durabilityFactor;

    /**
     * Multiplier for mining speed. 1.0 = iron-like.
     */
    public final double speedFactor;

    /**
     * Enchantability value (like gold=22, iron=14).
     */
    public final double enchantabilityFactor;

    /**
     * Corrosion rate factor. Higher = rusts faster.
     */
    public final double corrosionFactor;

    /**
     * Representative hex color for display and tool tinting.
     */
    public final int colorHex;

    /**
     * Chinese display name for tooltip composition strings.
     */
    public final String chineseName;

    EnumMetal(double durabilityFactor, double speedFactor, double enchantabilityFactor, double corrosionFactor, int colorHex, String chineseName) {
        this.durabilityFactor = durabilityFactor;
        this.speedFactor = speedFactor;
        this.enchantabilityFactor = enchantabilityFactor;
        this.corrosionFactor = corrosionFactor;
        this.colorHex = colorHex;
        this.chineseName = chineseName;
    }

    /**
     * Get the ore block name for this metal.
     */
    public String getOreName() {
        return "ore_" + this.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Get the ingot-like name for this metal.
     */
    public String getIngotName() {
        return "ingot_" + this.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Returns true if this is a real metal (not carbon).
     */
    public boolean isMetal() {
        return this != CARBON;
    }
}
