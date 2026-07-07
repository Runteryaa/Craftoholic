package com.runterya.craftoholic.inventory;

import com.runterya.craftoholic.block.entity.AgingBarrelBlockEntity;
import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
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
 * ScreenHandler / ContainerMenu for the Aging Barrel.
 * Contains exactly 5 wine input slots. No output slot — wines age in-place.
 * If any slot changes, progress resets (handled server-side in block entity).
 *
 * ContainerData (6 short-slots):
 *   0,1 : agingProgress (lo, hi) — 32-bit reconstructed
 *   2,3 : maxAgingProgress (lo, hi)
 *   4   : filled slot count (0-5)
 *   5   : max slots (=5)
 */
public class AgingBarrelScreenHandler extends AbstractContainerMenu {
    public static final int WINE_SLOTS = 5;

    private final Container container;
    private final ContainerData data;

    /** Client-side constructor. */
    public AgingBarrelScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(WINE_SLOTS), new SimpleContainerData(6));
    }

    /** Server-side constructor. */
    public AgingBarrelScreenHandler(int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.AGING_BARREL_MENU, syncId);
        checkContainerSize(container, WINE_SLOTS);
        checkContainerDataCount(data, 6);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        // 5 wine input slots in a centered row (x: 17, 35, 53, 71, 89 — y: 35)
        for (int i = 0; i < WINE_SLOTS; i++) {
            final int slotIdx = i;
            this.addSlot(new Slot(container, i, 17 + i * 18, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return isWineOrBeer(stack) && canAddToSlot(stack, slotIdx);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public int getMaxStackSize(ItemStack stack) {
                    return 1;
                }

                @Override
                public net.minecraft.resources.Identifier getNoItemIcon() {
                    return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/wine");
                }
            });
        }

        // Player inventory (3×9)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        // Player hotbar (1×9)
        for (int k = 0; k < 9; k++) {
            this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 142));
        }

        this.addDataSlots(data);
    }

    /** Returns true for wine, beer, or spirit items that have not started aging yet (age == 0 and not aged). */
    private static boolean isWineOrBeer(ItemStack stack) {
        if (!(stack.getItem() instanceof WineItem) && !(stack.getItem() instanceof BeerItem) && !(stack.getItem() instanceof com.runterya.craftoholic.item.DistilledSpiritItem)) {
            return false;
        }
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props == null || (!props.aged() && props.age() == 0);
    }

    /**
     * Ensures all input slots hold the same item type.
     * A new wine can only be placed if the barrel is empty or the type matches.
     */
    private boolean canAddToSlot(ItemStack incoming, int targetSlotIdx) {
        for (int i = 0; i < WINE_SLOTS; i++) {
            if (i == targetSlotIdx) continue;
            ItemStack existing = this.container.getItem(i);
            if (!existing.isEmpty()) {
                return existing.is(incoming.getItem());
            }
        }
        return true;
    }

    // --- ContainerData getters (lo+hi 16-bit → 32-bit) ---

    public int getAgingProgress() {
        return (this.data.get(0) & 0xFFFF) | ((this.data.get(1) & 0xFFFF) << 16);
    }

    public int getMaxAgingProgress() {
        int max = (this.data.get(2) & 0xFFFF) | ((this.data.get(3) & 0xFFFF) << 16);
        return max == 0 ? 24000 : max;
    }

    public int getFilledSlots() {
        return this.data.get(4);
    }

    public int getMaxSlots() {
        int max = this.data.get(5);
        return max == 0 ? WINE_SLOTS : max;
    }

    public boolean isAging() {
        return getFilledSlots() > 0 && getAgingProgress() > 0;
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

            if (index < WINE_SLOTS) {
                // Shift-click wine slot → player inventory
                if (!this.moveItemStackTo(stackInSlot, WINE_SLOTS, WINE_SLOTS + 36, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Shift-click player inventory/hotbar → wine slots
                if (isWineOrBeer(stackInSlot)) {
                    if (!this.moveItemStackTo(stackInSlot, 0, WINE_SLOTS, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < WINE_SLOTS + 27) {
                    if (!this.moveItemStackTo(stackInSlot, WINE_SLOTS + 27, WINE_SLOTS + 36, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stackInSlot, WINE_SLOTS, WINE_SLOTS + 27, false)) {
                    return ItemStack.EMPTY;
                }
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
