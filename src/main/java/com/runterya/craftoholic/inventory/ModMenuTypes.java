package com.runterya.craftoholic.inventory;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static final String MOD_ID = "craftoholic";

    public static final MenuType<FermentationBarrelScreenHandler> FERMENTATION_BARREL_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.tryParse(MOD_ID + ":fermentation_barrel"),
            new MenuType<>(FermentationBarrelScreenHandler::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public static final MenuType<AgingBarrelScreenHandler> AGING_BARREL_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.tryParse(MOD_ID + ":aging_barrel"),
            new MenuType<>(AgingBarrelScreenHandler::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public static final MenuType<CopperDistillerScreenHandler> COPPER_DISTILLER_MENU = Registry.register(
            BuiltInRegistries.MENU,
            Identifier.tryParse(MOD_ID + ":copper_distiller"),
            new MenuType<>(CopperDistillerScreenHandler::new, FeatureFlags.DEFAULT_FLAGS)
    );

    public static void register() {
        // Loads static registration
    }
}
