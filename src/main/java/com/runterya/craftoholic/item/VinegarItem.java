package com.runterya.craftoholic.item;

import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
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
 * Vinegar and Nether Vinegar item resulting from spoiled fermentation or bacterial contamination.
 * Removes Poison effect when consumed but inflicts Nausea and Hunger due to acidity.
 */
public class VinegarItem extends Item {
    private final boolean isNetherVinegar;

    public VinegarItem(Item.Properties properties) {
        this(properties, false);
    }

    public VinegarItem(Item.Properties properties, boolean isNetherVinegar) {
        super(properties);
        this.isNetherVinegar = isNetherVinegar;
    }

    @Override
    public Component getName(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props != null && props.wineType() != null && !props.wineType().isEmpty()) {
            return Component.literal(props.wineType());
        }
        return super.getName(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        super.finishUsingItem(stack, level, consumer);

        if (!level.isClientSide()) {
            // Niche harsh antidote: Removes any active Poison effect!
            consumer.removeEffect(MobEffects.POISON);

            // Severe sourness penalty
            int duration = this.isNetherVinegar ? 400 : 300; // 20s or 15s
            consumer.addEffect(new MobEffectInstance(MobEffects.NAUSEA, duration, 0));
            consumer.addEffect(new MobEffectInstance(MobEffects.HUNGER, duration, this.isNetherVinegar ? 1 : 0));
            if (this.isNetherVinegar) {
                consumer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
            }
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

        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        boolean nether = this.isNetherVinegar || (props != null && props.isNetherBrewed());

        if (nether) {
            consumer.accept(Component.literal("Formed when nether fermentation is left without fruit for over 24 hours.").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("Antidote: Removes any active Poison effect.").withStyle(ChatFormatting.GREEN));
            consumer.accept(Component.literal("Warning: Causes Nausea, Hunger, and Weakness due to volatile nether acidity.").withStyle(ChatFormatting.RED));
        } else {
            consumer.accept(Component.literal("Formed when fermentation is left without fruit for over 24 hours.").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("Antidote: Removes any active Poison effect.").withStyle(ChatFormatting.GREEN));
            consumer.accept(Component.literal("Warning: Due to extreme acidity, consuming it causes Nausea and Hunger.").withStyle(ChatFormatting.RED));
        }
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
