package com.runterya.craftoholic.block;

import com.mojang.serialization.MapCodec;
import com.runterya.craftoholic.block.entity.FermentationBarrelBlockEntity;
import com.runterya.craftoholic.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Fermentation Barrel Block.
 * Updated for Minecraft 26.1.2:
 * - level.isClientSide field → level.isClientSide() method
 * - onRemove() was removed, replaced by spawnAfterBreak() for item drops
 */
public class FermentationBarrelBlock extends BaseEntityBlock {
    public static final BooleanProperty FERMENTING = BooleanProperty.create("fermenting");
    /** 0 = idle, 1-4 = fill level of the airlock tube (25% increments) */
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);
    /** 0 = empty/default, 1=apple, 2=sweetberry, 3=glowberry, 4=melon, 5=chorus, 6=beer, 7=netherstout */
    public static final IntegerProperty COLOR = IntegerProperty.create("color", 0, 7);
    public static final MapCodec<FermentationBarrelBlock> CODEC = simpleCodec(FermentationBarrelBlock::new);

    public FermentationBarrelBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FERMENTING, false)
                .setValue(STAGE, 0)
                .setValue(COLOR, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FermentationBarrelBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof FermentationBarrelBlockEntity barrelEntity) {
                player.openMenu(barrelEntity);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : createTickerHelper(blockEntityType, ModBlockEntities.FERMENTATION_BARREL, FermentationBarrelBlockEntity::tick);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FERMENTING, STAGE, COLOR);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FERMENTING, false);
    }

    /**
     * In 26.1.2, block entity content drops are handled in spawnAfterBreak instead of onRemove.
     */
    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof Container container) {
            Containers.dropContents(level, pos, container);
        }
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(FERMENTING)) {
            double x = pos.getX() + 0.5D;
            double y = pos.getY() + 1.0D;
            double z = pos.getZ() + 0.5D;
            if (random.nextDouble() < 0.3D) {
                level.playLocalSound(x, y, z, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.2F, 0.9F + random.nextFloat() * 0.2F, false);
            }
            if (random.nextDouble() < 0.5D) {
                level.addParticle(ParticleTypes.BUBBLE_POP, x + (random.nextDouble() - 0.5D) * 0.5D, y, z + (random.nextDouble() - 0.5D) * 0.5D, 0.0D, 0.05D, 0.0D);
            }
        }
    }
}
