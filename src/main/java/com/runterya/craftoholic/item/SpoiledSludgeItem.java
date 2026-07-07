package com.runterya.craftoholic.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Spoiled Sludge item resulting from complete fermentation failure under extreme ingredient imbalances.
 * Triggers instant Poison II and Blindness for 10 seconds when consumed.
 */
public class SpoiledSludgeItem extends Item {

    public SpoiledSludgeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        super.finishUsingItem(stack, level, consumer);

        if (!level.isClientSide()) {
            // Instant Poison II and Blindness for 10 seconds (200 ticks)
            consumer.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1));
            consumer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0));
        }

        if (consumer instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }

        if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.DRINK;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, consumer, tooltipFlag);
        if (!isReiTooltip()) return;
        consumer.accept(Component.literal("A volatile brewing disaster formed when vinegar is left to spoil further.").withStyle(ChatFormatting.GRAY));
        consumer.accept(Component.literal("Highly toxic: Consuming spoiled sludge inflicts severe Poison II and Blindness.").withStyle(ChatFormatting.RED));
    }

    private static boolean isReiTooltip() {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if (element.getClassName().startsWith("me.shedaniel.rei")) {
                return true;
            }
        }
        return false;
    }
}
