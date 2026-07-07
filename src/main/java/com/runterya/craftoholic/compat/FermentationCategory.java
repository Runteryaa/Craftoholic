package com.runterya.craftoholic.compat;

import com.runterya.craftoholic.block.ModBlocks;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class FermentationCategory implements DisplayCategory<FermentationDisplay> {
    @Override
    public CategoryIdentifier<? extends FermentationDisplay> getCategoryIdentifier() {
        return CraftoholicREIClientPlugin.FERMENTATION;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.craftoholic.fermentation_barrel");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ModBlocks.FERMENTATION_BARREL.asItem());
    }

    @Override
    public List<Widget> setupDisplay(FermentationDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));

        Point startPoint = new Point(bounds.getCenterX() - 60, bounds.getCenterY() - 18);

        List<EntryIngredient> inputs = display.getInputEntries();
        List<EntryIngredient> outputs = display.getOutputEntries();

        // Water slot
        if (inputs.size() > 0) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x, startPoint.y)).entries(inputs.get(0)).markInput());
        }
        // Sugar slot
        if (inputs.size() > 1) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 20, startPoint.y)).entries(inputs.get(1)).markInput());
        }
        // Yeast slot
        if (inputs.size() > 2) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x, startPoint.y + 20)).entries(inputs.get(2)).markInput());
        }
        if (inputs.size() == 4) {
            // Vinegar: index 3 is Glass Bottle
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 40, startPoint.y + 10)).entries(inputs.get(3)).markInput());
        } else if (inputs.size() == 5) {
            // Wine: index 3 is Fruit, index 4 is Glass Bottle
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 20, startPoint.y + 20)).entries(inputs.get(3)).markInput());
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 40, startPoint.y + 10)).entries(inputs.get(4)).markInput());
        } else if (inputs.size() >= 6) {
            // Beer: index 3 is Grain, index 4 is Hops, index 5 is Glass Bottle
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 20, startPoint.y + 20)).entries(inputs.get(3)).markInput());
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 40, startPoint.y)).entries(inputs.get(4)).markInput());
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 40, startPoint.y + 20)).entries(inputs.get(5)).markInput());
        }

        // Arrow
        widgets.add(Widgets.createArrow(new Point(startPoint.x + 65, startPoint.y + 10)));

        // Output slot
        if (!outputs.isEmpty()) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 98, startPoint.y + 10)).entries(outputs.get(0)).markOutput());
        }

        widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), startPoint.y + 42),
                Component.literal("§8ℹ Sugar/Fruit count affects ABV & Quality")).noShadow());

        return widgets;
    }
}
