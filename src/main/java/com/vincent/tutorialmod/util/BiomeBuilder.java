package com.vincent.tutorialmod.util;

import net.minecraft.core.HolderGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.Nullable;

public class BiomeBuilder {

    private final HolderGetter<PlacedFeature> placedFeatures;
    private final HolderGetter<WorldCarver> worldCarvers;
    @Nullable private MobSpawnSettings.Builder spawnSettings = null;
    @Nullable private BiomeGenerationSettings.Builder generationSettings = null;
    private BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder().waterColor(4159204);
    @Nullable private AttributeList attributes = null;

    public BiomeBuilder(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> worldCarvers) {
        this.placedFeatures = placedFeatures;
        this.worldCarvers = worldCarvers;
    }

    public BiomeBuilder withMobs(MobSpawnSettings.Builder builder) {
        this.spawnSettings = builder;
        return this;
    }

    public BiomeBuilder withGeneration(BiomeGenerationSettings.Builder builder) {
        this.generationSettings = builder;
        return this;
    }

    public BiomeBuilder withSpecialEffects(BiomeSpecialEffects.Builder builder) {
        this.effects = builder;
        return this;
    }

    public BiomeBuilder withAttributes(AttributeList attributes) {
        this.attributes = attributes;
        return this;
    }

    // Since Java doesn't know the type equivalence with generic type, this is needed so that an error is not thrown
    private <T> void applyAttribute(Biome.BiomeBuilder builder, AttributeEntry<T> attribute) {
        builder.setAttribute(attribute.attribute(), attribute.value());
    }

    public Biome build(boolean hasPrecipitation, float temperature, float downfall) {
        if (spawnSettings == null) {
            throw new NullPointerException("No spawn settings provided");
        }
        if (generationSettings == null) {
            throw new NullPointerException("No generation settings provided");
        }
        if (attributes == null) {
            throw new NullPointerException("No attributes provided");
        }

        Biome.BiomeBuilder builder = new Biome.BiomeBuilder()
                .hasPrecipitation(hasPrecipitation).temperature(temperature).downfall(downfall)
                .mobSpawnSettings(spawnSettings.build())
                .generationSettings(generationSettings.build())
                .specialEffects(effects.build());

        for (AttributeEntry<?> attribute : attributes) {
            applyAttribute(builder, attribute);
        }

        return builder.build();
    }
}
