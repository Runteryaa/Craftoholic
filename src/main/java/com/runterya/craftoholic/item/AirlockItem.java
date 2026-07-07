package com.runterya.craftoholic.item;

import com.runterya.craftoholic.block.FermentationBarrelBlock;
import com.runterya.craftoholic.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Custom Airlock Item.
 * When a player Sneak + Right-clicks a vanilla Minecraft Barrel while holding the Airlock,
 * it consumes the Airlock and converts the barrel into a custom Fermentation Barrel block.
 */
public class AirlockItem extends Item {
    public AirlockItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState oldState = level.getBlockState(pos);
        Player player = context.getPlayer();

        // Check if the player is sneaking and clicking on a vanilla Barrel
        if (player != null && player.isShiftKeyDown() && oldState.is(Blocks.BARREL)) {
            if (!level.isClientSide()) {
                // Determine facing direction from old barrel
                BlockState newState = ModBlocks.FERMENTATION_BARREL.defaultBlockState();
                newState = newState.setValue(FermentationBarrelBlock.FERMENTING, false);

                // Drop existing items from vanilla barrel so they aren't lost
                BlockEntity oldBe = level.getBlockEntity(pos);
                if (oldBe instanceof Container oldContainer) {
                    Containers.dropContents(level, pos, oldContainer);
                    oldContainer.clearContent();
                }

                // Convert barrel to Fermentation Barrel
                level.setBlockAndUpdate(pos, newState);
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.2F);

                // Consume Airlock if not in creative mode
                ItemStack heldStack = context.getItemInHand();
                if (!player.isCreative()) {
                    heldStack.shrink(1);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return super.useOn(context);
    }
}
