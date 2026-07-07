package com.runterya.craftoholic.client.gui;

import com.runterya.craftoholic.block.entity.FermentationBarrelBlockEntity;
import com.runterya.craftoholic.inventory.FermentationBarrelScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Client GUI Screen for the Fermentation Barrel.
 * Updated for Minecraft 26.1.2: GuiGraphics was replaced by GuiGraphicsExtractor.
 * render/renderBg/renderLabels are now extractRenderState/extractContents/extractLabels.
 */
public class FermentationBarrelScreen extends AbstractContainerScreen<FermentationBarrelScreenHandler> {

    public FermentationBarrelScreen(FermentationBarrelScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;

        // Draw outer window frame and background
        extractor.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        extractor.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, 0xFF8B8B8B);
        extractor.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, 0xFFC6C6C6);

        // Draw 3D sunken slot boxes for all inventory slots
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            extractor.fill(sx, sy, sx + 18, sy + 18, 0xFF373737);
            extractor.fill(sx + 1, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            extractor.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF8B8B8B);
        }

        // 1. Water Level Tank Meter (between bucket slot and fruit/sugar slots)
        int tankX = x + 46;
        int tankY = y + 17;
        int tankWidth = 8;
        int tankHeight = 52;
        extractor.fill(tankX, tankY, tankX + tankWidth, tankY + tankHeight, 0xFF202020);

        int waterLevel = Math.min(4, Math.max(0, this.menu.getWaterLevel()));
        int maxWater = Math.max(1, this.menu.getMaxWaterLevel());
        int waterFillHeight = Math.min(tankHeight, (int) ((float) tankHeight * (float) waterLevel / (float) maxWater));
        if (waterFillHeight > 0) {
            extractor.fill(tankX + 1, tankY + tankHeight - waterFillHeight, tankX + tankWidth - 1, tankY + tankHeight, 0xFF3F76E4);
        }

        // 2. Fermentation Progress Bar (between ingredients and output slot)
        int progX = x + 86;
        int progY = y + 36;
        int progWidth = 30;
        int progHeight = 14;
        extractor.fill(progX, progY, progX + progWidth, progY + progHeight, 0xFF373737);
        extractor.fill(progX + 1, progY + 1, progX + progWidth - 1, progY + progHeight - 1, 0xFF606060);

        int maxProg = Math.max(1, this.menu.getMaxProgress());
        int prog = Math.min(maxProg, Math.max(0, this.menu.getProgress()));
        int fillWidth = Math.min(progWidth - 2, (int) ((float) (progWidth - 2) * (float) prog / (float) maxProg));
        if (fillWidth > 0) {
            extractor.fill(progX + 1, progY + 1, progX + 1 + fillWidth, progY + progHeight - 1, 0xFFB52E31);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractLabels(extractor, mouseX, mouseY);

        // Display fermentation progress percentage (just like in the distiller)
        if (this.menu.getProgress() > 0) {
            int percent = (int) ((float) this.menu.getProgress() * 100.0f / (float) Math.max(1, this.menu.getMaxProgress()));
            extractor.text(this.font, percent + "%", 92, 39, 0xFFFFFFFF, false);
        }

        // Display water level status
        String waterText = "Water: " + this.menu.getWaterLevel() + "/" + this.menu.getMaxWaterLevel();
        extractor.text(this.font, waterText, 8, 62, 0x002288, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.slots.indexOf(this.hoveredSlot) < 7) {
            int idx = this.menu.slots.indexOf(this.hoveredSlot);
            Component hint = null;
            switch (idx) {
                case FermentationBarrelBlockEntity.WATER_SLOT -> hint = Component.literal("§bWater Bucket Slot\n§7Put a Water Bucket here to fill the tank.");
                case FermentationBarrelBlockEntity.FRUIT_SLOT -> hint = Component.literal("§cFruit / Grain Slot\n§7Put Apple, Berries, Melon, Chorus Fruit (for Wine)\n§7or Wheat (for Beer) here.");
                case FermentationBarrelBlockEntity.SUGAR_SLOT -> hint = Component.literal("§eSugar Slot\n§7Put Sugar here to boost alcohol & quality.");
                case FermentationBarrelBlockEntity.YEAST_SLOT -> hint = Component.literal("§6Yeast Slot\n§7Put Yeast or Nether Yeast here.");
                case FermentationBarrelBlockEntity.OUTPUT_SLOT -> hint = Component.literal("§dOutput Slot\n§7Finished Wine or Beer will appear here.");
                case FermentationBarrelBlockEntity.HOPS_SLOT  -> hint = Component.literal("§2Hops Slot (Beer Only!)\n§7Put Fern or Nether Sprouts here.\n§cLeave EMPTY when making Wine!");
                case FermentationBarrelBlockEntity.BOTTLE_SLOT -> hint = Component.literal("§fGlass Bottle Slot\n§7Put empty Glass Bottles here.");
            }
            if (hint != null) {
                extractor.setTooltipForNextFrame(this.font, hint, mouseX, mouseY);
            }
        }
    }
}
