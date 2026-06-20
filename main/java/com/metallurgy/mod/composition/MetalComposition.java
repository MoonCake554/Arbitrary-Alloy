package com.metallurgy.mod.composition;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/**
 * Stores the composition of a metal alloy as a map of metal -> fraction.
 * All fractions should sum to 1.0 (100%). Carbon is treated as a special component.
 */
public class MetalComposition {

    private static final Random RAND = new Random();
    private static final String NBT_KEY = "alloy_composition";

    /**
     * Map of metal to its fraction (0.0 - 1.0). Uses LinkedHashMap for consistent order.
     */
    private Map<EnumMetal, Double> composition;

    public MetalComposition() {
        this.composition = new LinkedHashMap<>();
    }

    public MetalComposition(Map<EnumMetal, Double> composition) {
        this.composition = new LinkedHashMap<>(composition);
    }

    /**
     * Set the fraction of a specific metal.
     */
    public void set(EnumMetal metal, double fraction) {
        composition.put(metal, fraction);
    }

    /**
     * Get the fraction of a specific metal.
     */
    public double get(EnumMetal metal) {
        return composition.getOrDefault(metal, 0.0);
    }

    /**
     * Get all metals and their fractions.
     */
    public Map<EnumMetal, Double> getComposition() {
        return composition;
    }

    /**
     * Get the carbon fraction.
     */
    public double getCarbon() {
        return get(EnumMetal.CARBON);
    }

    /**
     * Check if this composition has carbon.
     */
    public boolean hasCarbon() {
        return getCarbon() > 0.001;
    }

    /**
     * Check if this composition is pure (only one metal, no carbon).
     */
    public boolean isPureMetal() {
        int metalCount = 0;
        for (EnumMetal m : composition.keySet()) {
            if (m.isMetal() && composition.get(m) > 0.001) {
                metalCount++;
            }
        }
        return metalCount == 1 && !hasCarbon();
    }

    /**
     * Normalize all fractions so they sum to 1.0.
     */
    public void normalize() {
        double sum = 0;
        for (double v : composition.values()) {
            sum += v;
        }
        if (sum > 0 && Math.abs(sum - 1.0) > 0.0001) {
            for (EnumMetal m : composition.keySet()) {
                composition.put(m, composition.get(m) / sum);
            }
        }
        // Remove trace amounts
        composition.entrySet().removeIf(e -> e.getValue() < 0.0001);
    }

    /**
     * Create composition from smelting a specific metal ore.
     * Result is ~93-97% metal and ~3-7% carbon, with slight randomness.
     */
    public static MetalComposition fromOre(EnumMetal metal, double carbonMin, double carbonMax) {
        MetalComposition comp = new MetalComposition();
        double carbonFraction = carbonMin + RAND.nextDouble() * (carbonMax - carbonMin);
        comp.set(metal, 1.0 - carbonFraction);
        comp.set(EnumMetal.CARBON, carbonFraction);
        comp.normalize();
        return comp;
    }

    /**
     * Reduce carbon content by re-smelting.
     * Reduces carbon by 20%-50% of current carbon (random), capped at 0.
     */
    public static MetalComposition reduceCarbon(MetalComposition in, double reductionMin, double reductionMax) {
        MetalComposition out = new MetalComposition(new LinkedHashMap<>(in.composition));
        double currentCarbon = out.getCarbon();
        if (currentCarbon <= 0.0001) {
            return out;
        }
        double reductionFactor = reductionMin + RAND.nextDouble() * (reductionMax - reductionMin);
        double newCarbon = Math.max(0, currentCarbon * (1.0 - reductionFactor));
        // If carbon is completely removed, remove it from map
        if (newCarbon < 0.0001) {
            out.composition.remove(EnumMetal.CARBON);
        } else {
            out.set(EnumMetal.CARBON, newCarbon);
        }
        // Redistribute the removed carbon proportionally to metals
        double removed = currentCarbon - newCarbon;
        if (removed > 0.0001) {
            double metalSum = 0;
            for (Map.Entry<EnumMetal, Double> e : out.composition.entrySet()) {
                if (e.getKey().isMetal()) {
                    metalSum += e.getValue();
                }
            }
            if (metalSum > 0) {
                for (Map.Entry<EnumMetal, Double> e : out.composition.entrySet()) {
                    if (e.getKey().isMetal()) {
                        out.composition.put(e.getKey(), e.getValue() + removed * (e.getValue() / metalSum));
                    }
                }
            }
        }
        out.normalize();
        return out;
    }

    /**
     * Average two compositions into one new composition.
     */
    public static MetalComposition average(MetalComposition a, MetalComposition b) {
        MetalComposition result = new MetalComposition();
        // Collect all metals from both
        Map<EnumMetal, Double> temp = new LinkedHashMap<>();
        for (EnumMetal m : a.composition.keySet()) {
            temp.put(m, a.get(m));
        }
        for (EnumMetal m : b.composition.keySet()) {
            temp.merge(m, b.get(m), Double::sum);
        }
        // Average by halving
        for (Map.Entry<EnumMetal, Double> e : temp.entrySet()) {
            result.set(e.getKey(), e.getValue() / 2.0);
        }
        result.normalize();
        return result;
    }

