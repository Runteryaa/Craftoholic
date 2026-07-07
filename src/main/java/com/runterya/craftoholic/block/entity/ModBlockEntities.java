package com.runterya.craftoholic.block.entity;

import com.runterya.craftoholic.block.ModBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static final String MOD_ID = "craftoholic";

    public static final BlockEntityType<FermentationBarrelBlockEntity> FERMENTATION_BARREL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.tryParse(MOD_ID + ":fermentation_barrel"),
            FabricBlockEntityTypeBuilder.create(FermentationBarrelBlockEntity::new, ModBlocks.FERMENTATION_BARREL).build()
    );

    public static final BlockEntityType<AgingBarrelBlockEntity> AGING_BARREL = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.tryParse(MOD_ID + ":aging_barrel"),
            FabricBlockEntityTypeBuilder.create(AgingBarrelBlockEntity::new, ModBlocks.AGING_BARREL).build()
    );

    public static final BlockEntityType<CopperDistillerBlockEntity> COPPER_DISTILLER = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            Identifier.tryParse(MOD_ID + ":copper_distiller"),
            FabricBlockEntityTypeBuilder.create(CopperDistillerBlockEntity::new, ModBlocks.COPPER_DISTILLER).build()
    );

    public static void register() {
        // Loads static registration
    }
}
