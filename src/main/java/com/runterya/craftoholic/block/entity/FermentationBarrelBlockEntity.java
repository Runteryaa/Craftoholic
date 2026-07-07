package com.runterya.craftoholic.block.entity;

import com.runterya.craftoholic.block.FermentationBarrelBlock;
import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import com.runterya.craftoholic.inventory.FermentationBarrelScreenHandler;
import com.runterya.craftoholic.item.BeerItem;
import com.runterya.craftoholic.item.ModItems;
import com.runterya.craftoholic.item.WineItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.MenuProvider;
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
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Fermentation Barrel BlockEntity.
 * Handles deep time fermentation (10 in-game days), dynamic alcohol and quality formulas,
 * Data Components integration, and state persistence.
 */
public class FermentationBarrelBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int WATER_SLOT = 0;
    public static final int FRUIT_SLOT = 1;
    public static final int SUGAR_SLOT = 2;
    public static final int YEAST_SLOT = 3;
    public static final int OUTPUT_SLOT = 4;
    public static final int HOPS_SLOT = 5;
    public static final int BOTTLE_SLOT = 6;

    private final NonNullList<ItemStack> items = NonNullList.withSize(7, ItemStack.EMPTY);

    private int progress = 0;
    private int maxProgress = 1200; // 60 seconds (1 minute) for responsive gameplay
    private int waterLevel = 0;
    private int maxWaterLevel = 4; // 4 Buckets capacity

    // ContainerData sends values as signed 16-bit integers (max 32,767).
    // progress and maxProgress can reach 240,000+, so we split each into
    // two slots: lo-word (bits 0-15) and hi-word (bits 16-31).
    // Slot layout: 0=progress_lo, 1=progress_hi, 2=maxProgress_lo, 3=maxProgress_hi,
    //              4=waterLevel, 5=maxWaterLevel
    private final ContainerData propertyDelegate = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> FermentationBarrelBlockEntity.this.progress & 0xFFFF;
                case 1 -> (FermentationBarrelBlockEntity.this.progress >> 16) & 0xFFFF;
                case 2 -> FermentationBarrelBlockEntity.this.maxProgress & 0xFFFF;
                case 3 -> (FermentationBarrelBlockEntity.this.maxProgress >> 16) & 0xFFFF;
                case 4 -> FermentationBarrelBlockEntity.this.waterLevel;
                case 5 -> FermentationBarrelBlockEntity.this.maxWaterLevel;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> FermentationBarrelBlockEntity.this.progress =
                        (FermentationBarrelBlockEntity.this.progress & 0xFFFF0000) | (value & 0xFFFF);
                case 1 -> FermentationBarrelBlockEntity.this.progress =
                        (FermentationBarrelBlockEntity.this.progress & 0x0000FFFF) | ((value & 0xFFFF) << 16);
                case 2 -> FermentationBarrelBlockEntity.this.maxProgress =
                        (FermentationBarrelBlockEntity.this.maxProgress & 0xFFFF0000) | (value & 0xFFFF);
                case 3 -> FermentationBarrelBlockEntity.this.maxProgress =
                        (FermentationBarrelBlockEntity.this.maxProgress & 0x0000FFFF) | ((value & 0xFFFF) << 16);
                case 4 -> FermentationBarrelBlockEntity.this.waterLevel = value;
                case 5 -> FermentationBarrelBlockEntity.this.maxWaterLevel = value;
            }
        }

        @Override
        public int getCount() {
            return 6;
        }
    };

    public FermentationBarrelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTATION_BARREL, pos, state);
    }

    private static int getColorIndex(FermentationBarrelBlockEntity entity) {
        if (!isBeerRecipe(entity)) {
            net.minecraft.world.item.ItemStack fruit = entity.items.get(FRUIT_SLOT);
            if (fruit.is(net.minecraft.world.item.Items.APPLE)) return 1;
            if (fruit.is(net.minecraft.world.item.Items.SWEET_BERRIES)) return 2;
            if (fruit.is(net.minecraft.world.item.Items.GLOW_BERRIES)) return 3;
            if (fruit.is(net.minecraft.world.item.Items.MELON_SLICE)) return 4;
            if (fruit.is(net.minecraft.world.item.Items.CHORUS_FRUIT)) return 5;
            return 1;
        } else {
            if (entity.items.get(YEAST_SLOT).is(com.runterya.craftoholic.item.ModItems.NETHER_YEAST)) return 7;
            return 6;
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FermentationBarrelBlockEntity entity) {
        if (level.isClientSide()) return;
        boolean dirty = false;

        // 1. Water Bucket Consumption
        net.minecraft.world.item.ItemStack waterSlotStack = entity.items.get(WATER_SLOT);
        if (waterSlotStack.is(net.minecraft.world.item.Items.WATER_BUCKET) && entity.waterLevel < entity.maxWaterLevel) {
            entity.waterLevel++;
            entity.items.set(WATER_SLOT, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BUCKET));
            dirty = true;
        }

        // 2. Fermentation Logic
        if (canFerment(entity)) {
            entity.progress++;
            // Calculate stage 1-4 based on progress percentage
            int stage = Math.max(1, (int)(((float) entity.progress / entity.maxProgress) * 4) + 1);
            stage = Math.min(stage, 4);
            int colorIndex = getColorIndex(entity);
            if (!state.getValue(FermentationBarrelBlock.FERMENTING) || state.getValue(FermentationBarrelBlock.STAGE) != stage || state.getValue(FermentationBarrelBlock.COLOR) != colorIndex) {
                level.setBlock(pos, state
                        .setValue(FermentationBarrelBlock.FERMENTING, true)
                        .setValue(FermentationBarrelBlock.STAGE, stage)
                        .setValue(FermentationBarrelBlock.COLOR, colorIndex), 3);
            }

            if (entity.progress >= entity.maxProgress) {
                entity.fermentItem();
                entity.progress = 0;
            }
            dirty = true;
        } else {
            if (entity.progress > 0) {
                entity.progress = 0;
                dirty = true;
            }
            if (state.getValue(FermentationBarrelBlock.FERMENTING) || state.getValue(FermentationBarrelBlock.STAGE) != 0 || state.getValue(FermentationBarrelBlock.COLOR) != 0) {
                level.setBlock(pos, state
                        .setValue(FermentationBarrelBlock.FERMENTING, false)
                        .setValue(FermentationBarrelBlock.STAGE, 0)
                        .setValue(FermentationBarrelBlock.COLOR, 0), 3);
            }
        }

        if (dirty) {
            setChanged(level, pos, state);
        }
    }

    private static boolean isHopsItem(ItemStack stack) {
        return stack.is(Items.FERN) || stack.is(Items.LARGE_FERN);
    }

    private static boolean isNetherHopsItem(ItemStack stack) {
        return stack.is(Items.NETHER_SPROUTS) || stack.is(Items.TWISTING_VINES) || stack.is(Items.WEEPING_VINES);
    }

    private static boolean isBeerRecipe(FermentationBarrelBlockEntity entity) {
        ItemStack fruit = entity.items.get(FRUIT_SLOT);
        if (!fruit.is(Items.WHEAT) && !fruit.is(com.runterya.craftoholic.item.ModTags.GRAINS)) return false;
        ItemStack hopsStack = entity.items.get(HOPS_SLOT);
        ItemStack yeastStack = entity.items.get(YEAST_SLOT);
        if (yeastStack.is(ModItems.NETHER_YEAST)) {
            return isNetherHopsItem(hopsStack);
        } else if (yeastStack.is(ModItems.YEAST)) {
            return isHopsItem(hopsStack);
        }
        return false;
    }

    private static Item getBeerForRecipe(FermentationBarrelBlockEntity entity) {
        if (entity.items.get(YEAST_SLOT).is(ModItems.NETHER_YEAST)) {
            return ModItems.NETHER_STOUT;
        }
        return ModItems.WHEAT_BEER;
    }

    private static boolean canFerment(FermentationBarrelBlockEntity entity) {
        if (entity.waterLevel < 1) return false;

        boolean isBeer = isBeerRecipe(entity);
        Item resultItem = isBeer ? getBeerForRecipe(entity) : getWineForFruit(entity.items.get(FRUIT_SLOT));
        if (resultItem == null) return false;

        ItemStack yeastStack = entity.items.get(YEAST_SLOT);
        if (!yeastStack.is(ModItems.YEAST) && !yeastStack.is(ModItems.NETHER_YEAST)) return false;

        ItemStack bottleStack = entity.items.get(BOTTLE_SLOT);
        if (!bottleStack.is(Items.GLASS_BOTTLE)) return false;

        // Ensure hops slot matches recipe requirement
        if (!isBeer) {
            // Wine should not have hops
            if (!entity.items.get(HOPS_SLOT).isEmpty()) return false;
        }

        // Phase 6: Set dynamic max progress based on brew type (30s for beer, 60s for wine)
        entity.maxProgress = isBeer ? 600 : 1200;

        ItemStack outputStack = entity.items.get(OUTPUT_SLOT);
        // Unless we take the output wine, we cannot ferment another one
        return outputStack.isEmpty();
    }

    private void fermentItem() {
        if (!canFerment(this)) return;

        boolean isBeer = isBeerRecipe(this);
        Item resultBrew = isBeer ? getBeerForRecipe(this) : getWineForFruit(this.items.get(FRUIT_SLOT));
        ItemStack brewedStack = createBrewedResult(this, resultBrew);

        ItemStack outputStack = this.items.get(OUTPUT_SLOT);
        if (outputStack.isEmpty()) {
            this.items.set(OUTPUT_SLOT, brewedStack);
        } else {
            return;
        }

        // Consume ingredients
        this.items.get(FRUIT_SLOT).shrink(1);
        if (isBeer) {
            this.items.get(HOPS_SLOT).shrink(1);
        }
        if (!this.items.get(SUGAR_SLOT).isEmpty()) {
            this.items.get(SUGAR_SLOT).shrink(1);
        }
        this.items.get(YEAST_SLOT).shrink(1);
        this.items.get(BOTTLE_SLOT).shrink(1);

        this.waterLevel--;
        setChanged(level, getBlockPos(), getBlockState());
    }

    /**
     * Calculates fermentation output quality and alcohol content based on ingredient abundance and yeast type.
     */
    private static ItemStack createBrewedResult(FermentationBarrelBlockEntity entity, Item resultBrew) {
        ItemStack fruitStack = entity.items.get(FRUIT_SLOT);
        ItemStack sugarStack = entity.items.get(SUGAR_SLOT);
        ItemStack hopsStack = entity.items.get(HOPS_SLOT);
        ItemStack yeastStack = entity.items.get(YEAST_SLOT);

        boolean isNetherBrewed = yeastStack.is(ModItems.NETHER_YEAST);
        boolean isBeer = isBeerRecipe(entity);

        int fruitCount = fruitStack.getCount();
        int sugarCount = sugarStack.isEmpty() ? 1 : sugarStack.getCount();
        int hopsCount = hopsStack.isEmpty() ? 0 : hopsStack.getCount();

        // Quality Formula: Balanced fruit/hops to sugar ratio
        int totalIng = fruitCount + hopsCount;
        float rawQuality = totalIng / (float) Math.max(1, sugarCount);
        float quality = Math.max(0.2f, Math.min(3.0f, rawQuality));

        // Alcohol Percentage
        float baseAlcohol = isBeer ? (isNetherBrewed ? 8.0f : 5.5f) : 8.5f;
        float rawAlcohol = baseAlcohol + (sugarCount * (isBeer ? 1.0f : 1.4f));
        float alcoholContent = rawAlcohol * Math.min(1.2f, 0.5f + (quality * 0.5f));
        if (isNetherBrewed) {
            alcoholContent *= 1.3f; // Nether yeast alcohol resistance (+0.3x / 30% more alcohol content)!
        }

        // Randomized maximum ABV cap per individual fermentation (14-18 ABV for normal yeast, 20-24 ABV for nether yeast)
        long seed = entity.getBlockPos().asLong() ^ ((long) fruitCount * 31L) ^ ((long) sugarCount * 117L) ^ ((long) hopsCount * 997L);
        java.util.Random rand = new java.util.Random(seed);
        float maxAbvCap = isNetherBrewed ? (20.0f + rand.nextFloat() * 4.0f) : (14.0f + rand.nextFloat() * 4.0f);
        alcoholContent = Math.max(2.0f, Math.min(maxAbvCap, alcoholContent));

        String brewType = isBeer ? (isNetherBrewed ? "Nether Stout" : "Wheat Beer") : getWineTypeString(fruitStack);

        ItemStack resultStack = new ItemStack(resultBrew, 1);
        resultStack.set(ModDataComponentTypes.WINE_PROPERTIES, new WineProperties(brewType, alcoholContent, quality, isNetherBrewed, sugarCount));
        return resultStack;
    }

    private static String getWineTypeString(ItemStack fruitStack) {
        if (fruitStack.is(Items.APPLE)) return "Apple";
        if (fruitStack.is(Items.SWEET_BERRIES)) return "Sweet Berries";
        if (fruitStack.is(Items.GLOW_BERRIES)) return "Glow Berries";
        if (fruitStack.is(Items.MELON_SLICE)) return "Melon Slice";
        if (fruitStack.is(Items.CHORUS_FRUIT)) return "Chorus Fruit";
        return fruitStack.getHoverName().getString();
    }

    private static Item getWineForFruit(ItemStack fruitStack) {
        if (fruitStack.is(com.runterya.craftoholic.item.ModTags.FRUITS) ||
            fruitStack.is(com.runterya.craftoholic.item.ModTags.COMMON_FRUITS) ||
            fruitStack.is(Items.APPLE) || fruitStack.is(Items.SWEET_BERRIES) ||
            fruitStack.is(Items.GLOW_BERRIES) || fruitStack.is(Items.MELON_SLICE) ||
            fruitStack.is(Items.CHORUS_FRUIT)) {
            return ModItems.WINE;
        }
        return null;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("Progress", this.progress);
        output.putInt("MaxProgress", this.maxProgress);
        output.putInt("WaterLevel", this.waterLevel);
    }



    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        ContainerHelper.loadAllItems(input, this.items);
        this.progress = input.getIntOr("Progress", 0);
        this.maxProgress = input.getIntOr("MaxProgress", 240000);
        this.waterLevel = input.getIntOr("WaterLevel", 0);
    }

    // Container Implementation
    @Override
    public int getContainerSize() {
        return this.items.size();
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
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == OUTPUT_SLOT) return false;
        if (slot == WATER_SLOT) return stack.is(Items.WATER_BUCKET);
        if (slot == BOTTLE_SLOT) return stack.is(Items.GLASS_BOTTLE);
        if (slot == FRUIT_SLOT) return stack.is(Items.APPLE) || stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.MELON_SLICE) || stack.is(Items.CHORUS_FRUIT) || stack.is(Items.WHEAT);
        if (slot == SUGAR_SLOT) return stack.is(Items.SUGAR);
        if (slot == YEAST_SLOT) return stack.is(ModItems.YEAST) || stack.is(ModItems.NETHER_YEAST);
        if (slot == HOPS_SLOT) return stack.is(Items.FERN) || stack.is(Items.LARGE_FERN) || stack.is(Items.NETHER_SPROUTS) || stack.is(Items.TWISTING_VINES) || stack.is(Items.WEEPING_VINES);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    // WorldlyContainer Implementation
    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return new int[]{ OUTPUT_SLOT };
        } else if (side == Direction.UP) {
            return new int[]{ WATER_SLOT, FRUIT_SLOT, SUGAR_SLOT, YEAST_SLOT, HOPS_SLOT, BOTTLE_SLOT };
        } else {
            return new int[]{ WATER_SLOT, FRUIT_SLOT, SUGAR_SLOT, YEAST_SLOT, OUTPUT_SLOT, HOPS_SLOT, BOTTLE_SLOT };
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

    // MenuProvider Implementation
    @Override
    public Component getDisplayName() {
        return Component.translatable("block.craftoholic.fermentation_barrel");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new FermentationBarrelScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }
}
