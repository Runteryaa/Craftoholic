package com.runterya.craftoholic.block.entity;

import com.runterya.craftoholic.block.CopperDistillerBlock;
import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import com.runterya.craftoholic.inventory.CopperDistillerScreenHandler;
import com.runterya.craftoholic.item.BeerItem;
import com.runterya.craftoholic.item.DistilledSpiritItem;
import com.runterya.craftoholic.item.ModItems;
import com.runterya.craftoholic.item.WineItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.core.Direction;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Copper Distiller BlockEntity.
 *
 * Slot layout:
 *   0 : Wine/Beer input slot
 *   1 : Fuel slot (coal, wood, etc.)
 *   2 : Output slot (distilled spirit)
 *
 * Mechanics:
 *   - Fuel is consumed to heat the distiller (like a furnace). 1 coal = 1600 ticks.
 *   - While lit (fuelTicks > 0), distillProgress increments every tick.
 *   - After DISTILL_TIME (400 ticks = 20s), the input is consumed and output is produced.
 *   - Output spirit gets: alcohol × 2.2 (capped at 60%), quality + 0.5, distilled=true.
 *   - Wines with distilled=true cannot be inserted into the input slot.
 *   - The block's LIT state syncs with whether the distiller is actively burning.
 *
 * ContainerData (6 short-slots):
 *   0,1 : distillProgress (lo, hi)
 *   2,3 : distillMax (lo, hi) — always 400, but synced for flexibility
 *   4   : fuelTicks remaining (0–1600, fits in 16 bits)
 *   5   : maxFuelTicks (1600)
 */
