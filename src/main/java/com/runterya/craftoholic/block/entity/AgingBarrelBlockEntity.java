package com.runterya.craftoholic.block.entity;

import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import com.runterya.craftoholic.inventory.AgingBarrelScreenHandler;
import com.runterya.craftoholic.item.BeerItem;
import com.runterya.craftoholic.item.WineItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Aging Barrel BlockEntity – 5 wine/beer input slots only (no output slot).
 *
 * Mechanics:
 * - Accepts up to 5 bottles of the SAME wine/beer type in input slots.
 * - If ANY slot content changes (add/remove), the aging progress resets to 0.
 * - Every 1 in-game day (24,000 ticks), quality is boosted by +0.10 per bottle present
 *   (so filling all 5 = +0.50 per day instead of +0.10), and alcohol is smoothed.
 * - Wines age in-place — no output slot. Players take the aged wines directly.
 *
 * ContainerData layout (6 short-slots, reconstructed as 32-bit pairs):
 *   slots 0,1 : agingProgress (lo, hi) — up to 24,000
 *   slots 2,3 : maxAgingProgress (lo, hi) — always 24,000
 *   slot 4    : filled input slot count (0-5)
 *   slot 5    : max input slots (=5, constant)
 */
public class AgingBarrelBlockEntity extends BlockEntity implements Container, MenuProvider {

