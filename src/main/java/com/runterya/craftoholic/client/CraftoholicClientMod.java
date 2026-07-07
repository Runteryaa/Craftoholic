package com.runterya.craftoholic.client;

import com.runterya.craftoholic.client.gui.AgingBarrelScreen;
import com.runterya.craftoholic.client.gui.CopperDistillerScreen;
import com.runterya.craftoholic.client.gui.FermentationBarrelScreen;
import com.runterya.craftoholic.inventory.ModMenuTypes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class CraftoholicClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenuTypes.FERMENTATION_BARREL_MENU, FermentationBarrelScreen::new);
        MenuScreens.register(ModMenuTypes.AGING_BARREL_MENU, AgingBarrelScreen::new);
        MenuScreens.register(ModMenuTypes.COPPER_DISTILLER_MENU, CopperDistillerScreen::new);

        net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry.register(java.util.List.of((state) -> {
            int colorIndex = state.getValue(com.runterya.craftoholic.block.FermentationBarrelBlock.COLOR);
            return switch(colorIndex) {
                case 1 -> 0xFF3333; // Apple Red
                case 2 -> 0x8A0303; // Sweet Berry Dark Red
                case 3 -> 0xE0E022; // Glow Berry Yellow-Green
                case 4 -> 0xFF6666; // Melon Pink-Red
                case 5 -> 0x993399; // Chorus Purple
                case 6 -> 0xF48C06; // Golden Beer
                case 7 -> 0x3D2012; // Nether Stout Dark Brown
                default -> 0xD4A017; // Amber default
            };
        }), com.runterya.craftoholic.block.ModBlocks.FERMENTATION_BARREL);
    }
}

