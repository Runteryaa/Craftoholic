package com.runterya.craftoholic.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
    public static final String MOD_ID = "craftoholic";

    public static final Block FERMENTATION_BARREL = registerBlock("fermentation_barrel",
            FermentationBarrelBlock::new, BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    public static final Block AGING_BARREL = registerBlock("aging_barrel",
            AgingBarrelBlock::new, BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.WOOD).noOcclusion());

    public static final Block COPPER_DISTILLER = registerBlock("copper_distiller",
            CopperDistillerBlock::new, BlockBehaviour.Properties.of().strength(3.0F).sound(SoundType.COPPER).noOcclusion());

    private static Block registerBlock(String name, java.util.function.Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        Identifier id = createId(name);
        net.minecraft.resources.ResourceKey<Block> key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id);
        properties.setId(key);
        Block block = factory.apply(properties);
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    private static Identifier createId(String path) {
        return Identifier.tryParse(MOD_ID + ":" + path);
    }

    public static void register() {
        // Invoking loads static block registrations
    }
}