    public static final int WINE_SLOTS = 5;
    private static final int TOTAL_SLOTS = WINE_SLOTS; // no output slot

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);

    private int agingProgress = 0;
    private final int maxAgingProgress = 1200; // 60 seconds (1 minute) for responsive gameplay

    // Snapshot of item counts used to detect slot changes and reset progress.
    // Stores [count0, count1, count2, count3, count4] — changes in item or count restart aging.
    private final int[] lastSlotCounts = new int[WINE_SLOTS];
    private final net.minecraft.world.item.Item[] lastSlotItems = new net.minecraft.world.item.Item[WINE_SLOTS];
    private final int[] lastSlotAges = new int[WINE_SLOTS];
    private final boolean[] lastSlotAgedFlags = new boolean[WINE_SLOTS];

    // ContainerData: lo+hi word pairs for agingProgress / maxAgingProgress (both ≤ 32,767 each half)
    private final ContainerData propertyDelegate = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> AgingBarrelBlockEntity.this.agingProgress & 0xFFFF;
                case 1 -> (AgingBarrelBlockEntity.this.agingProgress >> 16) & 0xFFFF;
                case 2 -> AgingBarrelBlockEntity.this.maxAgingProgress & 0xFFFF;
                case 3 -> (AgingBarrelBlockEntity.this.maxAgingProgress >> 16) & 0xFFFF;
                case 4 -> AgingBarrelBlockEntity.this.countFilledInputSlots();
                case 5 -> WINE_SLOTS;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // agingProgress lo+hi are writeable (client sync)
            if (index == 0) {
                AgingBarrelBlockEntity.this.agingProgress =
                        (AgingBarrelBlockEntity.this.agingProgress & 0xFFFF0000) | (value & 0xFFFF);
            } else if (index == 1) {
                AgingBarrelBlockEntity.this.agingProgress =
                        (AgingBarrelBlockEntity.this.agingProgress & 0x0000FFFF) | ((value & 0xFFFF) << 16);
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public AgingBarrelBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.AGING_BARREL, pos, blockState);
    }

    private int countFilledInputSlots() {
        int count = 0;
        for (int i = 0; i < WINE_SLOTS; i++) {
            if (!items.get(i).isEmpty()) count++;
        }
        return count;
    }

    private int countAgeableInputSlots() {
        int count = 0;
        for (int i = 0; i < WINE_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
                if (props == null || (!props.aged() && props.age() < 10)) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Checks whether the slot contents have changed since the last tick snapshot.
     * Returns true if any slot gained, lost, or swapped items.
     */
    private boolean hasSlotContentChanged() {
        for (int i = 0; i < WINE_SLOTS; i++) {
            ItemStack stack = items.get(i);
            net.minecraft.world.item.Item currentItem = stack.isEmpty() ? null : stack.getItem();
            int currentCount = stack.getCount();
            if (currentItem != lastSlotItems[i] || currentCount != lastSlotCounts[i]) {
                return true;
            }
        }
        return false;
    }

    /** Saves the current slot contents to the snapshot. */
    private void snapshotSlots() {
        for (int i = 0; i < WINE_SLOTS; i++) {
            ItemStack stack = items.get(i);
            lastSlotItems[i] = stack.isEmpty() ? null : stack.getItem();
            lastSlotCounts[i] = stack.getCount();
            WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
            lastSlotAges[i] = (stack.isEmpty() || props == null) ? 0 : props.age();
            lastSlotAgedFlags[i] = (stack.isEmpty() || props == null) ? false : props.aged();
        }
    }

    private boolean wasOrIsAfterFirstDay() {
        for (int i = 0; i < WINE_SLOTS; i++) {
            if (lastSlotAges[i] > 0 || lastSlotAgedFlags[i]) return true;
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
                if (props != null && (props.age() > 0 || props.aged())) {
                    return true;
                }
            }
        }
        return false;
    }

    private void lockAllAgingWines() {
        for (int i = 0; i < WINE_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
                if (props != null && !props.aged()) {
                    stack.set(ModDataComponentTypes.WINE_PROPERTIES, new WineProperties(
                            props.wineType(), props.alcoholContent(), props.quality(),
                            props.isNetherBrewed(), props.sugarCount(), props.age(), true, props.distilled()
                    ));
                }
            }
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AgingBarrelBlockEntity entity) {
        if (level.isClientSide()) return;

        // Detect slot changes → reset progress
        if (entity.hasSlotContentChanged()) {
            if (entity.wasOrIsAfterFirstDay()) {
                entity.lockAllAgingWines();
            }
            entity.agingProgress = 0;
            entity.snapshotSlots();
            entity.setChanged();
            return;
        }

        int ageableCount = entity.countAgeableInputSlots();
        if (ageableCount == 0) {
            if (entity.agingProgress > 0) {
                entity.agingProgress = 0;
                entity.setChanged();
            }
            return;
        }

        entity.agingProgress++;

        if (entity.agingProgress >= entity.maxAgingProgress) {
            entity.agingProgress = 0;
            entity.performAgingCycle();
            entity.snapshotSlots(); // re-snapshot after modifying wine data
            entity.setChanged();
        } else if (entity.agingProgress % 20 == 0) {
            entity.setChanged();
        }
    }

    /**
     * Called once per in-game day. Applies quality boost to all loaded wine slots.
     * Quality boost = +0.10 × number of filled slots (more bottles = faster aging).
     * Alcohol content smooths toward 12% for over-strength wines.
     */
    private void performAgingCycle() {
        int ageableCount = countAgeableInputSlots();
        if (ageableCount == 0) return;

        float qualityBoostPerBottle = 0.10f;
        float totalQualityBoost = qualityBoostPerBottle * ageableCount;

        for (int i = 0; i < WINE_SLOTS; i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;

            WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
            if (props == null || props.aged() || props.age() >= 10) continue;

            float newQuality = Math.min(5.0f, props.quality() + totalQualityBoost);
            int newAge = props.age() + 1;
            float newAlcohol = props.alcoholContent();
            if (newAlcohol > 12.0f) {
                newAlcohol = Math.max(12.0f, newAlcohol - 0.2f);
            }

            stack.set(ModDataComponentTypes.WINE_PROPERTIES, new WineProperties(
                    props.wineType(), newAlcohol, newQuality,
                    props.isNetherBrewed(), props.sugarCount(), newAge, newAge >= 10, props.distilled()
            ));
        }
    }

    // --- Persistence ---

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("AgingProgress", this.agingProgress);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.agingProgress = input.getIntOr("AgingProgress", 0);
        snapshotSlots(); // initialize snapshot from loaded data
    }

    // --- Container Implementation ---

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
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
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (!(stack.getItem() instanceof WineItem) && !(stack.getItem() instanceof BeerItem) && !(stack.getItem() instanceof com.runterya.craftoholic.item.DistilledSpiritItem)) {
            return false;
        }
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props != null && (props.aged() || props.age() > 0)) {
            return false;
        }
        for (int i = 0; i < WINE_SLOTS; i++) {
            if (i == slot) continue;
            ItemStack existing = items.get(i);
            if (!existing.isEmpty() && !existing.is(stack.getItem())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    // --- MenuProvider ---

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.craftoholic.aging_barrel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new AgingBarrelScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }
}
