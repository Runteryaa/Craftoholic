package com.runterya.craftoholic.client.gui;

import com.runterya.craftoholic.block.entity.CopperDistillerBlockEntity;
import com.runterya.craftoholic.inventory.CopperDistillerScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Client GUI Screen for the Copper Distiller.
 * Shows input, fuel, and output slots, along with a flame burn meter and a distilling progress arrow.
 *
 * Layout (176x166 standard GUI size):
 *   - Title at top-center
 *   - Slot 0: Input wine/beer (56, 17)
 *   - Slot 1: Fuel (56, 53)
 *   - Slot 2: Output spirit (116, 35)
 *   - Flame meter between input and fuel
 *   - Arrow progress between input and output
 *   - Player inventory below
 */
public class CopperDistillerScreen extends AbstractContainerScreen<CopperDistillerScreenHandler> {

    // Copper / industrial color palette
    private static final int COLOR_BG_OUTER   = 0xFF4A2E18; // dark copper brown
    private static final int COLOR_BG_INNER   = 0xFF7A4E2D; // copper metallic brown
    private static final int COLOR_BG_PANEL   = 0xFF9E6B40; // light copper panel
    private static final int COLOR_SLOT_DARK  = 0xFF2B170B;
    private static final int COLOR_SLOT_LIGHT = 0xFFD49B6A;
    private static final int COLOR_SLOT_MID   = 0xFF693E20;
    private static final int COLOR_PROGRESS   = 0xFFE5A93B; // golden amber flame/spirit
    private static final int COLOR_PROG_BG    = 0xFF2B170B;
    private static final int COLOR_PROG_TRACK = 0xFF523016;
    private static final int COLOR_FLAME      = 0xFFFF6600; // bright orange flame

    public CopperDistillerScreen(CopperDistillerScreenHandler handler, Inventory inventory, Component title) {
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

        // Outer frame - copper border
        extractor.fill(x, y, x + this.imageWidth, y + this.imageHeight, COLOR_BG_OUTER);
        extractor.fill(x + 2, y + 2, x + this.imageWidth - 2, y + this.imageHeight - 2, COLOR_BG_INNER);
        extractor.fill(x + 4, y + 4, x + this.imageWidth - 4, y + this.imageHeight - 4, COLOR_BG_PANEL);

        // Separator line between distiller section and player inventory
        int sepY = y + this.imageHeight - 98;
        extractor.fill(x + 5, sepY, x + this.imageWidth - 5, sepY + 1, COLOR_BG_OUTER);
        extractor.fill(x + 5, sepY + 1, x + this.imageWidth - 5, sepY + 2, COLOR_SLOT_LIGHT);

        // Slot boxes for all slots (3D sunken effect)
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            extractor.fill(sx, sy, sx + 18, sy + 18, COLOR_SLOT_DARK);
            extractor.fill(sx + 1, sy + 1, sx + 18, sy + 18, COLOR_SLOT_LIGHT);
            extractor.fill(sx + 1, sy + 1, sx + 17, sy + 17, COLOR_SLOT_MID);
        }

        // Output slot decorative double border (spirit slot)
        int outX = x + 116 - 2;
        int outY = y + 35 - 2;
        extractor.fill(outX, outY, outX + 20, outY + 20, COLOR_PROGRESS);
        extractor.fill(outX + 1, outY + 1, outX + 19, outY + 19, COLOR_SLOT_DARK);
        extractor.fill(outX + 2, outY + 2, outX + 18, outY + 18, COLOR_SLOT_MID);

        // === Flame Burn Meter (between input slot 0 and fuel slot 1) ===
        int flameX = x + 57;
        int flameY = y + 38;
        int flameW = 14;
        int flameH = 12;
        extractor.fill(flameX, flameY, flameX + flameW, flameY + flameH, COLOR_PROG_BG);
        extractor.fill(flameX + 1, flameY + 1, flameX + flameW - 1, flameY + flameH - 1, COLOR_PROG_TRACK);

        if (this.menu.isLit()) {
            int maxFuel = Math.max(1, this.menu.getMaxFuelTicks());
            int fuel = Math.min(maxFuel, Math.max(0, this.menu.getFuelTicks()));
            int fillHeight = Math.min(flameH - 2, (int)((float)(flameH - 2) * (float) fuel / (float) maxFuel));
            if (fillHeight > 0) {
                extractor.fill(flameX + 1, flameY + flameH - 1 - fillHeight, flameX + flameW - 1, flameY + flameH - 1, COLOR_FLAME);
            }
        }

        // === Distilling Progress Arrow (between input/fuel and output) ===
        int progX = x + 78;
        int progY = y + 35;
        int progW = 32;
        int progH = 16;
        extractor.fill(progX, progY, progX + progW, progY + progH, COLOR_PROG_BG);
        extractor.fill(progX + 1, progY + 1, progX + progW - 1, progY + progH - 1, COLOR_PROG_TRACK);

        int maxProg = Math.max(1, this.menu.getMaxDistillProgress());
        int prog = Math.min(maxProg, Math.max(0, this.menu.getDistillProgress()));
        int fillWidth = Math.min(progW - 2, (int)((float)(progW - 2) * (float) prog / (float) maxProg));
        if (fillWidth > 0) {
            extractor.fill(progX + 1, progY + 1, progX + 1 + fillWidth, progY + progH - 1, COLOR_PROGRESS);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractLabels(extractor, mouseX, mouseY);

        if (this.menu.getDistillProgress() > 0) {
            int percent = (int)((float) this.menu.getDistillProgress() * 100f / (float) Math.max(1, this.menu.getMaxDistillProgress()));
            extractor.text(this.font, percent + "%", 84, 39, 0xFFFFFFFF, false);
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor extractor, int mouseX, int mouseY) {
        super.extractTooltip(extractor, mouseX, mouseY);
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem() && this.menu.slots.indexOf(this.hoveredSlot) < 3) {
            int idx = this.menu.slots.indexOf(this.hoveredSlot);
            Component hint = null;
            switch (idx) {
                case CopperDistillerBlockEntity.INPUT_SLOT  -> hint = Component.literal("§dInput Slot\n§7Put fermented Wine or Beer here to distill into stronger Spirits.");
                case CopperDistillerBlockEntity.FUEL_SLOT   -> hint = Component.literal("§6Fuel Slot\n§7Put Coal, Charcoal, or Wood here to heat the distiller.");
                case CopperDistillerBlockEntity.OUTPUT_SLOT -> hint = Component.literal("§eOutput Slot\n§7Distilled Spirits (high alcohol & quality) will appear here.");
            }
            if (hint != null) {
                extractor.setTooltipForNextFrame(this.font, hint, mouseX, mouseY);
            }
        }
    }
}
