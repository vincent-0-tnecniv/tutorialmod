package com.vincent.tutorialmod.datagen.worldgen;

import com.vincent.tutorialmod.TutorialMod;
import com.vincent.tutorialmod.block.ModBlocks;
import com.vincent.tutorialmod.datagen.worldgen.tree.InvertedPyramidFoliagePlacer;
import com.vincent.tutorialmod.datagen.worldgen.tree.SpiralTrunkPlacer;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.OffsetPlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public class ModFeatures {

    public static final ResourceKey<Feature> OVERWORLD_AZURITE_ORE_KEY = registerKey("overworld_azurite_ore");
    public static final ResourceKey<Feature> NETHER_AZURITE_ORE_KEY = registerKey("nether_azurite_ore");
    public static final ResourceKey<Feature> END_AZURITE_ORE_KEY = registerKey("end_azurite_ore");

    public static final ResourceKey<Feature> DRIFTWOOD_KEY = registerKey("driftwood");

    public static final ResourceKey<Feature> GOJI_BERRY_BUSH_KEY = registerKey("goji_berry_bush");

    public static void bootstrap(BootstrapContext<Feature> context) {
        final RuleTest netherrackReplaceables = new TagMatchTest(BlockTags.BASE_STONE_NETHER);
        final RuleTest endReplaceables = new BlockMatchTest(Blocks.END_STONE);

        registerSimpleOverworldOres(context, OVERWORLD_AZURITE_ORE_KEY, ModBlocks.AZURITE_ORE, ModBlocks.AZURITE_DEEPSLATE_ORE, 9);

        registerSimpleNonOverworldOres(context, NETHER_AZURITE_ORE_KEY, netherrackReplaceables,  ModBlocks.AZURITE_NETHER_ORE, 7);
        registerSimpleNonOverworldOres(context, END_AZURITE_ORE_KEY, endReplaceables,  ModBlocks.AZURITE_END_ORE, 12);

        context.register(DRIFTWOOD_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(
                        ModBlocks.DRIFTWOOD_LOG.get() // the LOG of the tree
                ),
                new SpiralTrunkPlacer(4, 3, 4),

                BlockStateProvider.of(
                        ModBlocks.DRIFTWOOD_LEAVES.get() // the LEAVES of the tree
                ),
                new InvertedPyramidFoliagePlacer(ConstantInt.of(6), ConstantInt.of(1), 3),
                // new BlobFoliagePlacer(ConstantInt.of(3), ConstantInt.of(3), 3),

                new TwoLayersFeatureSize(1, 0, 2),
                // the minimum bounding box for the sapling to grow as a tree
                BlockStateProvider.holderOf(
                        Blocks.DIRT
                        // this determines what the tree can SPAWN on
                        // this is not the same as "what the sapling can be PLACED on"!!
                )
        ).build());

        context.register(GOJI_BERRY_BUSH_KEY, new SimpleRandomSelectorFeature(
                HolderSet.direct(
                        PlacementUtils.inlinePlaced(
                                new SimpleBlockFeature(BlockStateProvider.of(ModBlocks.GOJI_BERRY_BUSH.get())),
                                CountPlacement.of(96),
                                OffsetPlacement.ofTriangle(7, 3),
                                BlockPredicateFilter.forPredicate(BlockPredicate.ONLY_IN_AIR_PREDICATE)
                        )
                )));
    }

    private static void registerSimpleOverworldOres(BootstrapContext<Feature> context, ResourceKey<Feature> oreKey,
                                                    Block stoneOreBlock, Block deepslateOreBlock, int size) {
        final RuleTest stoneReplaceables = new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES);
        final RuleTest deepslateReplaceables = new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES);

        context.register(oreKey, new OreFeature(
                List.of(
                        BlockReplacement.replace(stoneReplaceables, stoneOreBlock.defaultBlockState()),
                        BlockReplacement.replace(deepslateReplaceables, deepslateOreBlock.defaultBlockState())
                ), size
        ));
    }

    private static void registerSimpleOverworldOres(BootstrapContext<Feature> context, ResourceKey<Feature> oreKey,
                                                    DeferredBlock<Block> stoneOreBlock, DeferredBlock<Block> deepslateOreBlock, int size) {
        registerSimpleOverworldOres(context, oreKey, stoneOreBlock.get(), deepslateOreBlock.get(), size);
    }

    private static void registerSimpleNonOverworldOres(BootstrapContext<Feature> context, ResourceKey<Feature> oreKey,
                                                       RuleTest condition, Block oreBlock, int size) {
        context.register(oreKey, new OreFeature(
                condition, oreBlock.defaultBlockState(), size
        ));
    }

    private static void registerSimpleNonOverworldOres(BootstrapContext<Feature> context, ResourceKey<Feature> oreKey,
                                                       RuleTest condition, DeferredBlock<Block> oreBlock, int size) {
        registerSimpleNonOverworldOres(context, oreKey, condition, oreBlock.get(), size);
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath(TutorialMod.MOD_ID, name));
    }
}