public class CopperDistillerBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int INPUT_SLOT  = 0;
    public static final int FUEL_SLOT   = 1;
    public static final int OUTPUT_SLOT = 2;
    private static final int TOTAL_SLOTS = 3;

    public static final int DISTILL_TIME = 400;    // ticks per bottle
    public static final int COAL_FUEL    = 1600;   // ticks from one coal

    private final NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int distillProgress = 0;
    private int fuelTicks       = 0;   // remaining fuel burn ticks
    private int maxFuelTicks    = COAL_FUEL;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> distillProgress & 0xFFFF;
                case 1 -> (distillProgress >> 16) & 0xFFFF;
                case 2 -> DISTILL_TIME & 0xFFFF;
                case 3 -> (DISTILL_TIME >> 16) & 0xFFFF;
                case 4 -> fuelTicks;
                case 5 -> maxFuelTicks;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> distillProgress = (distillProgress & 0xFFFF0000) | (value & 0xFFFF);
                case 1 -> distillProgress = (distillProgress & 0x0000FFFF) | ((value & 0xFFFF) << 16);
                case 4 -> fuelTicks = value;
                case 5 -> maxFuelTicks = value;
            }
        }

        @Override
        public int getCount() { return 6; }
    };

    public CopperDistillerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COPPER_DISTILLER, pos, state);
    }

    // -------------------------------------------------------------------------
    // Tick
    // -------------------------------------------------------------------------

    public static void tick(Level level, BlockPos pos, BlockState state, CopperDistillerBlockEntity entity) {
        if (level.isClientSide()) return;

        boolean wasLit = entity.fuelTicks > 0;
        boolean dirty = false;

        // --- Fuel consumption ---
        if (entity.fuelTicks > 0) {
            entity.fuelTicks--;
            dirty = true;
        }

        // --- Try to consume fuel if we have a valid input and need more fuel ---
        if (entity.fuelTicks == 0 && canDistill(entity) && isFuel(entity.items.get(FUEL_SLOT))) {
            entity.fuelTicks = getFuelValue(entity.items.get(FUEL_SLOT));
            entity.maxFuelTicks = entity.fuelTicks;
            ItemStack fuel = entity.items.get(FUEL_SLOT);
            fuel.shrink(1);
            if (fuel.isEmpty()) entity.items.set(FUEL_SLOT, ItemStack.EMPTY);
            dirty = true;
        }

        // --- Distillation progress ---
        if (entity.fuelTicks > 0 && canDistill(entity)) {
            entity.distillProgress++;
            dirty = true;

            if (entity.distillProgress >= DISTILL_TIME) {
                entity.distillProgress = 0;
                entity.produceSpirit();
                dirty = true;
            }
        } else {
            // No fuel or nothing to distill — reset progress
            if (entity.distillProgress > 0) {
                entity.distillProgress = 0;
                dirty = true;
            }
        }

        // --- Sync LIT blockstate ---
        boolean isLit = entity.fuelTicks > 0;
        if (isLit != wasLit) {
            level.setBlock(pos, state.setValue(CopperDistillerBlock.LIT, isLit), 3);
            dirty = true;
        }

        if (dirty) entity.setChanged();
    }

    // -------------------------------------------------------------------------
    // Distillation helpers
    // -------------------------------------------------------------------------

    private static boolean canDistill(CopperDistillerBlockEntity entity) {
        ItemStack input = entity.items.get(INPUT_SLOT);
        if (input.isEmpty()) return false;
        if (!isDistillable(input)) return false;

        ItemStack output = entity.items.get(OUTPUT_SLOT);
        ItemStack result = getResult(input);
        if (result.isEmpty()) return false;

        if (output.isEmpty()) return true;
        if (!output.is(result.getItem())) return false;
        return output.getCount() < output.getMaxStackSize();
    }

    /** A stack is distillable if it's a WineItem, BeerItem, or DistilledSpiritItem with less than 95% alcohol. */
    public static boolean isDistillable(ItemStack stack) {
        if (!(stack.getItem() instanceof WineItem) && !(stack.getItem() instanceof BeerItem) && !(stack.getItem() instanceof DistilledSpiritItem)) {
            return false;
        }
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props == null || props.alcoholContent() < 95.0f;
    }

    private static boolean isFuel(ItemStack stack) {
        return getFuelValue(stack) > 0;
    }

    /** Fuel values in ticks — mirrors vanilla furnace fuel. */
    public static int getFuelValue(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        Item item = stack.getItem();
        if (item == Items.COAL || item == Items.CHARCOAL) return 1600;
        if (item == Items.COAL_BLOCK) return 16000;
        if (item == Items.BLAZE_ROD) return 2400;
        if (item == Items.LAVA_BUCKET) return 20000;
        if (item == Items.OAK_LOG || item == Items.SPRUCE_LOG || item == Items.BIRCH_LOG
                || item == Items.JUNGLE_LOG || item == Items.ACACIA_LOG || item == Items.DARK_OAK_LOG
                || item == Items.MANGROVE_LOG || item == Items.CHERRY_LOG || item == Items.PALE_OAK_LOG) {
            return 300;
        }
        if (item == Items.OAK_PLANKS || item == Items.SPRUCE_PLANKS || item == Items.BIRCH_PLANKS
                || item == Items.JUNGLE_PLANKS || item == Items.ACACIA_PLANKS || item == Items.DARK_OAK_PLANKS) {
            return 300;
        }
        if (item == Items.STICK) return 100;
        return 0;
    }

    /**
     * Builds the distilled spirit output for a given input wine/beer/spirit.
     * Implements diminishing returns: e.g. 10% -> 30% (+20%), 30% -> 45% (+15%), 45% -> 55% (+10%), 55% -> 65% (+10%), 65% -> 70% (+5%), etc.
     */
    static ItemStack getResult(ItemStack input) {
        WineProperties props = input.get(ModDataComponentTypes.WINE_PROPERTIES);

        float srcAlcohol  = props != null ? props.alcoholContent() : 8.5f;
        float srcQuality  = props != null ? props.quality()         : 1.0f;
        boolean isNether  = props != null && props.isNetherBrewed();
        int srcAge        = props != null ? props.age()             : 0;
        int srcSugar      = props != null ? props.sugarCount()      : 1;
        String wineType   = props != null ? props.wineType()        : "Unknown";

        float boost;
        if (srcAlcohol < 15.0f) {
            boost = 20.0f;
        } else if (srcAlcohol < 35.0f) {
            boost = 15.0f;
        } else if (srcAlcohol < 50.0f) {
            boost = 10.0f;
        } else if (srcAlcohol < 60.0f) {
            boost = 10.0f;
        } else if (srcAlcohol < 70.0f) {
            boost = 5.0f;
        } else {
            boost = Math.max(1.0f, (95.0f - srcAlcohol) * 0.15f);
        }

        float distilledAlcohol = Math.min(95.0f, srcAlcohol + boost);
        float distilledQuality = Math.max(0.1f, srcQuality - 0.2f); // Every distillation pass drops quality & fruitiness!

        // Pick the matching spirit item — drop the "fruit" identity if alcohol concentration >= 60%
        boolean dropFruit = distilledAlcohol >= 60.0f || srcAlcohol >= 60.0f;
        Item spiritItem = ModItems.SPIRIT;
        if (dropFruit) {
            wineType = isNether ? "Nether Pure Spirit" : "Pure Neutral Spirit";
        } else {
            if (wineType.endsWith("Wine") || wineType.endsWith("Beer") || wineType.endsWith("Stout")) {
                wineType = wineType.replace(" Wine", "").replace(" Beer", "").replace(" Stout", "") + " Spirit";
            } else if (!wineType.contains("Spirit")) {
                wineType = wineType + " Spirit";
            }
        }

        ItemStack result = new ItemStack(spiritItem, 1);
        result.set(ModDataComponentTypes.WINE_PROPERTIES, new WineProperties(
                wineType, distilledAlcohol, distilledQuality, isNether, srcSugar, srcAge, false, true
        ));
        return result;
    }

    /** Consumes one input bottle and places one distilled spirit in the output slot. */
    private void produceSpirit() {
        ItemStack input  = items.get(INPUT_SLOT);
        ItemStack output = items.get(OUTPUT_SLOT);
        ItemStack result = getResult(input);

        if (output.isEmpty()) {
            items.set(OUTPUT_SLOT, result.copy());
        } else {
            output.grow(1);
        }

        input.shrink(1);
        if (input.isEmpty()) items.set(INPUT_SLOT, ItemStack.EMPTY);
    }

    // -------------------------------------------------------------------------
    // ContainerData getters for screen
    // -------------------------------------------------------------------------

    public int getDistillProgress() { return distillProgress; }
    public int getMaxDistillProgress() { return DISTILL_TIME; }
    public int getFuelTicks() { return fuelTicks; }
    public int getMaxFuelTicks() { return Math.max(1, maxFuelTicks); }
    public boolean isLit() { return fuelTicks > 0; }

    // -------------------------------------------------------------------------
    // Persistence
    // -------------------------------------------------------------------------

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("DistillProgress", distillProgress);
        output.putInt("FuelTicks", fuelTicks);
        output.putInt("MaxFuelTicks", maxFuelTicks);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.distillProgress = input.getIntOr("DistillProgress", 0);
        this.fuelTicks       = input.getIntOr("FuelTicks", 0);
        this.maxFuelTicks    = input.getIntOr("MaxFuelTicks", COAL_FUEL);
    }

    // -------------------------------------------------------------------------
    // Container
    // -------------------------------------------------------------------------

    @Override public int getContainerSize()      { return TOTAL_SLOTS; }
    @Override public boolean isEmpty()           { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack r = ContainerHelper.removeItem(items, slot, amount);
        if (!r.isEmpty()) setChanged();
        return r;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }

    @Override
    public void clearContent() { items.clear(); }

    // WorldlyContainer Implementation
    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return new int[]{ OUTPUT_SLOT };
        } else if (side == Direction.UP) {
            return new int[]{ INPUT_SLOT };
        } else {
            return new int[]{ FUEL_SLOT, OUTPUT_SLOT };
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == OUTPUT_SLOT;
    }

    // -------------------------------------------------------------------------
    // MenuProvider
    // -------------------------------------------------------------------------

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.craftoholic.copper_distiller");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new CopperDistillerScreenHandler(syncId, playerInventory, this, this.data);
    }
}
