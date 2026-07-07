package com.runterya.craftoholic.compat;

import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializer;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;

import java.util.List;

public class FermentationDisplay extends BasicDisplay {
    public FermentationDisplay(List<EntryIngredient> inputs, List<EntryIngredient> outputs) {
        super(inputs, outputs);
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return CraftoholicREIClientPlugin.FERMENTATION;
    }

    @Override
    public DisplaySerializer<?> getSerializer() {
        return null;
    }
}
