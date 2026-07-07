package com.runterya.craftoholic.client.gui;

import com.runterya.craftoholic.inventory.AgingBarrelScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Client GUI Screen for the Aging Barrel.
 *
 * Layout (176×166 standard GUI):
 *  - 5 wine input slots in a centered row at y=35
 *  - Aging progress bar below the slots
 *  - Bottle count indicator (5 dots)
 *  - Player inventory + hotbar at the bottom
 *
 * If any slot is changed by the player, aging progress resets server-side.
 */
public class AgingBarrelScreen extends AbstractContainerScreen<AgingBarrelScreenHandler> {

    // Dark oak barrel color palette
    private static final int COLOR_BG_OUTER   = 0xFF3B2A1A;
    private static final int COLOR_BG_INNER   = 0xFF5C3D2E;
    private static final int COLOR_BG_PANEL   = 0xFF7A5140;
    private static final int COLOR_SLOT_DARK  = 0xFF201008;
    private static final int COLOR_SLOT_LIGHT = 0xFFDDB070;
    private static final int COLOR_SLOT_MID   = 0xFF8B5E3C;
    private static final int COLOR_PROGRESS   = 0xFFD4A017; // golden amber
    private static final int COLOR_PROG_BG    = 0xFF201008;
    private static final int COLOR_PROG_TRACK = 0xFF4A2E1A;
    private static final int COLOR_BOTTLE_ON  = 0xFF6B3A8E; // purple – filled bottle
    private static final int COLOR_BOTTLE_OFF = 0xFF4A2E1A; // dim – empty slot

    // Warning color when progress > 0 but < 10% – subtle yellow pulsing effect via brightness
    private static final int COLOR_RESET_WARN = 0xFFFF8800;

    public AgingBarrelScreen(AgingBarrelScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
        // imageWidth=176, imageHeight=166 are the defaults — no override needed in 26.1.2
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

        // === Background panels ===
        extractor.fill(x, y, x + this.imageWidth, y + this.imageHeight, COLOR_BG_OUTER);
        extractor.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, COLOR_BG_INNER);
        extractor.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, COLOR_BG_PANEL);

        // Separator between barrel and player inventory
        int sepY = y + this.imageHeight - 98;
        extractor.fill(x + 5, sepY, x + this.imageWidth - 5, sepY + 1, COLOR_BG_OUTER);
        extractor.fill(x + 5, sepY + 1, x + this.imageWidth - 5, sepY + 2, COLOR_SLOT_LIGHT);

        // === Slot boxes (3D sunken style with barrel colors) ===
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            extractor.fill(sx, sy, sx + 18, sy + 18, COLOR_SLOT_DARK);
            extractor.fill(sx + 1, sy + 1, sx + 18, sy + 18, COLOR_SLOT_LIGHT);
            extractor.fill(sx + 1, sy + 1, sx + 17, sy + 17, COLOR_SLOT_MID);
        }

        // === Aging Progress Bar ===
        // Positioned below the 5 input slots (y=35+18+5=58)
        int progX = x + 17;
        int progY = y + 58;
        int progWidth = 141; // spans same width as the 5 slots (5×18+rest)
        int progHeight = 10;

        extractor.fill(progX, progY, progX + progWidth, progY + progHeight, COLOR_PROG_BG);
        extractor.fill(progX + 1, progY + 1, progX + progWidth - 1, progY + progHeight - 1, COLOR_PROG_TRACK);

        int maxProg = Math.max(1, this.menu.getMaxAgingProgress());
        int prog = Math.min(maxProg, Math.max(0, this.menu.getAgingProgress()));
        int fillWidth = Math.min(progWidth - 2, (int)((float)(progWidth - 2) * (float) prog / (float) maxProg));
        if (fillWidth > 0) {
            extractor.fill(progX + 1, progY + 1, progX + 1 + fillWidth, progY + progHeight - 1, COLOR_PROGRESS);
        }

        // === Bottle Count Dots ===
        // 5 small squares beneath the progress bar on the right side (avoiding "Inventory" text on left)
        int filled = Math.min(5, Math.max(0, this.menu.getFilledSlots()));
        int dotSize = 8;
        int dotSpacing = 12;
        int dotBaseX = x + 110;
        int dotBaseY = y + 72;
        for (int i = 0; i < 5; i++) {
            int dotX = dotBaseX + i * dotSpacing;
            int color = (i < filled) ? COLOR_BOTTLE_ON : COLOR_BOTTLE_OFF;
            extractor.fill(dotX, dotBaseY, dotX + dotSize, dotBaseY + dotSize, COLOR_SLOT_DARK);
            extractor.fill(dotX + 1, dotBaseY + 1, dotX + dotSize - 1, dotBaseY + dotSize - 1, color);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractLabels(extractor, mouseX, mouseY);

        // Display aging progress percentage (just like in the distiller, hidden when not progressing)
        if (this.menu.getAgingProgress() > 0) {
            int maxProg = Math.max(1, this.menu.getMaxAgingProgress());
            int prog = this.menu.getAgingProgress();
            int percent = (int)((float) prog * 100f / (float) maxProg);
            extractor.text(this.font, percent + "%", 80, 59, 0xFFFFFFFF, false);
        }

        // Blend bonus hint when 2+ bottles loaded (positioned at top right away from Inventory text)
        int filled = this.menu.getFilledSlots();
        if (filled >= 2) {
            extractor.text(this.font, "+" + filled + "x speed bonus", 110, 24, 0xFFD700, false);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.slots.indexOf(this.hoveredSlot) < 5) {
            Component hint = Component.literal("§dWine Aging Slot\n§7Put Wine or Beer bottles here to age.\n§eTip: More bottles = faster quality gain!");
            extractor.setTooltipForNextFrame(this.font, hint, mouseX, mouseY);
        }
    }
}
