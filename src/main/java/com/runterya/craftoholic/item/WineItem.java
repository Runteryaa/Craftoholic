package com.runterya.craftoholic.item;

import com.runterya.craftoholic.component.ModDataComponentTypes;
import com.runterya.craftoholic.component.WineProperties;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Custom Wine Item representing drinkable alcoholic beverages.
 * Implements Phase 4: Dynamic Drunkenness, Fruit-Specific Buff Scaling, and Nether Yeast Mutations.
 * Uses official Mojang mappings.
 */
public class WineItem extends Item {
    private final float defaultAlcoholPercentage;
    private final String fruitSource;

    public WineItem(Item.Properties properties) {
        this(properties, 8.5f, "Apple");
    }

    public WineItem(Item.Properties properties, float defaultAlcoholPercentage, String fruitSource) {
        super(properties);
        this.defaultAlcoholPercentage = defaultAlcoholPercentage;
        this.fruitSource = fruitSource;
    }

    /**
     * Called when the entity finishes drinking the wine.
     * Accurately parses WINE_PROPERTIES, applies deep status effects, and returns an empty glass bottle.
     */
    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        super.finishUsingItem(stack, level, livingEntity);

        if (!level.isClientSide()) {
            applyAlcoholEffects(stack, level, livingEntity);
        }