    /**
     * Calculate weighted tool durability.
     * base durability (iron-like) * weighted sum of durability factors.
     */
    public int calculateDurability(int baseDurability, int minimumDurability) {
        double factor = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            factor += e.getValue() * e.getKey().durabilityFactor;
        }
        return Math.max(minimumDurability, (int) (baseDurability * factor));
    }

    /**
     * Calculate weighted mining speed.
     */
    public float calculateSpeed(float baseSpeed) {
        double factor = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            factor += e.getValue() * e.getKey().speedFactor;
        }
        return (float) Math.max(1.0, baseSpeed * factor);
    }

    /**
     * Calculate weighted attack damage bonus (added to base 1.0).
     */
    public float calculateDamage(float baseDamage) {
        double factor = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            factor += e.getValue() * e.getKey().durabilityFactor; // Use durability as damage proxy
        }
        return (float) Math.max(0.5, baseDamage * factor);
    }

    /**
     * Calculate enchantability.
     */
    public int calculateEnchantability(int baseEnchantability) {
        double factor = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            factor += e.getValue() * e.getKey().enchantabilityFactor;
        }
        return Math.max(1, (int) factor);
    }

    /**
     * Calculate weighted corrosion rate.
     */
    public double calculateCorrosionRate() {
        double rate = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            rate += e.getValue() * e.getKey().corrosionFactor;
        }
        return rate;
    }

    /**
     * Create a copy of this composition.
     */
    public MetalComposition copy() {
        return new MetalComposition(new LinkedHashMap<>(this.composition));
    }

    /**
     * Write composition to NBT.
     */
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            NBTTagCompound entry = new NBTTagCompound();
            entry.setString("metal", e.getKey().name());
            entry.setDouble("fraction", e.getValue());
            list.appendTag(entry);
        }
        tag.setTag(NBT_KEY, list);
        return tag;
    }

    /**
     * Write composition to a new NBT tag.
     */
    public NBTTagCompound writeToNBT() {
        return writeToNBT(new NBTTagCompound());
    }

    /**
     * Read composition from NBT.
     */
    public static MetalComposition readFromNBT(NBTTagCompound tag) {
        MetalComposition comp = new MetalComposition();
        if (tag == null || !tag.hasKey(NBT_KEY)) {
            return comp;
        }
        NBTTagList list = tag.getTagList(NBT_KEY, Constants.NBT.TAG_COMPOUND);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound entry = list.getCompoundTagAt(i);
            try {
                EnumMetal metal = EnumMetal.valueOf(entry.getString("metal"));
                double fraction = entry.getDouble("fraction");
                comp.set(metal, fraction);
            } catch (IllegalArgumentException ignored) {
            }
        }
        comp.normalize();
        return comp;
    }

    /**
     * Check if two compositions are effectively equal.
     */
    public boolean equalsComposition(MetalComposition other) {
        if (other == null) return false;
        // Collect all keys
        Map<EnumMetal, Double> all = new LinkedHashMap<>(this.composition);
        for (Map.Entry<EnumMetal, Double> e : other.composition.entrySet()) {
            all.merge(e.getKey(), e.getValue(), (a, b) -> a);
        }
        for (EnumMetal m : all.keySet()) {
            double d1 = this.get(m);
            double d2 = other.get(m);
            if (Math.abs(d1 - d2) > 0.0005) { // Tolerance for floating-point
                return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(String.format("%s:%.1f%%", e.getKey().name(), e.getValue() * 100));
            first = false;
        }
        return sb.toString();
    }

    /**
     * Get a short display string using Chinese metal names.
     */
    public String toShortString() {
        if (composition.isEmpty()) return "\u7A7A"; // 空
        EnumMetal primary = null;
        double maxFrac = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            if (e.getKey().isMetal() && e.getValue() > maxFrac) {
                maxFrac = e.getValue();
                primary = e.getKey();
            }
        }
        StringBuilder sb = new StringBuilder();
        if (primary != null) {
            sb.append(String.format("%s%.0f%%", primary.chineseName, maxFrac * 100));
        }
        double carbon = getCarbon();
        if (carbon > 0.001) {
            sb.append(String.format("\u78B3%.1f%%", carbon * 100));
        }
        return sb.toString();
    }

    /**
     * Get the weighted dominant color of this composition for tool tinting.
     */
    public int getDominantColor() {
        if (composition.isEmpty()) return 0xFFFFFF;
        double r = 0, g = 0, b = 0, total = 0;
        for (Map.Entry<EnumMetal, Double> e : composition.entrySet()) {
            int c = e.getKey().colorHex;
            double w = e.getValue();
            r += ((c >> 16) & 0xFF) * w;
            g += ((c >> 8) & 0xFF) * w;
            b += (c & 0xFF) * w;
            total += w;
        }
        if (total > 0) {
            r /= total; g /= total; b /= total;
        }
        int ir = Math.min(255, Math.max(0, (int) r));
        int ig = Math.min(255, Math.max(0, (int) g));
        int ib = Math.min(255, Math.max(0, (int) b));
        return (ir << 16) | (ig << 8) | ib;
    }
}
