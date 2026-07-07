package com.runterya.craftoholic.datagen;

import com.runterya.craftoholic.block.ModBlocks;
import com.runterya.craftoholic.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
        // All blocks (fermentation_barrel, aging_barrel, copper_distiller) have custom blockstates and models
        // manually defined in src/main/resources/assets/craftoholic/blockstates/ and models/block/.
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        // All items (beverages, yeast, airlock, barrels, distiller) have custom models manually defined
        // in src/main/resources/assets/craftoholic/models/item/.
    }
}
