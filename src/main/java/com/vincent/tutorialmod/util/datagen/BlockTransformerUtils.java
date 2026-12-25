package com.vincent.tutorialmod.util.datagen;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.stateproviders.CopyPropertiesProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BlockTransformerUtils {

    private static final List<ResourceKey<BlockTransformer>> transformerItems = List.of(BlockTransformers.AXE, BlockTransformers.SHOVEL, BlockTransformers.HOE);

    protected static Map<ResourceKey<BlockTransformer>, RuleBasedStateProvider.Builder> buildBuilderMap() {
        Map<ResourceKey<BlockTransformer>, RuleBasedStateProvider.Builder> map = new HashMap<>();
        map.put(BlockTransformers.AXE, RuleBasedStateProvider.builder());
        map.put(BlockTransformers.SHOVEL, RuleBasedStateProvider.builder());
        map.put(BlockTransformers.HOE, RuleBasedStateProvider.builder());
        return map;
    }

    protected static Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> buildTransformationMap() {
        Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> map = new HashMap<>();
        map.put(BlockTransformers.AXE, new ArrayList<>());
        map.put(BlockTransformers.SHOVEL, new ArrayList<>());
        map.put(BlockTransformers.HOE, new ArrayList<>());
        return map;
    }

    protected static void addBlockTransformable(Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> transformationMap, ResourceKey<BlockTransformer> transformerItem, Block from, Block to) {
        transformationMap.get(transformerItem).add(Pair.of(from, to));
    }

    protected static void addBlockTransformable(Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> transformationMap, ResourceKey<BlockTransformer> transformerItem, DeferredBlock<Block> from, DeferredBlock<Block> to) {
        addBlockTransformable(transformationMap, transformerItem, from.get(), to.get());
    }

    protected static void confirmTransformable(BootstrapContext<BlockTransformer> context, Map<ResourceKey<BlockTransformer>, RuleBasedStateProvider.Builder> builderMap, Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> transformationMap) {
        for (ResourceKey<BlockTransformer> transformerItem : transformerItems) {
            RuleBasedStateProvider.Builder builder = builderMap.get(transformerItem);
            for (Pair<Block, Block> blockPair : transformationMap.get(transformerItem)) {
                builder.ifTrueThenProvide(BlockPredicate.matchesBlocks(blockPair.getFirst()), new CopyPropertiesProvider(blockPair.getSecond()));
            }
            context.register(
                    transformerItem,
                    new BlockTransformer(
                            ImmutableList.<BlockTransformer.BlockTransformData>builder()
                                    .add(BlockTransformer.BlockTransformData.builder(
                                                    builder.build()
                                            ).build()
                                    ).build()
                    )
            );
        }
    }
}
