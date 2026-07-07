package com.runterya.craftoholic.inventory;

import com.runterya.craftoholic.block.entity.CopperDistillerBlockEntity;
import com.runterya.craftoholic.item.BeerItem;
import com.runterya.craftoholic.item.WineItem;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * ScreenHandler / ContainerMenu for the Copper Distiller.
 * Contains 3 slots:
 *   0: Input slot (un-distilled wine or beer)
 *   1: Fuel slot (furnace fuel)
 *   2: Output slot (distilled spirit)
 *
 * ContainerData (6 short-slots):
 *   0,1 : distillProgress (lo, hi) — 32-bit reconstructed
 *   2,3 : maxDistillProgress (lo, hi)
 *   4   : fuelTicks remaining
 *   5   : maxFuelTicks
 */
public class CopperDistillerScreenHandler extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    /** Client-side constructor. */
    public CopperDistillerScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(3), new SimpleContainerData(6));
    }

    /** Server-side constructor. */
    public CopperDistillerScreenHandler(int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.COPPER_DISTILLER_MENU, syncId);
        checkContainerSize(container, 3);
        checkContainerDataCount(data, 6);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        // Slot 0: Input (x: 56, y: 17)
        this.addSlot(new Slot(container, 0, 56, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CopperDistillerBlockEntity.isDistillable(stack);
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/wine");
            }
        });

        // Slot 1: Fuel (x: 56, y: 53)
        this.addSlot(new Slot(container, 1, 56, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CopperDistillerBlockEntity.getFuelValue(stack) > 0;
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/brewing_fuel");
            }
        });

        // Slot 2: Output (x: 116, y: 35)
        this.addSlot(new Slot(container, 2, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false; // Output only
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/wine");
            }
        });

        // Player inventory (3x9)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        // Player hotbar (1x9)
        for (int k = 0; k < 9; k++) {
            this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 142));
        }

        this.addDataSlots(data);
    }

    // --- ContainerData getters (lo+hi 16-bit -> 32-bit) ---

    public int getDistillProgress() {
        return (this.data.get(0) & 0xFFFF) | ((this.data.get(1) & 0xFFFF) << 16);
    }

    public int getMaxDistillProgress() {
        int max = (this.data.get(2) & 0xFFFF) | ((this.data.get(3) & 0xFFFF) << 16);
        return max == 0 ? 400 : max;
    }

    public int getFuelTicks() {
        return this.data.get(4);
    }

    public int getMaxFuelTicks() {
        int max = this.data.get(5);
        return max == 0 ? 1600 : max;
    }

    public boolean isLit() {
        return getFuelTicks() > 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();

            if (index == 2) {
                // Shift-click output -> player inventory
                if (!this.moveItemStackTo(stackInSlot, 3, 39, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stackInSlot, result);
            } else if (index != 0 && index != 1) {
                // Shift-click player inventory/hotbar -> distiller slots
                if (CopperDistillerBlockEntity.isDistillable(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (CopperDistillerBlockEntity.getFuelValue(stackInSlot) > 0) {
                    if (!this.moveItemStackTo(stackInSlot, 1, 2, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 3 && index < 30) {
                    if (!this.moveItemStackTo(stackInSlot, 30, 39, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 30 && index < 39 && !this.moveItemStackTo(stackInSlot, 3, 30, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stackInSlot, 3, 39, false)) {
                return ItemStack.EMPTY;
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stackInSlot.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(player, stackInSlot);
        }
        return result;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
