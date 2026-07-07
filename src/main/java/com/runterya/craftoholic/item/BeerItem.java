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
 * Custom Beer Item representing drinkable grain-based alcoholic beverages.
 * Implements Phase 6: Wheat Beer and Nether Stout mechanics with hearty tavern buffs and heavy body effects.
 * Uses official Mojang mappings.
 */
public class BeerItem extends Item {
    private final float defaultAlcoholPercentage;
    private final String beerType;

    public BeerItem(Item.Properties properties) {
        this(properties, 5.5f, "Wheat Beer");
    }

    public BeerItem(Item.Properties properties, float defaultAlcoholPercentage, String beerType) {
        super(properties);
        this.defaultAlcoholPercentage = defaultAlcoholPercentage;
        this.beerType = beerType;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        super.finishUsingItem(stack, level, consumer);

        if (!level.isClientSide()) {
            applyBeerEffects(stack, level, consumer);
        }

        if (consumer instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }

        if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return stack;
    }

    protected void applyBeerEffects(ItemStack stack, Level level, LivingEntity consumer) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcoholPercent = getAlcoholPercentage(stack);
        float quality = props != null ? Math.max(0.1f, props.quality()) : 1.0f;
        boolean isNether = props != null && props.isNetherBrewed();
        int age = props != null ? props.age() : 0;

        float ageMult = (age >= 8) ? 2.0f : ((age >= 3) ? 1.5f : 1.0f);

        // 1. Dynamic Alcohol & Drunkenness Mechanics
        if (age < 8) {
            if (alcoholPercent > 12.0f) {
                int penaltyDuration = (int) (alcoholPercent * 30);
                consumer.addEffect(new MobEffectInstance(MobEffects.NAUSEA, penaltyDuration, 0));
            }
            if (alcoholPercent > 18.0f) {
                int slownessDuration = (int) (alcoholPercent * 20);
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, slownessDuration, 0));
            }
        }

        // 2. Hearty Tavern Buffs & Status Modifiers
        if (this.beerType.equals("Nether Stout") || isNether) {
            // Nether Stout: Grants Strength II and Fire Resistance
            int duration = (int) (Math.max(300, quality * 400 + 200) * ageMult);
            consumer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, duration, 1)); // Strength II
            consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration, 0));

            // Triggers short Nausea II instantly upon drinking due to heavy, thick nature (unless vintage!)
            if (age < 8) {
                consumer.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 150, 1)); // 7.5s Nausea II
            }

            // Poor quality penalty: Slowness II for 30 seconds (unless vintage!)
            if (quality < 1.0f && age < 8) {
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 600, 1));
            }
        } else {
            // Wheat Beer: Grants Resistance I and Mining Fatigue I (heavy/relaxed but tough)
            int duration = (int) (Math.max(200, quality * 400) * ageMult);
            int resAmp = (alcoholPercent > 10.0f || quality >= 1.5f) ? 1 : 0; // High alcohol/quality pushes to Resistance II
            consumer.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, duration, resAmp));
            consumer.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, duration, 0));
        }
    }

    public float getAlcoholPercentage(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props != null ? props.alcoholContent() : this.defaultAlcoholPercentage;
    }

    public String getBeerType() {
        return this.beerType;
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
    public Component getName(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props != null && props.wineType() != null && !props.wineType().isEmpty()) {
            return Component.literal(props.wineType());
        }
        boolean nether = (props != null && props.isNetherBrewed()) || this.beerType.contains("Nether");
        if (nether) {
            return Component.translatable("item.craftoholic.nether_stout");
        }
        return Component.translatable("item.craftoholic.wheat_beer");
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, consumer, tooltipFlag);
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcohol = props != null ? props.alcoholContent() : this.defaultAlcoholPercentage;
        float quality = props != null ? props.quality() : 1.0f;
        boolean nether = (props != null && props.isNetherBrewed()) || this.beerType.contains("Nether");
        int age = props != null ? props.age() : 0;

        if (alcohol < 0.0f) {
            String abvRange = (alcohol <= -2.0f) ? "8.0% - 20.0% (Variable)" : "5.5% - 14.0% (Variable)";
            consumer.accept(Component.translatable("tooltip.craftoholic.alcohol_percentage", (nether ? "✦ " : "") + abvRange));
            consumer.accept(Component.translatable("tooltip.craftoholic.quality", "0.20 - 3.00 (Depends on ingredients)"));
            consumer.accept(Component.literal("§8--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            consumer.accept(Component.literal("§7ABV & Quality depend on ingredient counts:").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("§e• More Sugar §7→ Higher Alcohol % (ABV)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§e• Balanced Grain & Hops/Sugar Ratio §7→ Higher Quality").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§e• Yeast Type §7→ Normal vs Nether ABV Cap").withStyle(ChatFormatting.YELLOW));
        } else {
            consumer.accept(Component.translatable("tooltip.craftoholic.alcohol_percentage", (nether ? "✦ " : "") + String.format("%.1f%%", alcohol)));
            consumer.accept(Component.translatable("tooltip.craftoholic.quality", String.format("%.2f", quality)));
        }

        if (age < 0) {
            consumer.accept(Component.literal("§7Age: §f1 - 10 Days (Variable)").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("§8--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            consumer.accept(Component.literal("§7Aging Barrel Information:").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("§e• +0.10 Quality per day (up to 10 days max)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§e• Day 8+ turns into Vintage quality (★)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§c• Adding/removing bottles after Day 1 locks aging!").withStyle(ChatFormatting.RED));
        } else if (age >= 8) {
            consumer.accept(Component.translatable("tooltip.craftoholic.age_vintage").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        } else if (age > 0) {
            consumer.accept(Component.translatable("tooltip.craftoholic.age_days", age).withStyle(ChatFormatting.GRAY));
        }
    }
}
