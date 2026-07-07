package com.runterya.craftoholic.datagen;

import com.runterya.craftoholic.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class ModEnglishLangProvider extends FabricLanguageProvider {
    public ModEnglishLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder translationBuilder) {
        // Creative Tab
        translationBuilder.add("itemGroup.craftoholic.general", "Craftoholic");

        // Items & Blocks
        translationBuilder.add(ModItems.YEAST, "Yeast");
        translationBuilder.add(ModItems.NETHER_YEAST, "Nether Yeast");
        translationBuilder.add(ModItems.AIRLOCK, "Airlock");
        translationBuilder.add(ModItems.FERMENTATION_BARREL, "Fermentation Barrel");
        translationBuilder.add(ModItems.AGING_BARREL, "Aging Barrel");
        translationBuilder.add(ModItems.COPPER_DISTILLER, "Copper Distiller");

        // Blocks
        translationBuilder.add("block.craftoholic.fermentation_barrel", "Fermentation Barrel");
        translationBuilder.add("block.craftoholic.aging_barrel", "Aging Barrel");
        translationBuilder.add("block.craftoholic.copper_distiller", "Copper Distiller");
        translationBuilder.add("block.craftoholic.wine_cauldron", "Wine Cauldron");

        // Wine Items & Spirits
        translationBuilder.add(ModItems.APPLE_WINE, "Apple Wine");
        translationBuilder.add(ModItems.SWEET_BERRY_WINE, "Sweet Berry Wine");
        translationBuilder.add(ModItems.GLOW_BERRY_WINE, "Glow Berry Wine");
        translationBuilder.add(ModItems.MELON_WINE, "Melon Wine");
        translationBuilder.add(ModItems.CHORUS_WINE, "Chorus Fruit Wine");
        translationBuilder.add(ModItems.VINEGAR, "Vinegar");
        translationBuilder.add(ModItems.NETHER_VINEGAR, "Nether Vinegar");
        translationBuilder.add(ModItems.SPOILED_SLUDGE, "Spoiled Sludge");
        translationBuilder.add(ModItems.WHEAT_BEER, "Wheat Beer");
        translationBuilder.add(ModItems.NETHER_STOUT, "Nether Stout");
        translationBuilder.add(ModItems.FRUIT_SPIRIT, "Fruit Spirit");
        translationBuilder.add(ModItems.NETHER_SPIRIT, "Nether Spirit");

        // Tooltip strings
        translationBuilder.add("tooltip.craftoholic.low_tolerance", "Low alcohol tolerance");
        translationBuilder.add("tooltip.craftoholic.high_tolerance", "High alcohol tolerance");
        translationBuilder.add("tooltip.craftoholic.wine_type", "Type: %s");
        translationBuilder.add("tooltip.craftoholic.beer_type", "Type: %s");
        translationBuilder.add("tooltip.craftoholic.spirit_type", "Spirit: %s");
        translationBuilder.add("tooltip.craftoholic.fruit_source", "Fruit: %s");
        translationBuilder.add("tooltip.craftoholic.alcohol", "Alcohol: %.1f%%");
        translationBuilder.add("tooltip.craftoholic.alcohol_percentage", "Alcohol: %s");
        translationBuilder.add("tooltip.craftoholic.quality", "Quality: %s");
        translationBuilder.add("tooltip.craftoholic.age", "Aged %d day(s)");
        translationBuilder.add("tooltip.craftoholic.age_days", "Aged %d day(s)");
        translationBuilder.add("tooltip.craftoholic.age_young", "Maturity: Young");
        translationBuilder.add("tooltip.craftoholic.age_fine", "Maturity: Fine (Aged)");
        translationBuilder.add("tooltip.craftoholic.age_vintage", "Maturity: Vintage");
        translationBuilder.add("tooltip.craftoholic.body_heavy", "Body: Heavy");
        translationBuilder.add("tooltip.craftoholic.body_foamy", "Foamy & Refreshing");
        translationBuilder.add("tooltip.craftoholic.body_medium", "Body: Medium");
        translationBuilder.add("tooltip.craftoholic.nether_brewed", "Nether Brewed");
        translationBuilder.add("tooltip.craftoholic.nether_infused", "✦ Nether Brewed");
        translationBuilder.add("tooltip.craftoholic.distilled", "Distilled Spirit");
        translationBuilder.add("tooltip.craftoholic.potency_volatile", "⚠️ Volatile Brew");
        translationBuilder.add("tooltip.craftoholic.potency_high", "Potency: High");
        translationBuilder.add("tooltip.craftoholic.potency_moderate", "Potency: Moderate");
        translationBuilder.add("tooltip.craftoholic.potency_low", "Potency: Low");
        translationBuilder.add("tooltip.craftoholic.vinegar", "Smells incredibly sour...");
        translationBuilder.add("tooltip.craftoholic.nether_vinegar", "✦ Highly acidic Nether Vinegar!");
        translationBuilder.add("tooltip.craftoholic.spoiled_sludge", "A volatile brewing disaster.");

        // GUI strings
        translationBuilder.add("gui.craftoholic.fermenting", "Fermenting...");
        translationBuilder.add("gui.craftoholic.not_fermenting", "Idle");
        translationBuilder.add("gui.craftoholic.aging", "Aging...");
        translationBuilder.add("gui.craftoholic.not_aging", "Empty");
        translationBuilder.add("gui.craftoholic.water", "Water");
        translationBuilder.add("gui.craftoholic.blend_bonus", "+Blend Bonus");
    }
}
