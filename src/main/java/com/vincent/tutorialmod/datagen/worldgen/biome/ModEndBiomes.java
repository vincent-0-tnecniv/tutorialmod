package com.vincent.tutorialmod.datagen.worldgen.biome;

import com.vincent.tutorialmod.util.AttributeList;
import com.vincent.tutorialmod.util.BiomeBuilder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.placement.EndPlacements;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.AmbientParticle;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class ModEndBiomes {
    public static Biome endRot(HolderGetter<PlacedFeature> placedFeatures, HolderGetter<WorldCarver> worldCarvers) {

        MobSpawnSettings.Builder mobs = new MobSpawnSettings.Builder();
        mobs.addSpawn(EntityTypes.ENDERMITE, 15, UniformInt.of(1, 3));

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, worldCarvers)
                .addFeature(GenerationStep.Decoration.SURFACE_STRUCTURES, EndPlacements.END_SPIKE)
                .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, EndPlacements.CHORUS_PLANT);

        BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder().waterColor(0xabab11);

        AttributeList attributes = new AttributeList()
                .withEntry(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.END_ROD, 0.005f));

        BiomeBuilder biomeBuilder = new BiomeBuilder(placedFeatures, worldCarvers);
        biomeBuilder.withMobs(mobs).withGeneration(generation).withSpecialEffects(effects);
        biomeBuilder.withAttributes(attributes);

        return biomeBuilder.build(false, 3, 0);
    }
}
