package com.runterya.craftoholic.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static final TagKey<Item> FRUITS = TagKey.create(Registries.ITEM, Identifier.tryParse("craftoholic:fruits"));
    public static final TagKey<Item> GRAINS = TagKey.create(Registries.ITEM, Identifier.tryParse("craftoholic:grains"));
    public static final TagKey<Item> COMMON_FRUITS = TagKey.create(Registries.ITEM, Identifier.tryParse("c:fruits"));
}
