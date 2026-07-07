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
 * Distilled Spirit Item — produced by the Copper Distiller.
 *
 * A distilled spirit has significantly elevated alcohol content and quality
 * compared to its source wine/beer. It applies strong but short-lived effects
 * and has a severe drunkenness penalty unless aged first.
 *
 * Spirits cannot be re-distilled (distilled=true flag gates the distiller slots).
 */
public class DistilledSpiritItem extends Item {
    private final float defaultAlcohol;
    private final String spiritType;

    public DistilledSpiritItem(Item.Properties properties) {
        this(properties, 35.0f, "Fruit Spirit");
    }

    public DistilledSpiritItem(Item.Properties properties, float defaultAlcohol, String spiritType) {
        super(properties);
        this.defaultAlcohol = defaultAlcohol;
        this.spiritType = spiritType;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity consumer) {
        super.finishUsingItem(stack, level, consumer);

        if (!level.isClientSide()) {
            applyEffects(stack, consumer);
        }

        if (consumer instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }
        return stack.isEmpty() ? new ItemStack(Items.GLASS_BOTTLE) : stack;
    }

    protected void applyEffects(ItemStack stack, LivingEntity consumer) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcohol = props != null ? props.alcoholContent() : this.defaultAlcohol;
        float quality = props != null ? Math.max(0.1f, props.quality()) : 1.0f;
        boolean isNether = props != null && props.isNetherBrewed();
        int age = props != null ? props.age() : 0;

        float ageMult = (age >= 8) ? 2.5f : ((age >= 3) ? 1.8f : 1.0f);
        int baseDuration = (int)(Math.max(200, quality * 500) * ageMult);

        // === Core spirit effect: short-lived but potent ===
        if (isNether) {
            // Nether spirit: Fire resistance, Strength II, brief Wither for the bold
            consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, baseDuration, 0));
            consumer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, baseDuration, 1));
            if (quality < 1.5f && age < 8) {
                consumer.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            }
        } else {
            // Normal spirit: Speed II + Absorption I, brief haze
            consumer.addEffect(new MobEffectInstance(MobEffects.SPEED, baseDuration, 1));
            consumer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, baseDuration, 0));
        }

        // === Alcohol penalty: spirits are always strong ===
        // Even quality spirits cause nausea unless vintage-aged
        if (age < 8) {
            int nauseaDur = (int)(alcohol * 30);
            consumer.addEffect(new MobEffectInstance(MobEffects.NAUSEA, Math.max(100, nauseaDur), 0));
            if (alcohol > 30.0f) {
                consumer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 200, 1));
            }
        }

        // === Quality bonus for fine spirits ===
        if (quality >= 3.0f) {
            consumer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
        }

        // === High Alcohol Toxicity (> 60% ABV) ===
        // More than 60% alcohol concentration starts to harm the player and gets worse and worse!
        if (alcohol >= 60.0f) {
            float excess = alcohol - 60.0f;
            int toxicDuration = (int) (100 + excess * 15); // 5 to 30+ seconds
            if (alcohol >= 90.0f) {
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, toxicDuration, 3));
                consumer.addEffect(new MobEffectInstance(MobEffects.WITHER, toxicDuration, 1));
                consumer.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, toxicDuration * 2, 3));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, toxicDuration * 2, 3));
            } else if (alcohol >= 80.0f) {
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, toxicDuration, 2));
                consumer.addEffect(new MobEffectInstance(MobEffects.WITHER, Math.max(80, toxicDuration / 2), 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, toxicDuration * 2, 2));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, toxicDuration * 2, 2));
            } else if (alcohol >= 70.0f) {
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, toxicDuration, 1));
                consumer.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, toxicDuration * 2, 1));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, toxicDuration * 2, 2));
            } else {
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, toxicDuration, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, toxicDuration * 2, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, toxicDuration * 2, 1));
            }
        }
    }

    public float getAlcohol(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props != null ? props.alcoholContent() : this.defaultAlcohol;
    }

    public String getSpiritType() {
        return spiritType;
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
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 32; // Slightly faster to drink than wine — you shoot it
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
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> consumer, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltipDisplay, consumer, flag);
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcohol = props != null ? props.alcoholContent() : this.defaultAlcohol;
        float quality = props != null ? props.quality() : 1.0f;
        int age = props != null ? props.age() : 0;
        boolean nether = (props != null && props.isNetherBrewed()) || this.spiritType.contains("Nether");

        if (alcohol < 0.0f) {
            String abvRange;
            if (alcohol == -4.0f || alcohol == -6.0f) abvRange = (nether ? "70.0% - 95.0% (Pure Spirit)" : "60.0% - 95.0% (Pure Spirit)");
            else if (alcohol == -3.0f || alcohol == -5.0f) abvRange = (nether ? "50.0% - 65.0% (Refined)" : "40.0% - 55.0% (Refined)");
            else abvRange = (nether ? "35.0% - 48.0% (First Distill)" : "25.0% - 38.0% (First Distill)");

            consumer.accept(Component.translatable("tooltip.craftoholic.alcohol_percentage", (nether ? "✦ " : "") + abvRange).withStyle(ChatFormatting.RED));
            consumer.accept(Component.translatable("tooltip.craftoholic.quality", "0.20 - 5.00 (Depends on base brew)"));
            consumer.accept(Component.literal("§8--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            consumer.accept(Component.literal("§7Distillation & Concentration Info:").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("§e• Each distillation pass concentrates Alcohol % (+10-20%)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§e• Distilling repeatedly yields Pure Neutral Spirit (up to 95%)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§c• Note: Each distillation drops quality & fruitiness slightly (-0.20)").withStyle(ChatFormatting.RED));
        } else {
            consumer.accept(Component.translatable("tooltip.craftoholic.alcohol_percentage",
                    (nether ? "✦ " : "") + String.format("%.1f%%", alcohol)).withStyle(ChatFormatting.RED));
            consumer.accept(Component.translatable("tooltip.craftoholic.quality",
                    String.format("%.2f", quality)));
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
