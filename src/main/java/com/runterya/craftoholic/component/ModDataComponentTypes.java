package com.runterya.craftoholic.component;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

import java.util.function.UnaryOperator;

public class ModDataComponentTypes {
    public static final String MOD_ID = "craftoholic";

    public static final DataComponentType<WineProperties> WINE_PROPERTIES = register("wine_properties",
            builder -> builder.persistent(WineProperties.CODEC).networkSynchronized(WineProperties.STREAM_CODEC));

    private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE,
                Identifier.tryParse(MOD_ID + ":" + name),
                builderOperator.apply(DataComponentType.builder()).build());
    }

    public static void register() {
        // Invoking loads static registrations
    }
}
