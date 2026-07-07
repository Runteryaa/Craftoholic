package com.runterya.craftoholic.compat;

import com.runterya.craftoholic.block.ModBlocks;
import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import com.runterya.craftoholic.item.ModItems;
import com.runterya.craftoholic.item.ModTags;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.plugin.common.displays.DefaultInformationDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CraftoholicREIClientPlugin implements REIClientPlugin {
    public static final CategoryIdentifier<FermentationDisplay> FERMENTATION = CategoryIdentifier.of("craftoholic", "fermenting");
    public static final CategoryIdentifier<DistillationDisplay> DISTILLATION = CategoryIdentifier.of("craftoholic", "distilling");
    public static final CategoryIdentifier<AgingDisplay> AGING = CategoryIdentifier.of("craftoholic", "aging");

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new FermentationCategory());
        registry.add(new DistillationCategory());
        registry.add(new AgingCategory());

        registry.addWorkstations(FERMENTATION, EntryStacks.of(ModItems.FERMENTATION_BARREL));
        registry.addWorkstations(DISTILLATION, EntryStacks.of(ModItems.COPPER_DISTILLER));
        registry.addWorkstations(AGING, EntryStacks.of(ModItems.AGING_BARREL));
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        // --- Fermentation Recipes ---
        // Normal & Nether Yeast Wine (Tag based #craftoholic:fruits)
        registerTagWine(registry, ModTags.FRUITS, ModItems.createWine("Fruit Wine", -1.0f, false), false);
        registerTagWine(registry, ModTags.FRUITS, ModItems.createWine("Nether Fruit Wine", -2.0f, true), true);

        // Beers (Tag based #craftoholic:grains)
        registerTagBeer(registry, ModTags.GRAINS, Items.FERN, ModItems.createBeer("Wheat Beer", -1.0f, false), false);
        registerTagBeer(registry, ModTags.GRAINS, Items.NETHER_SPROUTS, ModItems.createBeer("Nether Stout", -2.0f, true), true);

        // Vinegars & Sludge
        registry.add(new FermentationDisplay(
                List.of(EntryIngredients.of(Items.WATER_BUCKET), EntryIngredients.of(Items.SUGAR), EntryIngredients.of(ModItems.YEAST), EntryIngredients.of(Items.GLASS_BOTTLE)),
                Collections.singletonList(EntryIngredients.of(ModItems.createVinegar("Vinegar", false)))
        ));
        registry.add(new FermentationDisplay(
                List.of(EntryIngredients.of(Items.WATER_BUCKET), EntryIngredients.of(Items.SUGAR), EntryIngredients.of(ModItems.NETHER_YEAST), EntryIngredients.of(Items.GLASS_BOTTLE)),
                Collections.singletonList(EntryIngredients.of(ModItems.createVinegar("Nether Vinegar", true)))
        ));
        registry.add(new FermentationDisplay(
                List.of(EntryIngredients.of(ModItems.createVinegar("Vinegar", false)), EntryIngredients.of(Items.GLASS_BOTTLE)),
                Collections.singletonList(EntryIngredients.of(ModItems.SPOILED_SLUDGE))
        ));
        registry.add(new FermentationDisplay(
                List.of(EntryIngredients.of(ModItems.createVinegar("Nether Vinegar", true)), EntryIngredients.of(Items.GLASS_BOTTLE)),
                Collections.singletonList(EntryIngredients.of(ModItems.SPOILED_SLUDGE))
        ));

        // --- Distillation Recipes ---
        // Normal passes:
        registerDistillation(registry, ModItems.createWine("Wine", -1.0f, false), ModItems.createSpirit("Fruit Spirit", -1.0f, false));
        registerDistillation(registry, ModItems.createBeer("Beer", -1.0f, false), ModItems.createSpirit("Grain Spirit", -1.0f, false));
        registerDistillation(registry, ModItems.createSpirit("Fruit Spirit", -1.0f, false), ModItems.createSpirit("Refined Fruit Spirit", -3.0f, false));
        registerDistillation(registry, ModItems.createSpirit("Grain Spirit", -1.0f, false), ModItems.createSpirit("Refined Grain Spirit", -3.0f, false));
        registerDistillation(registry, ModItems.createSpirit("Refined Spirit", -3.0f, false), ModItems.createSpirit("Pure Neutral Spirit", -4.0f, false));

        // Nether passes:
        registerDistillation(registry, ModItems.createWine("Nether Wine", -2.0f, true), ModItems.createSpirit("Nether Spirit", -2.0f, true));
        registerDistillation(registry, ModItems.createBeer("Nether Stout", -2.0f, true), ModItems.createSpirit("Nether Grain Spirit", -2.0f, true));
        registerDistillation(registry, ModItems.createSpirit("Nether Spirit", -2.0f, true), ModItems.createSpirit("Nether Refined Spirit", -5.0f, true));
        registerDistillation(registry, ModItems.createSpirit("Nether Grain Spirit", -2.0f, true), ModItems.createSpirit("Nether Refined Spirit", -5.0f, true));
        registerDistillation(registry, ModItems.createSpirit("Nether Refined Spirit", -5.0f, true), ModItems.createSpirit("Nether Pure Spirit", -6.0f, true));

        // --- Aging Recipes ---
        registerAging(registry, ModItems.createWine("Wine", -1.0f, false));
        registerAging(registry, ModItems.createBeer("Beer", -1.0f, false));
        registerAging(registry, ModItems.createSpirit("Spirit", -1.0f, false));
    }

    private void registerTagWine(DisplayRegistry registry, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> fruitTag, ItemStack resultStack, boolean nether) {
        List<EntryIngredient> inputs = new ArrayList<>();
        inputs.add(EntryIngredients.of(Items.WATER_BUCKET));
        inputs.add(EntryIngredients.of(Items.SUGAR));
        inputs.add(EntryIngredients.of(nether ? ModItems.NETHER_YEAST : ModItems.YEAST));
        inputs.add(EntryIngredients.ofItemTag(fruitTag));
        inputs.add(EntryIngredients.of(Items.GLASS_BOTTLE));
        registry.add(new FermentationDisplay(inputs, Collections.singletonList(EntryIngredients.of(resultStack))));
    }

    private void registerTagBeer(DisplayRegistry registry, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> grainTag, net.minecraft.world.item.Item hops, ItemStack resultStack, boolean nether) {
        List<EntryIngredient> inputs = new ArrayList<>();
        inputs.add(EntryIngredients.of(Items.WATER_BUCKET));
        inputs.add(EntryIngredients.of(Items.SUGAR));
        inputs.add(EntryIngredients.of(nether ? ModItems.NETHER_YEAST : ModItems.YEAST));
        inputs.add(EntryIngredients.ofItemTag(grainTag));
        inputs.add(EntryIngredients.of(new ItemStack(hops, 8)));
        inputs.add(EntryIngredients.of(Items.GLASS_BOTTLE));
        registry.add(new FermentationDisplay(inputs, Collections.singletonList(EntryIngredients.of(resultStack))));
    }

    private void registerDistillation(DisplayRegistry registry, ItemStack input, ItemStack output) {
        registry.add(new DistillationDisplay(
                Collections.singletonList(EntryIngredients.of(input)),
                Collections.singletonList(EntryIngredients.of(output))
        ));
    }

    private void registerAging(DisplayRegistry registry, ItemStack drink) {
        ItemStack agedDrink = drink.copy();
        WineProperties props = drink.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props != null) {
            agedDrink.set(ModDataComponentTypes.WINE_PROPERTIES, new WineProperties(
                    props.wineType(),
                    props.alcoholContent(),
                    Math.min(5.0f, props.quality() + 0.10f),
                    props.isNetherBrewed(),
                    props.sugarCount(),
                    -1,
                    true,
                    props.distilled()
            ));
        }
        registry.add(new AgingDisplay(
                Collections.singletonList(EntryIngredients.of(drink)),
                Collections.singletonList(EntryIngredients.of(agedDrink))
        ));
    }
}