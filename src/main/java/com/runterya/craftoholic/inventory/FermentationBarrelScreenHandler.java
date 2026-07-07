package com.runterya.craftoholic.inventory;

import com.runterya.craftoholic.block.entity.FermentationBarrelBlockEntity;
import com.runterya.craftoholic.item.ModItems;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * ScreenHandler / ContainerMenu for the Fermentation Barrel.
 */
public class FermentationBarrelScreenHandler extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public FermentationBarrelScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(7), new SimpleContainerData(6));
    }

    public FermentationBarrelScreenHandler(int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenuTypes.FERMENTATION_BARREL_MENU, syncId);
        checkContainerSize(container, 7);
        checkContainerDataCount(data, 6);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        // Slot 0: Water Bucket Slot
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.WATER_SLOT, 26, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.WATER_BUCKET);
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/water");
            }
        });

        // Slot 1: Fruit/Grain Slot
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.FRUIT_SLOT, 62, 17) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.APPLE) || stack.is(Items.SWEET_BERRIES) || 
                       stack.is(Items.GLOW_BERRIES) || stack.is(Items.MELON_SLICE) || 
                       stack.is(Items.CHORUS_FRUIT) || stack.is(Items.WHEAT);
            }

            @Override
            public int getMaxStackSize() { return 8; }

            @Override
            public int getMaxStackSize(ItemStack stack) { return 8; }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/fruit");
            }
        });

        // Slot 2: Sugar Slot
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.SUGAR_SLOT, 62, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.SUGAR);
            }

            @Override
            public int getMaxStackSize() { return 8; }

            @Override
            public int getMaxStackSize(ItemStack stack) { return 8; }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/sugar");
            }
        });

        // Slot 3: Yeast Slot
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.YEAST_SLOT, 62, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.YEAST) || stack.is(ModItems.NETHER_YEAST);
            }

            @Override
            public int getMaxStackSize() { return 8; }

            @Override
            public int getMaxStackSize(ItemStack stack) { return 8; }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/yeast");
            }
        });

        // Slot 4: Output Wine/Beer Slot
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.OUTPUT_SLOT, 122, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/wine");
            }
        });

        // Slot 5: Hops/Modifier Slot (Fern, Nether Sprouts, Twisting/Weeping Vines)
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.HOPS_SLOT, 80, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.FERN) || stack.is(Items.LARGE_FERN) || 
                       stack.is(Items.NETHER_SPROUTS) || stack.is(Items.TWISTING_VINES) || stack.is(Items.WEEPING_VINES);
            }

            @Override
            public int getMaxStackSize() { return 8; }

            @Override
            public int getMaxStackSize(ItemStack stack) { return 8; }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.fromNamespaceAndPath("craftoholic", "container/slot/hops");
            }
        });

        // Slot 6: Empty Glass Bottle Slot (under the water slot)
        this.addSlot(new Slot(container, FermentationBarrelBlockEntity.BOTTLE_SLOT, 26, 53) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.GLASS_BOTTLE);
            }

            @Override
            public net.minecraft.resources.Identifier getNoItemIcon() {
                return net.minecraft.resources.Identifier.withDefaultNamespace("container/slot/potion");
            }
        });

        // Player Inventory (3x9)
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(playerInventory, k, 8 + k * 18, 142));
        }

        this.addDataSlots(data);
    }

    // Reconstruct 32-bit progress from lo-word (slot 0) and hi-word (slot 1)
    public int getProgress() {
        return (this.data.get(0) & 0xFFFF) | ((this.data.get(1) & 0xFFFF) << 16);
    }

    // Reconstruct 32-bit maxProgress from lo-word (slot 2) and hi-word (slot 3)
    public int getMaxProgress() {
        int max = (this.data.get(2) & 0xFFFF) | ((this.data.get(3) & 0xFFFF) << 16);
        return max == 0 ? 240000 : max;
    }

    public int getWaterLevel() {
        return this.data.get(4);
    }

    public int getMaxWaterLevel() {
        int max = this.data.get(5);
        return max == 0 ? 4 : max;
    }

    public boolean isFermenting() {
        return getProgress() > 0;
    }

    public int getSecondsLeft() {
        return Math.max(0, (getMaxProgress() - getProgress()) / 20);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            itemStack = stackInSlot.copy();

            if (index == FermentationBarrelBlockEntity.OUTPUT_SLOT) {
                if (!this.moveItemStackTo(stackInSlot, 7, 43, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stackInSlot, itemStack);
            } else if (index >= 7) {
                if (stackInSlot.is(Items.WATER_BUCKET)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.WATER_SLOT, FermentationBarrelBlockEntity.WATER_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Items.GLASS_BOTTLE)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.BOTTLE_SLOT, FermentationBarrelBlockEntity.BOTTLE_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Items.SUGAR)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.SUGAR_SLOT, FermentationBarrelBlockEntity.SUGAR_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(ModItems.YEAST) || stackInSlot.is(ModItems.NETHER_YEAST)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.YEAST_SLOT, FermentationBarrelBlockEntity.YEAST_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Items.APPLE) || stackInSlot.is(Items.SWEET_BERRIES) || stackInSlot.is(Items.GLOW_BERRIES) || stackInSlot.is(Items.MELON_SLICE) || stackInSlot.is(Items.CHORUS_FRUIT) || stackInSlot.is(Items.WHEAT)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.FRUIT_SLOT, FermentationBarrelBlockEntity.FRUIT_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (stackInSlot.is(Items.FERN) || stackInSlot.is(Items.LARGE_FERN) || stackInSlot.is(Items.NETHER_SPROUTS) || stackInSlot.is(Items.TWISTING_VINES) || stackInSlot.is(Items.WEEPING_VINES)) {
                    if (!this.moveItemStackTo(stackInSlot, FermentationBarrelBlockEntity.HOPS_SLOT, FermentationBarrelBlockEntity.HOPS_SLOT + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 34) {
                    if (!this.moveItemStackTo(stackInSlot, 34, 43, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index < 43 && !this.moveItemStackTo(stackInSlot, 7, 34, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(stackInSlot, 7, 43, false)) {
                return ItemStack.EMPTY;
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stackInSlot.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stackInSlot);
        }
        return itemStack;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