        if (livingEntity instanceof Player player) {
            return ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE));
        }

        if (stack.isEmpty()) {
            return new ItemStack(Items.GLASS_BOTTLE);
        }
        return stack;
    }

    /**
     * Applies dynamic status effects based on WINE_PROPERTIES data component,
     * scaling buff duration and intensity while penalizing high drunkenness or volatile Nether brews.
     */
    protected void applyAlcoholEffects(ItemStack stack, Level level, LivingEntity consumer) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcoholPercent = getAlcoholPercentage(stack);
        float quality = props != null ? Math.max(0.1f, props.quality()) : 1.0f;
        int sugarCount = props != null ? Math.max(1, props.sugarCount()) : 1;
        boolean isNether = props != null && props.isNetherBrewed();
        int age = props != null ? props.age() : 0;

        float ageMult = (age >= 8) ? 2.0f : ((age >= 3) ? 1.5f : 1.0f);

        // 1. Dynamic Alcohol & Drunkenness Mechanics
        // Intensity multiplier: High alcohol boosts penalty, high quality dampens it
        float intensity = alcoholPercent * (1.0f / quality);

        if (age < 8) {
            if (alcoholPercent > 12.0f) {
                int penaltyDuration = (int) (alcoholPercent * 40);
                consumer.addEffect(new MobEffectInstance(MobEffects.NAUSEA, penaltyDuration, 0));
                consumer.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, penaltyDuration, 0));
            }
            if (alcoholPercent > 18.0f) {
                int blindnessDuration = (int) (alcoholPercent * 20);
                consumer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Math.max(100, blindnessDuration), 0));
            }
        }

        // 2 & 3. Nether Yeast Mutation vs. Standard Fruit Buffs
        if (isNether) {
            // Nether Yeast Profile: Fiery Combat Profile overrides standard fruit buffs
            int netherDuration = (int) ((quality * 400 + sugarCount * 100) * ageMult);
            int amp = (quality >= 1.5f || alcoholPercent > 14.0f) ? 1 : 0;
            consumer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, Math.max(300, netherDuration), 0));
            consumer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, Math.max(300, netherDuration), amp));

            // The Sugar/Alcohol Danger: High sugar with low quality creates a toxic mutation (unless vintage!)
            if (sugarCount >= 2 && quality < 1.0f && age < 8) {
                int toxicityDuration = sugarCount * 30 * 20; // scaled in ticks
                consumer.addEffect(new MobEffectInstance(MobEffects.WITHER, Math.max(100, sugarCount * 40), 1));
                consumer.addEffect(new MobEffectInstance(MobEffects.POISON, Math.max(100, toxicityDuration), 0));
            }
        } else {
            // Standard Vanilla-Friendly Fruit Buff Scaling
            String fruit = props != null && props.wineType() != null ? props.wineType() : this.fruitSource;
            switch (fruit) {
                case "Apple" -> {
                    int baseDuration = (int) (Math.max(200, (int) (quality * 400)) * ageMult);
                    int amp = (alcoholPercent > 14.0f) ? 1 : 0; // Upgrade to Absorption II and Regeneration II
                    consumer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, baseDuration, amp));
                    consumer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, baseDuration, amp));
                }
                case "Sweet Berries" -> {
                    int baseDuration = (int) (Math.max(200, (int) (quality * 400)) * ageMult);
                    int speedAmp = 0;
                    if (alcoholPercent > 12.0f && quality >= 0.8f) speedAmp = 2; // Speed III
                    else if (alcoholPercent > 10.0f) speedAmp = 1; // Speed II
                    consumer.addEffect(new MobEffectInstance(MobEffects.SPEED, baseDuration, speedAmp));
                    consumer.addEffect(new MobEffectInstance(MobEffects.HASTE, baseDuration, speedAmp > 0 ? 1 : 0));
                }
                case "Glow Berries" -> {
                    int baseDuration = (int) (Math.max(300, (int) (quality * 400 + alcoholPercent * 40)) * ageMult);
                    consumer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, baseDuration, 0));
                    consumer.addEffect(new MobEffectInstance(MobEffects.GLOWING, baseDuration / 2, 0));
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.GLOW, consumer.getX(), consumer.getY() + 1.0, consumer.getZ(), 25, 0.5, 0.5, 0.5, 0.1);
                        serverLevel.sendParticles(ParticleTypes.END_ROD, consumer.getX(), consumer.getY() + 1.0, consumer.getZ(), 15, 0.3, 0.5, 0.3, 0.05);
                    }
                }
                case "Melon Slice" -> {
                    float multiplier = quality * (sugarCount / 2.0f);
                    float healAmount = Math.max(2.0f, multiplier * 4.0f);
                    consumer.heal(healAmount);
                    consumer.addEffect(new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, Math.min(3, (int) multiplier)));
                    if (consumer instanceof Player player) {
                        player.getFoodData().eat((int) Math.max(2, multiplier * 3), Math.max(0.5f, multiplier * 2.0f));
                    }
                    consumer.addEffect(new MobEffectInstance(MobEffects.SATURATION, (int) (20 * ageMult), Math.min(2, (int) multiplier)));
                }
                case "Chorus Fruit" -> {
                    if (!level.isClientSide()) {
                        for (int i = 0; i < 16; ++i) {
                            double tx = consumer.getX() + (consumer.getRandom().nextDouble() - 0.5) * 30.0;
                            double ty = Mth.clamp(consumer.getY() + (double) (consumer.getRandom().nextInt(16) - 8), (double) level.getMinY(), (double) (level.getMaxY() - 1));
                            double tz = consumer.getZ() + (consumer.getRandom().nextDouble() - 0.5) * 30.0;
                            if (consumer.randomTeleport(tx, ty, tz, true)) {
                                level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.TELEPORT, consumer.position(), net.minecraft.world.level.gameevent.GameEvent.Context.of(consumer));
                                break;
                            }
                        }
                    }
                    if (quality >= 1.0f && alcoholPercent < 15.0f && sugarCount <= 2) {
                        consumer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, (int) (Math.max(200, (int) (quality * 300)) * ageMult), 0));
                    } else {
                        // Chaotic brew (high sugar/low quality) -> Unpredictable Levitation (unless vintage!)
                        if (age < 8) {
                            consumer.addEffect(new MobEffectInstance(MobEffects.LEVITATION, Math.max(60, (int) (sugarCount * 40)), 0));
                        }
                    }
                }
            }
        }
    }

    /**
     * Retrieves the alcohol percentage dynamically from Data Components or falls back to default.
     */
    public float getAlcoholPercentage(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props != null ? props.alcoholContent() : this.defaultAlcoholPercentage;
    }

    public String getFruitSource(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        return props != null && props.wineType() != null ? props.wineType() : this.fruitSource;
    }

    public String getFruitSource() {
        return this.fruitSource;
    }

    @Override
    public Component getName(ItemStack stack) {
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        if (props != null && props.wineType() != null && !props.wineType().isEmpty()) {
            String name = props.wineType();
            if (!name.toLowerCase().contains("wine") && !name.toLowerCase().contains("vinegar")) {
                name = name + " Wine";
            }
            return Component.literal(name);
        }
        return super.getName(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 40; // Standard drinking duration (2 seconds)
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
        WineProperties props = stack.get(ModDataComponentTypes.WINE_PROPERTIES);
        float alcohol = props != null ? props.alcoholContent() : this.defaultAlcoholPercentage;
        float quality = props != null ? props.quality() : 1.0f;
        boolean nether = props != null && props.isNetherBrewed();
        int age = props != null ? props.age() : 0;

        if (alcohol < 0.0f) {
            String abvRange = (alcohol <= -2.0f) ? "8.0% - 24.0% (Variable)" : "4.0% - 18.0% (Variable)";
            consumer.accept(Component.translatable("tooltip.craftoholic.alcohol_percentage", (nether ? "✦ " : "") + abvRange));
            consumer.accept(Component.translatable("tooltip.craftoholic.quality", "0.20 - 3.00 (Depends on ingredients)"));
            consumer.accept(Component.literal("§8--------------------------------").withStyle(ChatFormatting.DARK_GRAY));
            consumer.accept(Component.literal("§7ABV & Quality depend on ingredient counts:").withStyle(ChatFormatting.GRAY));
            consumer.accept(Component.literal("§e• More Sugar §7→ Higher Alcohol % (ABV)").withStyle(ChatFormatting.YELLOW));
            consumer.accept(Component.literal("§e• Balanced Fruit/Sugar Ratio §7→ Higher Quality").withStyle(ChatFormatting.YELLOW));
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
