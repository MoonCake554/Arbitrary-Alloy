package com.metallurgy.mod.item;

import net.minecraft.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Central registry for all mod items.
 */
public class ModItems {

    private static final List<Item> items = new ArrayList<>();

    public static ItemMetalIngot metalIngot;

    // Tool items
    public static ItemAlloySword alloySword;
    public static ItemAlloyPickaxe alloyPickaxe;
    public static ItemAlloyAxe alloyAxe;
    public static ItemAlloyShovel alloyShovel;
    public static ItemAlloyHoe alloyHoe;

    static {
        metalIngot = register(new ItemMetalIngot());
        alloySword = register(new ItemAlloySword());
        alloyPickaxe = register(new ItemAlloyPickaxe());
        alloyAxe = register(new ItemAlloyAxe());
        alloyShovel = register(new ItemAlloyShovel());
        alloyHoe = register(new ItemAlloyHoe());
    }

    private static <T extends Item> T register(T item) {
        items.add(item);
        return item;
    }

    public static void registerAll(net.minecraftforge.registries.IForgeRegistry<Item> registry) {
        for (Item item : items) {
            registry.register(item);
        }
    }

    public static Item[] getAllItems() {
        return items.toArray(new Item[0]);
    }
}
