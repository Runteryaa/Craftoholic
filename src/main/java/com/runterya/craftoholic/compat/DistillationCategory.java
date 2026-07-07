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

public class DistillationCategory implements DisplayCategory<DistillationDisplay> {
    @Override
    public CategoryIdentifier<? extends DistillationDisplay> getCategoryIdentifier() {
        return CraftoholicREIClientPlugin.DISTILLATION;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.craftoholic.copper_distiller");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ModBlocks.COPPER_DISTILLER.asItem());
    }

    @Override
    public List<Widget> setupDisplay(DistillationDisplay display, Rectangle bounds) {
        List<Widget> widgets = new ArrayList<>();
        widgets.add(Widgets.createRecipeBase(bounds));

        Point startPoint = new Point(bounds.getCenterX() - 40, bounds.getCenterY() - 10);

        List<EntryIngredient> inputs = display.getInputEntries();
        List<EntryIngredient> outputs = display.getOutputEntries();

        if (!inputs.isEmpty()) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x, startPoint.y)).entries(inputs.get(0)).markInput());
        }

        widgets.add(Widgets.createArrow(new Point(startPoint.x + 30, startPoint.y)));

        if (!outputs.isEmpty()) {
            widgets.add(Widgets.createSlot(new Point(startPoint.x + 65, startPoint.y)).entries(outputs.get(0)).markOutput());
        }

        widgets.add(Widgets.createLabel(new Point(bounds.getCenterX(), startPoint.y + 28),
                Component.literal("§8ℹ Spirit quality depends on base brew")).noShadow());

        return widgets;
    }
}
