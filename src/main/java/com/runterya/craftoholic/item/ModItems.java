package com.runterya.craftoholic.item;

import com.runterya.craftoholic.block.ModBlocks;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Item registration class for Craftoholic using official Mojang mappings (Minecraft 26.1.2).
 * Note: FabricItemGroup was removed. We use CreativeModeTabEvents.MODIFY_ENTRIES_ALL to inject
 * items into the correct creative tab, and manually register a dedicated tab for Craftoholic.
 */
public class ModItems {
    public static final String MOD_ID = "craftoholic";

    // Yeast Items
    public static final Item YEAST = registerItem("yeast", Item::new);
    public static final Item NETHER_YEAST = registerItem("nether_yeast", Item::new);

    // Airlock Item
    public static final Item AIRLOCK = registerItem("airlock", AirlockItem::new);

    // Barrel Block Items
    public static final Item FERMENTATION_BARREL = registerItem("fermentation_barrel", props -> new BlockItem(ModBlocks.FERMENTATION_BARREL, props));
    public static final Item AGING_BARREL = registerItem("aging_barrel", props -> new BlockItem(ModBlocks.AGING_BARREL, props));
    public static final Item COPPER_DISTILLER = registerItem("copper_distiller", props -> new BlockItem(ModBlocks.COPPER_DISTILLER, props));

    // Unified Beverage Items
    public static final Item WINE = registerItem("wine",
            props -> new WineItem(props, 8.5f, "Apple"), new Item.Properties().stacksTo(8));
    public static final Item BEER = registerItem("beer",
            props -> new BeerItem(props, 5.5f, "Wheat Beer"), new Item.Properties().stacksTo(8));
    public static final Item SPIRIT = registerItem("spirit",
            props -> new DistilledSpiritItem(props, 35.0f, "Fruit Spirit"), new Item.Properties().stacksTo(8));
    public static final Item VINEGAR = registerItem("vinegar",
            props -> new VinegarItem(props, false), new Item.Properties().stacksTo(8));

    // Backward Compatibility aliases pointing to unified items
    public static final Item APPLE_WINE = WINE;
    public static final Item SWEET_BERRY_WINE = WINE;
    public static final Item GLOW_BERRY_WINE = WINE;
    public static final Item MELON_WINE = WINE;
    public static final Item CHORUS_WINE = WINE;
    public static final Item WHEAT_BEER = BEER;
    public static final Item NETHER_STOUT = BEER;
    public static final Item FRUIT_SPIRIT = SPIRIT;
    public static final Item NETHER_SPIRIT = SPIRIT;
    public static final Item PURE_SPIRIT = SPIRIT;
    public static final Item NETHER_PURE_SPIRIT = SPIRIT;
    public static final Item NETHER_VINEGAR = VINEGAR;

    public static final Item SPOILED_SLUDGE = registerItem("spoiled_sludge",
            SpoiledSludgeItem::new, new Item.Properties().stacksTo(8));

    public static ItemStack createWine(String wineType, float alcoholContent, boolean isNether) {
        ItemStack stack = new ItemStack(WINE);
        stack.set(com.runterya.craftoholic.component.ModDataComponentTypes.WINE_PROPERTIES,
                new com.runterya.craftoholic.component.WineProperties(wineType, alcoholContent, 1.0f, isNether, 1));
        return stack;
    }

    public static ItemStack createBeer(String beerType, float alcoholContent, boolean isNether) {
        ItemStack stack = new ItemStack(BEER);
        stack.set(com.runterya.craftoholic.component.ModDataComponentTypes.WINE_PROPERTIES,
                new com.runterya.craftoholic.component.WineProperties(beerType, alcoholContent, 1.0f, isNether, 1));
        return stack;
    }

    public static ItemStack createSpirit(String spiritType, float alcoholContent, boolean isNether) {
        ItemStack stack = new ItemStack(SPIRIT);
        stack.set(com.runterya.craftoholic.component.ModDataComponentTypes.WINE_PROPERTIES,
                new com.runterya.craftoholic.component.WineProperties(spiritType, alcoholContent, 1.0f, isNether, 1));
        return stack;
    }

    public static ItemStack createVinegar(String vinegarType, boolean isNether) {
        ItemStack stack = new ItemStack(VINEGAR);
        stack.set(com.runterya.craftoholic.component.ModDataComponentTypes.WINE_PROPERTIES,
                new com.runterya.craftoholic.component.WineProperties(vinegarType, 0.0f, 1.0f, isNether, 1));
        return stack;
    }

    private static Item registerItem(String name, java.util.function.Function<Item.Properties, Item> factory) {
        return registerItem(name, factory, new Item.Properties());
    }

    private static Item registerItem(String name, java.util.function.Function<Item.Properties, Item> factory, Item.Properties properties) {
        Identifier id = createId(name);
        net.minecraft.resources.ResourceKey<Item> key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id);
        properties.setId(key);
        Item item = factory.apply(properties);
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    private static Identifier createId(String path) {
        return Identifier.tryParse(MOD_ID + ":" + path);
    }

    /**
     * Called during mod initialization to register items AND inject them into a creative tab.
     */
    public static void register() {
        CreativeModeTab craftoholicTab = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                createId("general"),
                CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .icon(() -> createWine("Apple", 8.5f, false))
                        .title(Component.translatable("itemGroup.craftoholic.general"))
                        .displayItems((itemDisplayParameters, output) -> {
                            output.accept(YEAST);
                            output.accept(NETHER_YEAST);
                            output.accept(AIRLOCK);
                            output.accept(FERMENTATION_BARREL);
                            output.accept(AGING_BARREL);
                            output.accept(COPPER_DISTILLER);

                            output.accept(createWine("Apple", 8.5f, false));
                            output.accept(createWine("Sweet Berries", 9.0f, false));
                            output.accept(createWine("Glow Berries", 11.0f, false));
                            output.accept(createWine("Melon Slice", 7.0f, false));
                            output.accept(createWine("Chorus Fruit", 13.5f, false));

                            output.accept(createWine("Nether Apple", 8.5f, true));
                            output.accept(createWine("Nether Sweet Berries", 9.0f, true));
                            output.accept(createWine("Nether Glow Berries", 11.0f, true));
                            output.accept(createWine("Nether Melon Slice", 7.0f, true));
                            output.accept(createWine("Nether Chorus Fruit", 13.5f, true));

                            output.accept(createBeer("Wheat Beer", 5.5f, false));
                            output.accept(createBeer("Nether Stout", 8.0f, true));

                            output.accept(createSpirit("Fruit Spirit", 35.0f, false));
                            output.accept(createSpirit("Nether Spirit", 45.0f, true));
                            output.accept(createSpirit("Pure Neutral Spirit", 65.0f, false));
                            output.accept(createSpirit("Nether Pure Spirit", 70.0f, true));

                            output.accept(createVinegar("Vinegar", false));
                            output.accept(createVinegar("Nether Vinegar", true));

                            output.accept(SPOILED_SLUDGE);
                        })
                        .build()
        );
    }
}
