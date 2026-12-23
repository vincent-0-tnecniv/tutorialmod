package com.vincent.tutorialmod;

import com.vincent.tutorialmod.datagen.ModAdvancements;
import com.vincent.tutorialmod.datagen.ModBlockTransformers;
import com.vincent.tutorialmod.datagen.datapack.damage_type.ModDamageTypes;
import com.vincent.tutorialmod.datagen.datapack.paintings.ModPaintings;
import com.vincent.tutorialmod.datagen.datapack.sounds.ModJukeboxSongs;
import com.vincent.tutorialmod.datagen.loot.ModBlockLootTableProvider;
import com.vincent.tutorialmod.datagen.loot.ModEntityLootTableProvider;
import com.vincent.tutorialmod.datagen.recipe.ModRecipeProvider;
import com.vincent.tutorialmod.datagen.villager.datapack.ModTradeSets;
import com.vincent.tutorialmod.datagen.villager.datapack.ModVillagerTrades;
import com.vincent.tutorialmod.datagen.worldgen.ModBiomeModifiers;
import com.vincent.tutorialmod.datagen.worldgen.ModFeatures;
import com.vincent.tutorialmod.datagen.worldgen.ModPlacedFeatures;
import com.vincent.tutorialmod.datagen.worldgen.dimension.ModDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = TutorialMod.MOD_ID)
public class TutorialModDataGen {

    @SubscribeEvent
    public static void gatherDataRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.gatherFor(TutorialMod.MOD_ID, Identifier.DEFAULT_NAMESPACE)
                .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap)
                .add(Registries.FEATURE, ModFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap)
                .add(Registries.JUKEBOX_SONG, ModJukeboxSongs::bootstrap)
                .add(Registries.PAINTING_VARIANT, ModPaintings::bootstrap)
                .add(Registries.VILLAGER_TRADE, ModVillagerTrades::bootstrap)
                .add(Registries.TRADE_SET, ModTradeSets::bootstrap)
                .add(Registries.DIMENSION_TYPE, ModDimensions::bootstrapType)
                .add(Registries.LEVEL_STEM, ModDimensions::bootstrapStem)
                .add(Registries.BLOCK_TRANSFORMER, ModBlockTransformers::bootstrap)
                .add(Registries.LOOT_TABLE, new LootTableProvider(Set.of(), List.of(
                        new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModEntityLootTableProvider::new, LootContextParamSets.ENTITY)
                )))
                .add(Registries.ADVANCEMENT, ModAdvancements::new)
                .add(ModRecipeProvider.create());
    }
}
