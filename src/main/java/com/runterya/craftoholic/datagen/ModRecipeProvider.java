package com.runterya.craftoholic.datagen;

import com.runterya.craftoholic.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {
    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    public String getName() {
        return "Craftoholic Recipes";
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                // Normal Yeast from Red Mushroom + Sugar
                shapeless(RecipeCategory.MISC, ModItems.YEAST, 1)
                        .requires(Items.RED_MUSHROOM)
                        .requires(Items.SUGAR)
                        .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                        .save(this.output, "craftoholic:yeast_from_red_mushroom");

                // Normal Yeast from Brown Mushroom + Sugar
                shapeless(RecipeCategory.MISC, ModItems.YEAST, 1)
                        .requires(Items.BROWN_MUSHROOM)
                        .requires(Items.SUGAR)
                        .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                        .save(this.output, "craftoholic:yeast_from_brown_mushroom");

                // Nether Yeast from Crimson Fungus + Sugar
                shapeless(RecipeCategory.MISC, ModItems.NETHER_YEAST, 1)
                        .requires(Items.CRIMSON_FUNGUS)
                        .requires(Items.SUGAR)
                        .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                        .save(this.output, "craftoholic:nether_yeast_from_crimson_fungus");

                // Nether Yeast from Warped Fungus + Sugar
                shapeless(RecipeCategory.MISC, ModItems.NETHER_YEAST, 1)
                        .requires(Items.WARPED_FUNGUS)
                        .requires(Items.SUGAR)
                        .unlockedBy(getHasName(Items.SUGAR), has(Items.SUGAR))
                        .save(this.output, "craftoholic:nether_yeast_from_warped_fungus");

                // Airlock from Glass + Water Bottle
                shapeless(RecipeCategory.MISC, ModItems.AIRLOCK, 1)
                        .requires(Items.GLASS)
                        .requires(Items.POTION)
                        .unlockedBy(getHasName(Items.GLASS), has(Items.GLASS))
                        .save(this.output, "craftoholic:airlock");

                // Fermentation Barrel: 7 Oak Planks + 1 Airlock
                shaped(RecipeCategory.DECORATIONS, ModItems.FERMENTATION_BARREL, 1)
                        .pattern("PAP")
                        .pattern("P P")
                        .pattern("PPP")
                        .define('P', Items.OAK_PLANKS)
                        .define('A', ModItems.AIRLOCK)
                        .unlockedBy(getHasName(ModItems.AIRLOCK), has(ModItems.AIRLOCK))
                        .save(this.output, "craftoholic:fermentation_barrel");

                // Aging Barrel: Oak Planks + Oak Slabs
                shaped(RecipeCategory.DECORATIONS, ModItems.AGING_BARREL, 1)
                        .pattern("PSP")
                        .pattern("P P")
                        .pattern("PSP")
                        .define('P', Items.OAK_PLANKS)
                        .define('S', Items.OAK_SLAB)
                        .unlockedBy(getHasName(Items.OAK_PLANKS), has(Items.OAK_PLANKS))
                        .save(this.output, "craftoholic:aging_barrel");

                // Copper Distiller: 8 Copper Ingots around 1 Furnace
                shaped(RecipeCategory.DECORATIONS, ModItems.COPPER_DISTILLER, 1)
                        .pattern("CCC")
                        .pattern("CFC")
                        .pattern("CCC")
                        .define('C', Items.COPPER_INGOT)
                        .define('F', Items.FURNACE)
                        .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                        .save(this.output, "craftoholic:copper_distiller");
            }
        };
    }
}
