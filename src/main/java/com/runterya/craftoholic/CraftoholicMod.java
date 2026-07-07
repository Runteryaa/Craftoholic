package com.runterya.craftoholic;

import com.runterya.craftoholic.block.ModBlocks;
import com.runterya.craftoholic.block.entity.ModBlockEntities;
import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.inventory.ModMenuTypes;
import com.runterya.craftoholic.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CraftoholicMod implements ModInitializer {
    public static final String MOD_ID = "craftoholic";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Craftoholic Mod (Phase 3: Fermentation Logic & Deep Time)...");
        ModDataComponentTypes.register();
        ModBlocks.register();
        ModBlockEntities.register();
        ModMenuTypes.register();
        ModItems.register();
        LOGGER.info("Craftoholic Phase 3 registered successfully!");
    }
}
