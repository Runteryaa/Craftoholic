package com.runterya.craftoholic.client;

import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import net.minecraft.world.item.ItemStack;

public class BeverageColors {
    public static int getColor(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props == null || props.wineType() == null) {
            if (stack.is(com.runterya.craftoholic.item.ModItems.VINEGAR)) return 0xA8E6CF; // Greenish Yellow Vinegar
            if (stack.is(com.runterya.craftoholic.item.ModItems.NETHER_VINEGAR)) return 0x641220; // Nether Vinegar Dark Red
            if (stack.is(com.runterya.craftoholic.item.ModItems.BEER)) return 0xF48C06; // Golden Beer
            if (stack.is(com.runterya.craftoholic.item.ModItems.SPIRIT)) return 0xE0E1DD; // Crystal clear
            if (stack.is(com.runterya.craftoholic.item.ModItems.SPOILED_SLUDGE)) return 0x341A00; // Sludge brownish
            return 0xD90429; // Default wine red
        }
        String type = props.wineType().toLowerCase();
        if (type.contains("glow")) return 0xFF6F00;       // Bright Glowing Orange
        if (type.contains("sweet_berr")) return 0x9D0208; // Deep Ruby Red
        if (type.contains("melon")) return 0x38B000;      // Melon Green
        if (type.contains("chorus")) return 0x7209B7;     // Mystic Purple
        if (type.contains("apple")) return 0xE63946;      // Crimson Apple
        if (type.contains("pumpkin")) return 0xE85D04;    // Pumpkin Orange
        if (type.contains("berr")) return 0x5C0029;       // Berry Purple
        if (type.contains("wheat") || type.contains("lager") || (type.contains("beer") && !type.contains("nether"))) return 0xF48C06; // Golden Beer
        if (type.contains("stout") || (type.contains("nether") && (type.contains("beer") || type.contains("stout")))) return 0x370617; // Dark Mahogany
        if (type.contains("cider")) return 0xFFD166;      // Golden Cider
        if (type.contains("vinegar")) {
            if (type.contains("nether") || props.isNetherBrewed()) return 0x641220; // Nether Vinegar Dark Red
            return 0xA8E6CF;                              // Greenish Yellow Vinegar
        }
        if (type.contains("spirit") || type.contains("pure")) {
            if (type.contains("nether") || props.isNetherBrewed()) return 0xD90429; // Lava Red Spirit
            return 0xE0E1DD; // Crystal clear / platinum
        }
        if (props.isNetherBrewed()) return 0x800000; // Nether default dark red
        return 0xD90429; // Rich wine red default
    }
}
