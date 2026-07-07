package com.runterya.craftoholic.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Data component record storing custom properties for brewed wine and distilled spirits.
 *
 * @param wineType       Display name of the wine type (e.g. "Apple")
 * @param alcoholContent Alcohol percentage (e.g. 8.5)
 * @param quality        Quality score 0.0–5.0
 * @param isNetherBrewed Whether nether yeast was used
 * @param sugarCount     Number of sugar items added during fermentation
 * @param age            How many aging cycles the wine has completed
 * @param aged           True once the wine has been aged at least one cycle in an Aging Barrel.
 *                       Aged wines cannot be placed in the Aging Barrel again.
 * @param distilled      True once the wine has been distilled in a Copper Distiller.
 *                       Distilled spirits cannot be distilled again.
 */
public record WineProperties(
        String wineType,
        float alcoholContent,
        float quality,
        boolean isNetherBrewed,
        int sugarCount,
        int age,
        boolean aged,
        boolean distilled
) {
    /** Freshly fermented wine — age=0, aged=false, distilled=false. */
    public WineProperties(String wineType, float alcoholContent, float quality,
                          boolean isNetherBrewed, int sugarCount) {
        this(wineType, alcoholContent, quality, isNetherBrewed, sugarCount, 0, false, false);
    }

    /** Internal constructor for setting age without changing aged/distilled flags. */
    public WineProperties(String wineType, float alcoholContent, float quality,
                          boolean isNetherBrewed, int sugarCount, int age) {
        this(wineType, alcoholContent, quality, isNetherBrewed, sugarCount, age, false, false);
    }

    /** Constructor with aged flag (distilled defaults to false). */
    public WineProperties(String wineType, float alcoholContent, float quality,
                          boolean isNetherBrewed, int sugarCount, int age, boolean aged) {
        this(wineType, alcoholContent, quality, isNetherBrewed, sugarCount, age, aged, false);
    }

    public static final Codec<WineProperties> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("wine_type").forGetter(WineProperties::wineType),
            Codec.FLOAT.fieldOf("alcohol_content").forGetter(WineProperties::alcoholContent),
            Codec.FLOAT.fieldOf("quality").forGetter(WineProperties::quality),
            Codec.BOOL.fieldOf("is_nether_brewed").forGetter(WineProperties::isNetherBrewed),
            Codec.INT.optionalFieldOf("sugar_count", 1).forGetter(WineProperties::sugarCount),
            Codec.INT.optionalFieldOf("age", 0).forGetter(WineProperties::age),
            Codec.BOOL.optionalFieldOf("aged", false).forGetter(WineProperties::aged),
            Codec.BOOL.optionalFieldOf("distilled", false).forGetter(WineProperties::distilled)
    ).apply(instance, WineProperties::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WineProperties> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, WineProperties::wineType,
            ByteBufCodecs.FLOAT, WineProperties::alcoholContent,
            ByteBufCodecs.FLOAT, WineProperties::quality,
            ByteBufCodecs.BOOL, WineProperties::isNetherBrewed,
            ByteBufCodecs.INT, WineProperties::sugarCount,
            ByteBufCodecs.INT, WineProperties::age,
            ByteBufCodecs.BOOL, WineProperties::aged,
            ByteBufCodecs.BOOL, WineProperties::distilled,
            WineProperties::new
    );
}
