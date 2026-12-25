package com.vincent.tutorialmod.datagen;

import com.mojang.datafixers.util.Pair;
import com.vincent.tutorialmod.block.ModBlocks;
import com.vincent.tutorialmod.util.datagen.BlockTransformerUtils;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;

import java.util.ArrayList;
import java.util.Map;

public class ModBlockTransformers extends BlockTransformerUtils {
    private static final Map<ResourceKey<BlockTransformer>, RuleBasedStateProvider.Builder> builderMap = buildBuilderMap();
    private static final Map<ResourceKey<BlockTransformer>, ArrayList<Pair<Block, Block>>> transformationMap = buildTransformationMap();

    public static void bootstrap(BootstrapContext<BlockTransformer> context){
        addBlockTransformable(transformationMap,
                BlockTransformers.AXE,
                ModBlocks.DRIFTWOOD_LOG,
                ModBlocks.STRIPPED_DRIFTWOOD_LOG);
        addBlockTransformable(transformationMap,
                BlockTransformers.AXE,
                ModBlocks.DRIFTWOOD_WOOD,
                ModBlocks.STRIPPED_DRIFTWOOD_WOOD);
        confirmTransformable(context, builderMap, transformationMap);
    }
}
