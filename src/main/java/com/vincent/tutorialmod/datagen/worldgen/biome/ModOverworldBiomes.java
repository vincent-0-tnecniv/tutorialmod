package com.vincent.tutorialmod.datagen.worldgen.biome;

import com.vincent.tutorialmod.datagen.worldgen.ModPlacedFeatures;
import com.vincent.tutorialmod.util.AttributeList;
import com.vincent.tutorialmod.util.BiomeBuilder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.placement.AquaticPlacements;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.attribute.*;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.Optional;

public class ModOverworldBiomes {
    public static Biome kaupenValley(HolderGetter<PlacedFeature> placedFeatureGetter, HolderGetter<WorldCarver> carverGetter) {
        MobSpawnSettings.Builder mob = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.commonSpawns(mob, 30);
        mob.addSpawn(EntityTypes.ARMADILLO, 20, UniformInt.of(2, 3))
                .addSpawn(EntityTypes.CAMEL, 20, UniformInt.of(1, 2));

        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatureGetter, carverGetter);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addDefaultMushrooms(generation);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, VegetationPlacements.PATCH_SUGAR_CANE)
                .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, AquaticPlacements.SEAGRASS_SWAMP)
                .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.DRIFTWOOD_PLACED_KEY);

        BiomeSpecialEffects.Builder effects = new BiomeSpecialEffects.Builder().waterColor(0xbdb133);

        AttributeList attributes = new AttributeList()
                .withEntry(EnvironmentAttributes.FOG_COLOR, ARGB.vector3fFromRGB24(-13432824))
                .withEntry(EnvironmentAttributes.BACKGROUND_MUSIC, new BackgroundMusic(SoundEvents.AMBIENT_NETHER_WASTES_LOOP))
                .withEntry(EnvironmentAttributes.AMBIENT_PARTICLES, AmbientParticle.of(ParticleTypes.GLOW, 0.00625f))
                .withEntry(EnvironmentAttributes.AMBIENT_SOUNDS, new AmbientSounds(
                        Optional.of(SoundEvents.AMBIENT_NETHER_WASTES_LOOP),
                        Optional.of(new AmbientMoodSettings(SoundEvents.AMBIENT_BASALT_DELTAS_MOOD, 90000, 8, 2d)),
                        List.of(new AmbientAdditionsSettings(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP, 0.0111))));

        BiomeBuilder builder = new BiomeBuilder(placedFeatureGetter, carverGetter);
        builder.withMobs(mob).withGeneration(generation).withSpecialEffects(effects).withAttributes(attributes);
        return builder.build(false, 4, 0);
    }
}
